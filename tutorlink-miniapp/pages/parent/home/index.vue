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
        <text class="home-top__search-ph">搜索老师 / 课程 / 科目</text>
      </view>
    </view>

    <!-- Banner -->
    <view class="banner">
      <view class="banner__text">
        <view class="banner__title">找好老师</view>
        <view class="banner__title">就上 TutorLink</view>
        <view class="banner__btn">立即找老师</view>
      </view>
      <view class="banner__figure">
        <tl-icon name="blackboard" :size="96" color="rgba(255,255,255,0.85)" />
      </view>
    </view>

    <!-- 功能八宫格 -->
    <view class="card entries">
      <view class="entries__item" v-for="(e, i) in entries" :key="i" @click="e.url && go(e.url)">
        <view class="entries__icon">
          <tl-icon :name="e.icon" :size="40" color="#2B4ACB" />
        </view>
        <text class="entries__label">{{ e.label }}</text>
      </view>
    </view>

    <!-- 孩子学习卡片 -->
    <view class="kid-card">
      <view class="flex-between">
        <view class="flex">
          <view class="kid-card__avatar">
            <tl-icon name="child" :size="36" color="#ffffff" />
          </view>
          <view style="margin-left:20rpx;">
            <view class="kid-card__name">{{ kid.name }}</view>
            <view class="kid-card__grade">{{ kid.grade }}</view>
          </view>
        </view>
        <view class="kid-card__switch" @click="go('/pages/login/children/index')">
          <tl-icon name="swap" :size="24" color="rgba(255,255,255,0.85)" />
          <text class="kid-card__switch-text">切换</text>
        </view>
      </view>
      <view class="kid-card__progress-row">
        <text class="kid-card__progress-label">学习进度</text>
        <text class="kid-card__progress-val">{{ kid.studyText }}</text>
      </view>
      <view class="kid-card__bar">
        <view class="kid-card__bar-inner" :style="{ width: kid.progress + '%' }"></view>
      </view>
    </view>

    <!-- 近期课程 -->
    <view class="card">
      <view class="flex-between">
        <text class="t-title">近期课程</text>
        <text class="t-sub" @click="go('/pages/parent/schedule/index')">全部 ›</text>
      </view>
      <view class="lesson" v-if="recentLesson" @click="go('/pages/parent/lesson-monitor/index?lessonNo=' + recentLesson.lessonNo)">
        <view class="lesson__icon">
          <tl-icon name="book-open" :size="36" color="#2B4ACB" />
        </view>
        <view class="flex-1" style="margin-left:20rpx;">
          <view class="lesson__name">{{ recentLesson.name }}</view>
          <view class="t-sub" style="margin-top:8rpx;">{{ recentLesson.time }}</view>
        </view>
        <view class="lesson__btn" @click.stop="go('/pages/parent/study-report/index')">查看学习报告</view>
      </view>
    </view>

    <!-- 为你推荐 -->
    <view class="card">
      <view class="flex-between">
        <text class="t-title">为你推荐</text>
        <text class="t-sub" @click="go('/pages/parent/find-teacher/index')">更多 ›</text>
      </view>
      <view
        class="teacher"
        v-for="(t, i) in teachers"
        :key="i"
        @click="go('/pages/parent/teacher-detail/index?id=' + t.id)"
      >
        <tl-avatar :name="t.name" :size="100" />
        <view class="flex-1 teacher__info">
          <view class="flex-between">
            <text class="teacher__name">{{ t.name }}</text>
            <text class="t-price">¥{{ t.price }}<text class="teacher__unit">/小时</text></text>
          </view>
          <view class="t-sub teacher__line">{{ t.desc }}</view>
          <view class="flex teacher__bottom">
            <tl-icon name="star-fill" :size="24" color="#F7A400" />
            <text class="teacher__rate">{{ t.rate }}</text>
            <text class="t-sub" style="margin-left:16rpx;">{{ t.students }}人已购</text>
          </view>
        </view>
      </view>
    </view>

    <tl-tabbar role="parent" :current="0" />
  </view>
</template>

<script>
import { getStatusBarHeight } from '@/utils/system.js'
import { fetchParentHome } from '@/api/parent.js'

