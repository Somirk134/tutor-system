<template>
  <view class="page">
    <!-- 顶部：藏蓝头部 + 搜索 -->
    <view class="home-top">
      <view :style="{ height: statusBarHeight + 'px' }"></view>
      <view class="home-top__bar">
        <view class="flex">
          <tl-icon name="location" :size="28" color="#ffffff" />
          <text class="home-top__loc">北京市</text>
        </view>
        <view class="home-top__brand">
          <tl-icon name="book" :size="34" color="#ffffff" />
          <text class="home-top__name">TutorLink</text>
        </view>
        <view class="home-top__caps">···</view>
      </view>
      <view class="home-top__search">
        <tl-icon name="search" :size="30" color="#8A94A6" />
        <text class="home-top__search-ph">搜索课程 / 学生 / 订单</text>
      </view>
    </view>

    <!-- 收入卡片 -->
    <view class="income" @click="go('/pages/teacher/income/index')">
      <view class="flex-between">
        <text class="income__label">今日收入（元）</text>
        <view class="flex">
          <tl-icon name="eye" :size="26" color="rgba(255,255,255,0.6)" />
          <text class="income__more">收入明细 ›</text>
        </view>
      </view>
      <view class="income__num">{{ income.today }}</view>
      <view class="income__sub">{{ income.sub }}</view>
      <view class="income__stats">
        <view class="income__stat">
          <text class="income__stat-num">{{ income.todayLessons }}</text>
          <text class="income__stat-label">今日课时</text>
        </view>
        <view class="income__line"></view>
        <view class="income__stat">
          <text class="income__stat-num">{{ income.pendingOrders }}</text>
          <text class="income__stat-label">待确认订单</text>
        </view>
        <view class="income__line"></view>
        <view class="income__stat">
          <text class="income__stat-num">{{ income.students }}</text>
          <text class="income__stat-label">学生总数</text>
        </view>
      </view>
    </view>

    <!-- 管理入口 -->
    <view class="card entries">
      <view class="entries__item" v-for="(e, i) in entries" :key="i" @click="e.url && go(e.url)">
        <view class="entries__icon">
          <tl-icon :name="e.icon" :size="40" color="#2B4ACB" />
        </view>
        <text class="entries__label">{{ e.label }}</text>
      </view>
    </view>

    <!-- 今日课程 -->
    <view class="card">
      <view class="flex-between">
        <text class="t-title">今日课程</text>
        <text class="t-sub" @click="go('/pages/teacher/schedule/index')">全部课表 ›</text>
      </view>
      <view class="lesson" v-for="(l, i) in lessons" :key="i">
        <view class="lesson__time">
          <text class="lesson__time-start">{{ l.start }}</text>
          <text class="lesson__time-end">{{ l.end }}</text>
        </view>
        <view class="lesson__divider"></view>
        <view class="flex-1">
          <view class="lesson__name">{{ l.student }}</view>
          <view class="t-sub" style="margin-top:6rpx;">{{ l.course }}</view>
        </view>
        <view
          class="lesson__action"
          :class="{ done: l.done }"
          @click="go((l.done ? '/pages/teacher/lesson-record/index' : '/pages/teacher/lesson-prepare/index') + '?lessonNo=' + l.lessonNo)"
        >{{ l.done ? '课堂记录' : '开始授课' }}</view>
      </view>
    </view>

    <!-- 发布课程 -->
    <view class="publish" @click="go('/pages/teacher/course-publish/index')">
      <tl-icon name="plus" :size="30" color="#ffffff" />
      <text class="publish__text">发布新课程</text>
    </view>

    <tl-tabbar role="teacher" :current="0" />
  </view>
</template>

<script>
import { getStatusBarHeight } from '@/utils/system.js'
import { fetchTeacherHome } from '@/api/teacher.js'

export default {
  data() {
    return {
      statusBarHeight: 20,
      entries: [
        { icon: 'book', label: '课程管理', url: '/pages/teacher/courses/index' },
        { icon: 'list', label: '订单管理', url: '/pages/teacher/orders/index' },
        { icon: 'calendar', label: '排课管理', url: '/pages/teacher/schedule/index' },
        { icon: 'wallet', label: '收入管理', url: '/pages/teacher/income/index' },
        { icon: 'edit', label: '作业批改', url: '/pages/teacher/homework-review/index' }
      ],
      income: { today: '0.00', sub: '', todayLessons: 0, pendingOrders: 0, students: 0 },
      lessons: []
    }
  },
  created() {
    this.statusBarHeight = getStatusBarHeight()
  },
  onShow() {
    this.loadData()
  },
  methods: {
    async loadData() {
      try {
        const data = await fetchTeacherHome()
        this.income = data.income || this.income
        this.lessons = data.lessons || []
      } catch (e) {
        // 请求层已统一提示
      }
    },
    go(url) {
      uni.navigateTo({ url })
    }
  }
}
</script>

