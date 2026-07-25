<template>
  <view class="page-no-tab">
    <tl-navbar title="学习报告" right-icon="⊕" />

    <!-- 孩子信息 -->
    <view class="card" style="margin-top:24rpx;">
      <view class="flex">
        <tl-avatar name="张同学" :size="96" />
        <view style="margin-left:20rpx;">
          <view class="t-title">张同学</view>
          <view class="t-sub" style="margin-top:6rpx;">初二 · 数学</view>
        </view>
      </view>
    </view>

    <!-- 学习情况 -->
    <view class="card">
      <view class="t-title">学习情况</view>
      <view class="stat">
        <view class="stat__item">
          <text class="t-sub">本月学习</text>
          <view class="stat__num-row">
            <text class="stat__num">8</text>
            <text class="stat__unit">课时</text>
          </view>
        </view>
        <view class="stat__item">
          <text class="t-sub">累计学习</text>
          <view class="stat__num-row">
            <text class="stat__num">24</text>
            <text class="stat__unit">课时</text>
          </view>
        </view>
      </view>
    </view>

    <!-- 学习进度 -->
    <view class="card">
      <view class="flex-between">
        <text class="t-title">学习进度</text>
        <text class="t-sub">具体进步 ›</text>
      </view>
      <view class="progress" v-for="(p, i) in progress" :key="i">
        <text class="progress__label">{{ p.name }}</text>
        <view class="progress__bar">
          <view class="progress__inner" :style="{ width: (p.done / p.total) * 100 + '%' }"></view>
        </view>
        <text class="progress__num">{{ p.done }}/{{ p.total }}</text>
      </view>
    </view>

    <!-- 知识点掌握情况（雷达图） -->
    <view class="card">
      <view class="flex-between">
        <text class="t-title">知识点掌握情况</text>
        <view class="flex">
          <text class="tag tag-blue">对点</text>
          <text class="tag tag-gray">丢分</text>
          <text class="tag tag-gray">合合</text>
        </view>
      </view>
      <view class="radar-wrap">
        <canvas canvas-id="radar" id="radar" class="radar"></canvas>
      </view>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      progress: [
        { name: '数学', done: 6, total: 12 },
        { name: '英语', done: 6, total: 12 },
        { name: '物理', done: 4, total: 8 },
        { name: '化学', done: 2, total: 6 }
      ],
      // 雷达图五维：计算能力 / 逻辑思维 / 应用理解 / 学习能力 / 学习专注
      radar: {
        labels: ['计算能力', '逻辑思维', '应用理解', '学习能力', '学习专注'],
        values: [0.85, 0.75, 0.7, 0.8, 0.65]
      }
    }
  },
  onReady() {
    this.drawRadar()
  },
  methods: {
    drawRadar() {
      const ctx = uni.createCanvasContext('radar', this)
      const W = 300
      const H = 240
      const cx = W / 2
      const cy = H / 2 + 6
      const R = 82
      const n = this.radar.labels.length
      const angle = (Math.PI * 2) / n
      const start = -Math.PI / 2

      // 网格（3层）
      for (let layer = 3; layer >= 1; layer--) {
        const r = (R * layer) / 3
        ctx.beginPath()
        for (let i = 0; i <= n; i++) {
          const a = start + angle * i
          const x = cx + r * Math.cos(a)
          const y = cy + r * Math.sin(a)
          i === 0 ? ctx.moveTo(x, y) : ctx.lineTo(x, y)
        }
        ctx.setStrokeStyle('#E3E8F2')
        ctx.setLineWidth(1)
        ctx.stroke()
      }
      // 轴线
      for (let i = 0; i < n; i++) {
        const a = start + angle * i
        ctx.beginPath()
        ctx.moveTo(cx, cy)
        ctx.lineTo(cx + R * Math.cos(a), cy + R * Math.sin(a))
        ctx.setStrokeStyle('#E3E8F2')
        ctx.stroke()
      }
      // 数据区域
      ctx.beginPath()
      for (let i = 0; i <= n; i++) {
        const idx = i % n
        const a = start + angle * idx
        const r = R * this.radar.values[idx]
        const x = cx + r * Math.cos(a)
        const y = cy + r * Math.sin(a)
        i === 0 ? ctx.moveTo(x, y) : ctx.lineTo(x, y)
      }
      ctx.setFillStyle('rgba(62, 106, 225, 0.25)')
      ctx.fill()
      ctx.beginPath()
      for (let i = 0; i <= n; i++) {
        const idx = i % n
        const a = start + angle * idx
        const r = R * this.radar.values[idx]
        const x = cx + r * Math.cos(a)
        const y = cy + r * Math.sin(a)
        i === 0 ? ctx.moveTo(x, y) : ctx.lineTo(x, y)
      }
      ctx.setStrokeStyle('#3E6AE1')
      ctx.setLineWidth(2)
      ctx.stroke()
      // 标签
      ctx.setFontSize(11)
      ctx.setFillStyle('#8A94A6')
      for (let i = 0; i < n; i++) {
        const a = start + angle * i
        const x = cx + (R + 18) * Math.cos(a)
        const y = cy + (R + 16) * Math.sin(a)
        ctx.setTextAlign('center')
        ctx.fillText(this.radar.labels[i], x, y + 4)
      }
      ctx.draw()
    }
  }
}
</script>

<style scoped>
.stat {
  display: flex;
  margin-top: 24rpx;
}
.stat__item {
  flex: 1;
}
.stat__num-row {
  display: flex;
  align-items: baseline;
  margin-top: 10rpx;
}
.stat__num {
  font-size: 52rpx;
  font-weight: 700;
  color: #122A54;
}
.stat__unit {
  font-size: 24rpx;
  color: #8A94A6;
  margin-left: 8rpx;
}

.progress {
  display: flex;
  align-items: center;
  margin-top: 28rpx;
}
.progress__label {
  width: 80rpx;
  font-size: 26rpx;
  color: #1F2A44;
}
.progress__bar {
  flex: 1;
  height: 16rpx;
  background: #F0F2F7;
  border-radius: 8rpx;
  margin: 0 20rpx;
  overflow: hidden;
}
.progress__inner {
  height: 100%;
  background: #2B4ACB;
  border-radius: 8rpx;
}
.progress__num {
  width: 80rpx;
  text-align: right;
  font-size: 24rpx;
  color: #8A94A6;
}

.radar-wrap {
  display: flex;
  justify-content: center;
  margin-top: 16rpx;
}
.radar {
  width: 600rpx;
  height: 480rpx;
}
</style>
