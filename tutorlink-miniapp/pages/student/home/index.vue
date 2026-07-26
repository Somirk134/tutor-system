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
        <view class="banner__title">高效学习</view>
        <view class="banner__title">只需在这里</view>
        <view class="banner__btn">去看看</view>
      </view>
      <view class="banner__figure">
        <tl-icon name="cap" :size="96" color="rgba(255,255,255,0.85)" />
      </view>
    </view>

    <!-- 功能入口 -->
    <view class="card entries">
      <view class="entries__item" v-for="(e, i) in entries" :key="i" @click="e.url && go(e.url)">
        <view class="entries__icon">
          <tl-icon :name="e.icon" :size="40" color="#2B4ACB" />
        </view>
        <text class="entries__label">{{ e.label }}</text>
      </view>
    </view>

    <!-- 进行中的课程 -->
    <view class="card" v-if="ongoing">
      <view class="t-title">进行中的课程</view>
      <view class="ongoing">
        <tl-avatar :name="ongoing.teacher" :size="88" />
        <view class="flex-1" style="margin-left:20rpx;">
          <view class="ongoing__name">{{ ongoing.name }}</view>
          <view class="t-sub" style="margin-top:8rpx;">{{ ongoing.teacher }} · {{ ongoing.time }}</view>
          <view class="ongoing__count">
            <tl-icon name="clock" :size="24" color="#F2622B" />
            <text class="ongoing__count-text">距开始 02:35:20</text>
          </view>
        </view>
        <view class="ongoing__btn" @click="go('/pages/student/lesson-space/index?lessonNo=' + ongoing.lessonNo)">进入课程</view>
      </view>
    </view>

    <!-- 推荐课程 -->
    <view class="card">
      <view class="flex-between">
        <text class="t-title">推荐课程</text>
        <text class="t-sub" @click="go('/pages/student/courses/index')">更多 ›</text>
      </view>
      <view
        class="course"
        v-for="(c, i) in courses"
        :key="i"
        @click="go('/pages/student/course-detail/index?id=' + c.id)"
      >
        <view class="course__icon">
          <tl-icon name="book-open" :size="40" color="#2B4ACB" />
        </view>
        <view class="flex-1" style="margin-left:20rpx;">
          <view class="course__name">{{ c.name }}</view>
          <view class="t-sub" style="margin-top:8rpx;">{{ c.desc }}</view>
          <view class="flex" style="margin-top:10rpx;">
            <tl-icon name="star-fill" :size="22" color="#F7A400" />
            <text class="course__rate">{{ c.rate }}</text>
            <text class="t-sub" style="margin-left:16rpx;">已售 {{ c.sold }} 课时</text>
          </view>
        </view>
        <text class="t-price">¥{{ c.price }}</text>
      </view>
    </view>

    <tl-tabbar role="student" :current="0" />
  </view>
</template>

<script>
import { getStatusBarHeight } from '@/utils/system.js'
import { fetchStudentHome } from '@/api/student.js'

export default {
  data() {
    return {
      statusBarHeight: 20,
      entries: [
        { icon: 'book', label: '我的课程', url: '/pages/student/courses/index' },
        { icon: 'edit', label: '题库练习', url: '/pages/student/practice/index' },
        { icon: 'file-text', label: '错题本', url: '/pages/student/mistakes/index' },
        { icon: 'calendar-check', label: '学习计划', url: '/pages/student/study-center/index' }
      ],
      ongoing: null,
      courses: []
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
        const data = await fetchStudentHome()
        this.ongoing = data.ongoing || null
        this.courses = data.courses || []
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

.ongoing {
  display: flex;
  align-items: center;
  margin-top: 24rpx;
}
.ongoing__name {
  font-size: 30rpx;
  font-weight: 600;
  color: #1F2A44;
}
.ongoing__count {
  display: flex;
  align-items: center;
  margin-top: 10rpx;
}
.ongoing__count-text {
  color: #F2622B;
  font-size: 24rpx;
  font-weight: 600;
  margin-left: 8rpx;
}
.ongoing__btn {
  background: #2B4ACB;
  color: #ffffff;
  font-size: 24rpx;
  border-radius: 30rpx;
  padding: 12rpx 28rpx;
  flex-shrink: 0;
}

.course {
  display: flex;
  align-items: center;
  margin-top: 28rpx;
}
.course__icon {
  width: 88rpx;
  height: 88rpx;
  background: #EAF0FF;
  border-radius: 22rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.course__name {
  font-size: 29rpx;
  font-weight: 600;
  color: #1F2A44;
}
.course__rate {
  color: #F7A400;
  font-size: 24rpx;
  margin-left: 8rpx;
}
</style>