<style scoped>
.home-top {
  background: #122A54;
  padding-bottom: 32rpx;
}
.home-top__bar {
  height: 88rpx;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 28rpx;
  position: relative;
}
.home-top__loc {
  color: #ffffff;
  font-size: 26rpx;
  margin-left: 8rpx;
}
.home-top__brand {
  display: flex;
  align-items: center;
  position: absolute;
  left: 50%;
  transform: translateX(-50%);
}
.home-top__name {
  color: #ffffff;
  font-size: 32rpx;
  font-weight: 700;
  margin-left: 8rpx;
}
.home-top__caps {
  color: rgba(255, 255, 255, 0.8);
  font-size: 30rpx;
}
.home-top__search {
  margin: 12rpx 28rpx 0;
  background: #ffffff;
  border-radius: 40rpx;
  height: 76rpx;
  display: flex;
  align-items: center;
  padding: 0 28rpx;
}
.home-top__search-ph {
  color: #A8B2C4;
  font-size: 26rpx;
  margin-left: 12rpx;
}

.income {
  margin: 24rpx;
  background: linear-gradient(135deg, #122A54 0%, #2B4ACB 100%);
  border-radius: 24rpx;
  padding: 32rpx 28rpx;
}
.income__label {
  color: rgba(255, 255, 255, 0.7);
  font-size: 24rpx;
}
.income__more {
  color: rgba(255, 255, 255, 0.6);
  font-size: 22rpx;
  margin-left: 8rpx;
}
.income__num {
  color: #ffffff;
  font-size: 64rpx;
  font-weight: 700;
  margin-top: 16rpx;
}
.income__sub {
  color: rgba(255, 255, 255, 0.55);
  font-size: 22rpx;
  margin-top: 8rpx;
}
.income__stats {
  display: flex;
  align-items: center;
  background: rgba(255, 255, 255, 0.08);
  border-radius: 20rpx;
  padding: 22rpx 0;
  margin-top: 28rpx;
}
.income__stat {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
}
.income__stat-num {
  color: #ffffff;
  font-size: 34rpx;
  font-weight: 700;
}
.income__stat-label {
  color: rgba(255, 255, 255, 0.6);
  font-size: 22rpx;
  margin-top: 6rpx;
}
.income__line {
  width: 2rpx;
  height: 48rpx;
  background: rgba(255, 255, 255, 0.15);
}

.entries {
  display: flex;
  flex-wrap: wrap;
  row-gap: 24rpx;
  padding: 28rpx 12rpx;
}
.entries__item {
  width: 25%;
  display: flex;
  flex-direction: column;
  align-items: center;
}
.entries__icon {
  width: 84rpx;
  height: 84rpx;
  background: #EAF0FF;
  border-radius: 24rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}
.entries__label {
  font-size: 22rpx;
  color: #4A5568;
  margin-top: 12rpx;
}

.lesson {
  display: flex;
  align-items: center;
  margin-top: 28rpx;
}
.lesson__time {
  display: flex;
  flex-direction: column;
  align-items: center;
  width: 92rpx;
}
.lesson__time-start {
  font-size: 28rpx;
  font-weight: 600;
  color: #1F2A44;
}
.lesson__time-end {
  font-size: 22rpx;
  color: #8A94A6;
  margin-top: 4rpx;
}
.lesson__divider {
  width: 4rpx;
  height: 64rpx;
  background: #2B4ACB;
  border-radius: 2rpx;
  margin: 0 22rpx;
}
.lesson__name {
  font-size: 29rpx;
  font-weight: 600;
  color: #1F2A44;
}
.lesson__action {
  background: #2B4ACB;
  color: #ffffff;
  font-size: 24rpx;
  font-weight: 600;
  padding: 12rpx 28rpx;
  border-radius: 28rpx;
}
.lesson__action.done {
  background: #F5F7FB;
  color: #8A94A6;
}

.publish {
  margin: 0 24rpx 24rpx;
  height: 92rpx;
  background: #122A54;
  border-radius: 46rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}
.publish__text {
  color: #ffffff;
  font-size: 30rpx;
  font-weight: 600;
  margin-left: 12rpx;
}
</style>
