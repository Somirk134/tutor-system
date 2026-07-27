<template>
  <view class="page-no-tab">
    <tl-navbar title="课程数据" right-icon="⊕" />

    <!-- 课程筛选 -->
    <view class="card" style="margin-top:24rpx;">
      <view class="flex-between">
        <text class="t-title" style="font-size:28rpx;">全部课程</text>
        <text class="t-sub">›</text>
      </view>
      <view class="range">
        <view class="range__item">近7天</view>
        <view class="range__item active">近30天</view>
        <view class="range__item">近90天</view>
      </view>
    </view>

    <!-- 核心指标 -->
    <view class="card">
      <view class="metrics">
        <view class="metrics__item">
          <text class="metrics__num">{{ metrics.views }}</text>
          <text class="metrics__label">浏览量</text>
          <text class="metrics__delta up">较昨日 ↑</text>
        </view>
        <view class="metrics__item">
          <text class="metrics__num">{{ metrics.consults }}</text>
          <text class="metrics__label">咨询量</text>
          <text class="metrics__delta up">周均值 ↑</text>
        </view>
        <view class="metrics__item">
          <text class="metrics__num">{{ metrics.deals }}</text>
          <text class="metrics__label">成交量</text>
          <text class="metrics__delta down">较昨日 ↓</text>
        </view>
        <view class="metrics__item">
          <text class="metrics__num" style="color:#F2622B;">{{ metrics.income }}</text>
          <text class="metrics__label">收入</text>
          <text class="metrics__delta up">本月 ↑</text>
        </view>
      </view>
    </view>

    <!-- 数据趋势 -->
    <view class="card">
      <view class="flex-between">
        <text class="t-title">数据趋势</text>
        <view class="legend">
          <text class="legend__item"><text class="legend__dot" style="background:#22A06B;"></text>流览量</text>
          <text class="legend__item"><text class="legend__dot" style="background:#2B4ACB;"></text>咨询量</text>
          <text class="legend__item"><text class="legend__dot" style="background:#F7A400;"></text>成交量</text>
        </view>
      </view>
      <canvas canvas-id="dataTrend" id="dataTrend" class="chart"></canvas>
    </view>

    <!-- 课程排行 -->
    <view class="card">
      <view class="t-title">课程排行</view>
      <view class="rank" v-for="(r, i) in ranks" :key="i">
        <text class="rank__no" :class="{ top: i === 0 }">{{ i + 1 }}</text>
        <view class="flex-1" style="margin-left:20rpx;">
          <view class="rank__name">{{ r.name }}</view>
          <view class="t-sub" style="margin-top:6rpx;">浏览：{{ r.views }} 成交：{{ r.deals }}</view>
        </view>
        <text class="t-sub">›</text>
      </view>
    </view>
  </view>
</template>

<script>
import { fetchTeacherCourseData } from '@/api/teacher.js'