export default {
  data() {
    return {
      statusBarHeight: 20,
      entries: [
        { icon: 'users', label: '推荐老师', url: '/pages/parent/find-teacher/index' },
        { icon: 'book-open', label: '选课程', url: '/pages/parent/find-teacher/index' },
        { icon: 'chart', label: '学习报告', url: '/pages/parent/study-report/index' },
        { icon: 'location', label: '附近老师', url: '/pages/parent/find-teacher/index' },
        { icon: 'star', label: '收藏', url: '/pages/parent/favorites/index' },
        { icon: 'gift', label: '优惠活动', url: '' },
        { icon: 'calendar-check', label: '学习计划', url: '/pages/parent/schedule/index' },
        { icon: 'dots', label: '更多', url: '' }
      ],
      kid: { name: '', grade: '', progress: 0, studyText: '' },
      recentLesson: null,
      teachers: []
    }
  },
  created() {
    this.statusBarHeight = getStatusBarHeight()
  },
  onShow() {
    this.loadHome()
  },
  methods: {
    loadHome() {
      fetchParentHome().then((data) => {
        this.kid = data.kid || this.kid
        this.recentLesson = data.recentLesson || null
        this.teachers = data.teachers || []
      })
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

.banner {
  margin: 24rpx;
  background: linear-gradient(120deg, #16345F 0%, #2B4ACB 100%);
  border-radius: 24rpx;
  padding: 36rpx 32rpx;
  display: flex;
  align-items: center;
  justify-content: space-between;
  overflow: hidden;
}
.banner__title {
  color: #ffffff;
  font-size: 38rpx;
  font-weight: 700;
  line-height: 1.4;
}
.banner__btn {
  margin-top: 22rpx;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  background: #F7A400;
  color: #122A54;
  font-size: 24rpx;
  font-weight: 600;
  border-radius: 32rpx;
  padding: 10rpx 28rpx;
  width: fit-content;
}
.banner__figure {
  line-height: 1;
}

.entries {
  display: flex;
  flex-wrap: wrap;
  padding: 28rpx 12rpx 8rpx;
}
.entries__item {
  width: 25%;
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 28rpx;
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

.kid-card {
  margin: 0 24rpx 24rpx;
  background: linear-gradient(135deg, #122A54 0%, #1B3868 100%);
  border-radius: 24rpx;
  padding: 30rpx 28rpx;
}
.kid-card__avatar {
  width: 76rpx;
  height: 76rpx;
  background: rgba(255, 255, 255, 0.12);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}
.kid-card__name {
  color: #ffffff;
  font-size: 30rpx;
  font-weight: 600;
}
.kid-card__grade {
  color: rgba(255, 255, 255, 0.6);
  font-size: 22rpx;
  margin-top: 6rpx;
}
.kid-card__switch {
  display: flex;
  align-items: center;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 26rpx;
  padding: 8rpx 20rpx;
}
.kid-card__switch-text {
  color: rgba(255, 255, 255, 0.85);
  font-size: 22rpx;
  margin-left: 8rpx;
}
.kid-card__progress-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 30rpx;
}
.kid-card__progress-label {
  color: rgba(255, 255, 255, 0.85);
  font-size: 24rpx;
}
.kid-card__progress-val {
  color: rgba(255, 255, 255, 0.6);
  font-size: 22rpx;
}
.kid-card__bar {
  margin-top: 16rpx;
  height: 14rpx;
  background: rgba(255, 255, 255, 0.15);
  border-radius: 8rpx;
  overflow: hidden;
}
.kid-card__bar-inner {
  height: 100%;
  background: linear-gradient(90deg, #3E6AE1, #7DA0FF);
  border-radius: 8rpx;
}

.lesson {
  display: flex;
  align-items: center;
  margin-top: 24rpx;
}
.lesson__icon {
  width: 80rpx;
  height: 80rpx;
  background: #EAF0FF;
  border-radius: 20rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.lesson__name {
  font-size: 28rpx;
  font-weight: 600;
  color: #1F2A44;
}
.lesson__btn {
  background: #2B4ACB;
  color: #ffffff;
  font-size: 22rpx;
  border-radius: 28rpx;
  padding: 10rpx 22rpx;
  flex-shrink: 0;
}

.teacher {
  display: flex;
  margin-top: 28rpx;
}
.teacher__info {
  margin-left: 22rpx;
}
.teacher__name {
  font-size: 30rpx;
  font-weight: 600;
}
.teacher__line {
  margin-top: 8rpx;
}
.teacher__bottom {
  margin-top: 10rpx;
}
.teacher__rate {
  color: #F7A400;
  font-size: 24rpx;
  margin-left: 8rpx;
}
.teacher__unit {
  font-size: 22rpx;
  color: #8A94A6;
  font-weight: 400;
}
</style>
