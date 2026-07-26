<template>
  <view class="page">
    <tl-navbar title="学习中心" right-icon="⊕" />

    <!-- 学习记录 -->
    <view class="record" style="margin-top:24rpx;">
      <view class="record__item">
        <text class="record__num">{{ stat.today }}<text class="record__unit">小时</text></text>
        <text class="record__label">今日学习</text>
      </view>
      <view class="record__line"></view>
      <view class="record__item">
        <text class="record__num">{{ stat.total }}<text class="record__unit">小时</text></text>
        <text class="record__label">累计学习</text>
      </view>
      <view class="record__line"></view>
      <view class="record__item">
        <text class="record__num">{{ stat.finished }}<text class="record__unit">节</text></text>
        <text class="record__label">完成课程</text>
      </view>
    </view>

    <!-- 功能入口 -->
    <view class="card">
      <view class="t-title">学习工具</view>
      <view class="grid">
        <view class="grid__item" v-for="(g, i) in entries" :key="i" @click="g.url && go(g.url)">
          <view class="grid__icon" :style="{ background: g.bg }">
            <tl-icon :name="g.icon" :size="42" :color="g.color" />
          </view>
          <text class="grid__label">{{ g.label }}</text>
        </view>
      </view>
    </view>

    <!-- 学习计划 -->
    <view class="card">
      <view class="flex-between">
        <text class="t-title">本周学习目标</text>
        <text class="t-sub">{{ weekGoal.done }}/{{ weekGoal.total }} 课时</text>
      </view>
      <view class="progress">
        <view class="progress__inner" :style="{ width: goalPercent + '%' }"></view>
      </view>
      <view class="flex-between" style="margin-top:20rpx;">
        <text class="t-sub">继续加油，还差 {{ goalRemain }} 课时达成目标</text>
        <view class="plan-btn">制定计划</view>
      </view>
    </view>

    <tl-tabbar role="student" :current="1" />
  </view>
</template>

<script>
import { fetchStudyCenter } from '@/api/student.js'

export default {
  data() {
    return {
      stat: { today: 0, total: 0, finished: 0 },
      weekGoal: { done: 0, total: 5 },
      entries: [
        { icon: 'book', color: '#2B4ACB', label: '我的课程', bg: '#EAF0FF', url: '/pages/student/courses/index' },
        { icon: 'edit', color: '#2B4ACB', label: '题库练习', bg: '#EAF0FF', url: '/pages/student/practice/index' },
        { icon: 'file-text', color: '#2B4ACB', label: '错题本', bg: '#EAF0FF', url: '/pages/student/mistakes/index' },
        { icon: 'folder', color: '#2B4ACB', label: '学习资料', bg: '#EAF0FF', url: '' },
        { icon: 'replay', color: '#2B4ACB', label: '课程回放', bg: '#EAF0FF', url: '' },
        { icon: 'calendar-check', color: '#2B4ACB', label: '学习计划', bg: '#EAF0FF', url: '' }
      ]
    }
  },
  computed: {
    goalPercent() {
      if (!this.weekGoal.total) return 0
      return Math.min(100, Math.round(this.weekGoal.done * 100 / this.weekGoal.total))
    },
    goalRemain() {
      return Math.max(0, this.weekGoal.total - this.weekGoal.done)
    }
  },
  onShow() {
    this.loadData()
  },
  methods: {
    async loadData() {
      try {
        const data = await fetchStudyCenter()
        this.stat = { today: data.today, total: data.total, finished: data.finished }
        this.weekGoal = data.weekGoal || { done: 0, total: 5 }
      } catch (e) {
        // 未登录等异常由请求层统一处理
      }
    },
    go(url) {
      uni.navigateTo({ url })
    }
  }
}
</script>

<style scoped>
.record {
  margin: 0 24rpx;
  background: #122A54;
  border-radius: 24rpx;
  display: flex;
  align-items: center;
  padding: 36rpx 0;
}
.record__item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
}
.record__num {
  color: #ffffff;
  font-size: 42rpx;
  font-weight: 700;
}
.record__unit {
  font-size: 22rpx;
  font-weight: 400;
  color: rgba(255, 255, 255, 0.65);
  margin-left: 6rpx;
}
.record__label {
  color: rgba(255, 255, 255, 0.65);
  font-size: 24rpx;
  margin-top: 10rpx;
}
.record__line {
  width: 2rpx;
  height: 56rpx;
  background: rgba(255, 255, 255, 0.15);
}

.grid {
  display: flex;
  flex-wrap: wrap;
  margin-top: 28rpx;
}
.grid__item {
  width: 33.33%;
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 32rpx;
}
.grid__item:nth-last-child(-n+3) {
  margin-bottom: 8rpx;
}
.grid__icon {
  width: 92rpx;
  height: 92rpx;
  border-radius: 24rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}
.grid__label {
  font-size: 24rpx;
  color: #4A5568;
  margin-top: 14rpx;
}

.progress {
  margin-top: 24rpx;
  height: 16rpx;
  background: #F0F2F7;
  border-radius: 10rpx;
  overflow: hidden;
}
.progress__inner {
  height: 100%;
  background: linear-gradient(90deg, #2B4ACB, #3E6AE1);
  border-radius: 10rpx;
}
.plan-btn {
  background: #122A54;
  color: #ffffff;
  font-size: 24rpx;
  border-radius: 30rpx;
  padding: 10rpx 32rpx;
}
</style>