export default {
  data() {
    return {
      metrics: { views: 0, consults: 0, deals: 0, income: 0 },
      ranks: [],
      trend: { labels: [], views: [], consults: [], deals: [] }
    }
  },
  onShow() {
    this.loadData()
  },
  methods: {
    async loadData() {
      try {
        const data = await fetchTeacherCourseData()
        this.metrics = data.metrics
        this.ranks = data.ranks
        this.trend = data.trend || { labels: [], views: [], consults: [], deals: [] }
        this.$nextTick(() => this.drawChart())
      } catch (e) {
        // 请求层已统一提示
      }
    },
    drawChart() {
      const series = [
        { color: '#22A06B', data: (this.trend.views || []).map(Number) },
        { color: '#2B4ACB', data: (this.trend.consults || []).map(Number) },
        { color: '#F7A400', data: (this.trend.deals || []).map(Number) }
      ]
      const n = series[0].data.length
      if (!n) return
      const ctx = uni.createCanvasContext('dataTrend', this)
      const W = 320
      const H = 170
      const padL = 28
      const padR = 10
      const padT = 15
      const padB = 25
      const max = Math.max(...series.flatMap(s => s.data), 1) * 1.2
      const stepX = (W - padL - padR) / (n - 1)

      // 网格
      ctx.setStrokeStyle('#EEF1F7')
      ctx.setLineWidth(1)
      for (let i = 0; i <= 3; i++) {
        const y = padT + ((H - padT - padB) / 3) * i
        ctx.beginPath()
        ctx.moveTo(padL, y)
        ctx.lineTo(W - padR, y)
        ctx.stroke()
      }
      // 各系列
      series.forEach(s => {
        const pts = s.data.map((v, i) => [
          padL + stepX * i,
          padT + (H - padT - padB) * (1 - v / max)
        ])
        // 面积（只对第一条绿色画淡面积，模拟原型）
        if (s.color === '#22A06B') {
          ctx.beginPath()
          ctx.moveTo(pts[0][0], H - padB)
          pts.forEach(p => ctx.lineTo(p[0], p[1]))
          ctx.lineTo(pts[pts.length - 1][0], H - padB)
          ctx.closePath()
          ctx.setFillStyle('rgba(34,160,107,0.12)')
          ctx.fill()
        }
        ctx.beginPath()
        pts.forEach((p, i) => (i === 0 ? ctx.moveTo(p[0], p[1]) : ctx.lineTo(p[0], p[1])))
        ctx.setStrokeStyle(s.color)
        ctx.setLineWidth(2)
        ctx.stroke()
      })
      // x轴标签（后端分桶起始日，隔一个显示）
      ctx.setFontSize(9)
      ctx.setFillStyle('#A8B2C4')
      ctx.setTextAlign('center')
      const labels = this.trend.labels || []
      labels.forEach((l, i) => {
        if (i % 2 === 0) ctx.fillText(l, padL + stepX * i, H - 8)
      })
      ctx.draw()
    }
  }
}
</script>

<style scoped>
.range {
  display: flex;
  margin-top: 24rpx;
}
.range__item {
  font-size: 26rpx;
  color: #8A94A6;
  margin-right: 48rpx;
  padding-bottom: 10rpx;
}
.range__item.active {
  color: #122A54;
  font-weight: 600;
  border-bottom: 6rpx solid #122A54;
}

.metrics {
  display: flex;
}
.metrics__item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
}
.metrics__num {
  font-size: 36rpx;
  font-weight: 700;
  color: #122A54;
}
.metrics__label {
  font-size: 22rpx;
  color: #8A94A6;
  margin-top: 8rpx;
}
.metrics__delta {
  font-size: 20rpx;
  margin-top: 6rpx;
}
.metrics__delta.up {
  color: #E5484D;
}
.metrics__delta.down {
  color: #22A06B;
}

.legend {
  display: flex;
}
.legend__item {
  font-size: 20rpx;
  color: #8A94A6;
  margin-left: 16rpx;
  display: inline-flex;
  align-items: center;
}
.legend__dot {
  width: 14rpx;
  height: 14rpx;
  border-radius: 50%;
  display: inline-block;
  margin-right: 6rpx;
}
.chart {
  width: 640rpx;
  height: 340rpx;
  margin-top: 16rpx;
}

.rank {
  display: flex;
  align-items: center;
  padding: 24rpx 0;
  border-bottom: 2rpx solid #F5F7FB;
}
.rank:last-child {
  border-bottom: none;
}
.rank__no {
  width: 44rpx;
  height: 44rpx;
  background: #F0F2F7;
  color: #8A94A6;
  border-radius: 12rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24rpx;
  font-weight: 600;
  flex-shrink: 0;
}
.rank__no.top {
  background: #122A54;
  color: #ffffff;
}
.rank__name {
  font-size: 28rpx;
  font-weight: 500;
  color: #1F2A44;
}
</style>
