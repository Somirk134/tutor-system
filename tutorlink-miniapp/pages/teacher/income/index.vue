<template>
  <view class="page">
    <tl-navbar title="我的收入" right-icon="⊕" />

    <!-- 可提现金额卡片 -->
    <view class="balance">
      <view class="flex-between">
        <view>
          <view class="balance__label">可提现收入（元）</view>
          <view class="balance__num">{{ balance }}</view>
        </view>
        <view class="balance__btn" @click="withdraw">提现</view>
      </view>
    </view>

    <!-- 收入统计 -->
    <view class="card">
      <view class="income-stat">
        <view class="income-stat__item">
          <text class="t-sub">本月收入（元）</text>
          <text class="income-stat__num">{{ month }}</text>
        </view>
        <view class="income-stat__item">
          <text class="t-sub">累计收入（元）</text>
          <text class="income-stat__num">{{ total }}</text>
        </view>
      </view>
      <view class="flex" style="margin-top:16rpx;">
        <text class="tag tag-navy">全部收益</text>
        <text class="tag tag-gray">正在辅导</text>
        <text class="tag tag-gray">已完成</text>
      </view>
      <view class="entries">
        <view class="entries__item" v-for="(e, i) in entries" :key="i">
          <view class="entries__icon"><tl-icon :name="e.icon" :size="36" :color="e.color" /></view>
          <text class="entries__label">{{ e.label }}</text>
        </view>
      </view>
    </view>

    <!-- 收入趋势 -->
    <view class="card">
      <view class="flex-between">
        <text class="t-title">收入趋势</text>
        <text class="t-sub">本月 ›</text>
      </view>
      <canvas canvas-id="trend" id="trend" class="trend"></canvas>
    </view>

    <!-- 最新收入 -->
    <view class="card">
      <view class="t-title">最新收入</view>
      <view class="rec" v-for="(r, i) in records" :key="i">
        <view>
          <view class="rec__name">{{ r.name }}</view>
          <view class="t-sub" style="margin-top:8rpx;">{{ r.time }}</view>
        </view>
        <text class="rec__amount">+{{ r.amount }}</text>
      </view>
    </view>

    <tl-tabbar role="teacher" :current="0" />
  </view>
</template>

<script>
import { fetchTeacherIncome } from '@/api/teacher.js'

export default {
  data() {
    return {
      entries: [
        { icon: 'trend', color: '#2B4ACB', label: '收入明细' },
        { icon: 'card', color: '#2B4ACB', label: '提现记录' },
        { icon: 'chart', color: '#2B4ACB', label: '收入统计' }
      ],
      balance: '0.00',
      month: '0.00',
      total: '0.00',
      records: [],
      trend: { labels: [], values: [] }
    }
  },
  onShow() {
    this.loadData()
  },
  methods: {
    async loadData() {
      try {
        const data = await fetchTeacherIncome()
        this.balance = data.balance
        this.month = data.month
        this.total = data.total
        this.records = data.records || []
        this.trend = data.trend || { labels: [], values: [] }
        this.$nextTick(() => this.drawTrend())
      } catch (e) {
        // 请求层已统一提示
      }
    },
    withdraw() {
      uni.showToast({ title: '提现申请演示', icon: 'none' })
    },
    drawTrend() {
      const data = (this.trend.values || []).map(Number)
      if (!data.length) return
      const ctx = uni.createCanvasContext('trend', this)
      const W = 320
      const H = 160
      const padL = 30
      const padR = 10
      const padT = 15
      const padB = 25
      const max = Math.max(...data, 1) * 1.2
      const stepX = (W - padL - padR) / (data.length - 1)
      const pts = data.map((v, i) => [
        padL + stepX * i,
        padT + (H - padT - padB) * (1 - v / max)
      ])

      // 网格横线
      ctx.setStrokeStyle('#EEF1F7')
      ctx.setLineWidth(1)
      for (let i = 0; i <= 3; i++) {
        const y = padT + ((H - padT - padB) / 3) * i
        ctx.beginPath()
        ctx.moveTo(padL, y)
        ctx.lineTo(W - padR, y)
        ctx.stroke()
      }
      // 渐变面积
      const grad = ctx.createLinearGradient(0, padT, 0, H - padB)
      grad.addColorStop(0, 'rgba(62,106,225,0.30)')
      grad.addColorStop(1, 'rgba(62,106,225,0.02)')
      ctx.beginPath()
      ctx.moveTo(pts[0][0], H - padB)
      pts.forEach(p => ctx.lineTo(p[0], p[1]))
      ctx.lineTo(pts[pts.length - 1][0], H - padB)
      ctx.closePath()
      ctx.setFillStyle(grad)
      ctx.fill()
      // 折线
      ctx.beginPath()
      pts.forEach((p, i) => (i === 0 ? ctx.moveTo(p[0], p[1]) : ctx.lineTo(p[0], p[1])))
      ctx.setStrokeStyle('#2B4ACB')
      ctx.setLineWidth(2)
      ctx.stroke()
      // x轴标签（后端分桶起始日，隔一个显示）
      ctx.setFontSize(9)
      ctx.setFillStyle('#A8B2C4')
      ctx.setTextAlign('center')
      const labels = this.trend.labels || []
      labels.forEach((l, i) => {
        if (i % 2 === 0 && pts[i]) ctx.fillText(l, pts[i][0], H - 8)
      })
      ctx.draw()
    }
  }
}
</script>

<style scoped>
.balance {
  margin: 24rpx;
  background: linear-gradient(120deg, #2B4ACB 0%, #3E6AE1 100%);
  border-radius: 24rpx;
  padding: 40rpx 36rpx;
}
.balance__label {
  color: rgba(255, 255, 255, 0.75);
  font-size: 24rpx;
}
.balance__num {
  color: #ffffff;
  font-size: 60rpx;
  font-weight: 700;
  margin-top: 12rpx;
}
.balance__btn {
  background: #ffffff;
  color: #2B4ACB;
  font-size: 26rpx;
  font-weight: 600;
  border-radius: 32rpx;
  padding: 12rpx 40rpx;
}

.income-stat {
  display: flex;
}
.income-stat__item {
  flex: 1;
  display: flex;
  flex-direction: column;
}
.income-stat__num {
  font-size: 40rpx;
  font-weight: 700;
  color: #122A54;
  margin-top: 8rpx;
}

.entries {
  display: flex;
  justify-content: space-around;
  margin-top: 28rpx;
}
.entries__item {
  display: flex;
  flex-direction: column;
  align-items: center;
}
.entries__icon {
  width: 84rpx;
  height: 84rpx;
  background: #EAF0FF;
  border-radius: 22rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 38rpx;
}
.entries__label {
  font-size: 22rpx;
  color: #4A5568;
  margin-top: 10rpx;
}

.trend {
  width: 640rpx;
  height: 320rpx;
  margin-top: 16rpx;
}

.rec {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 24rpx 0;
  border-bottom: 2rpx solid #F5F7FB;
}
.rec:last-child {
  border-bottom: none;
}
.rec__name {
  font-size: 28rpx;
  color: #1F2A44;
  font-weight: 500;
}
.rec__amount {
  color: #22A06B;
  font-size: 30rpx;
  font-weight: 700;
}
</style>
