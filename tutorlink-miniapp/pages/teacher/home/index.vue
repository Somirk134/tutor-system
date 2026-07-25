<template>
  <view class="page">
    <!-- 顶部 -->
    <view class="top">
      <view :style="{ height: statusBarHeight + 'px' }"></view>
      <view class="top__bar">
        <text class="top__loc">◎ 北京市</text>
        <view class="top__brand">
          <text style="font-size:32rpx;margin-right:8rpx;">📘</text>
          <text class="top__name">TutorLink</text>
          <text class="top__badge">教</text>
        </view>
        <text class="top__caps">⊕</text>
      </view>

      <!-- 教师信息卡 -->
      <view class="tinfo">
        <tl-avatar name="李老师" :size="110" />
        <view class="flex-1" style="margin-left:24rpx;">
          <view class="flex-between">
            <text class="tinfo__name">李老师</text>
            <text class="t-star" style="font-size:26rpx;">★ 4.9</text>
          </view>
          <view class="tinfo__line">高中数学 · 5年教龄</view>
          <view class="tinfo__line">自由排课 中 ●</view>
        </view>
      </view>

      <!-- 数据统计 -->
      <view class="stats">
        <view class="stats__item">
          <text class="stats__num">128</text>
          <text class="stats__label">学生</text>
        </view>
        <view class="stats__item">
          <text class="stats__num">156</text>
          <text class="stats__label">订单</text>
        </view>
        <view class="stats__item">
          <text class="stats__num">98%</text>
          <text class="stats__label">好评率</text>
        </view>
      </view>
    </view>

    <!-- 分享banner -->
    <view class="banner">
      <view>
        <view class="banner__title">分享课程 赚取更多收入</view>
        <view class="banner__btn">去分享</view>
      </view>
      <view class="banner__icon">📣</view>
    </view>

    <!-- 功能入口 -->
    <view class="entries card">
      <view class="entries__item" v-for="(e, i) in entries" :key="i" @click="e.url && go(e.url)">
        <view class="entries__icon-wrap">
          <view class="entries__icon" :style="{ background: e.bg }">{{ e.icon }}</view>
          <view class="badge-dot entries__badge" v-if="e.count">{{ e.count }}</view>
        </view>
        <text class="entries__label">{{ e.label }}</text>
      </view>
    </view>

    <!-- 今日数据 -->
    <view class="card">
      <view class="flex-between">
        <text class="t-title">今日数据</text>
        <text class="t-sub">更多 ›</text>
      </view>
      <view class="today">
        <view class="today__item">
          <text class="today__num">2</text>
          <text class="today__label">待上课</text>
        </view>
        <view class="today__item">
          <text class="today__num">3</text>
          <text class="today__label">待确认</text>
        </view>
        <view class="today__item">
          <text class="today__num">1</text>
          <text class="today__label">新消息</text>
        </view>
        <view class="today__item">
          <text class="today__num" style="color:#F2622B;">¥560</text>
          <text class="today__label">今日收入</text>
        </view>
      </view>
    </view>

    <!-- 待处理事项 -->
    <view class="card">
      <view class="flex-between">
        <text class="t-title">待处理事项</text>
        <text class="t-sub">更多 ›</text>
      </view>
      <view class="todo" @click="go('/pages/teacher/orders/index')">
        <view>
          <view class="todo__title">订单待确认</view>
          <view class="t-sub" style="margin-top:8rpx;">有学生预约了新课程，请及时处理</view>
        </view>
        <view class="badge-dot">2</view>
      </view>
    </view>

    <tl-tabbar role="teacher" :current="0" />
  </view>
</template>

<script>
export default {
  data() {
    return {
      statusBarHeight: 20,
      entries: [
        { icon: '📝', label: '发布课程', bg: '#EAF0FF', count: 1, url: '/pages/teacher/course-publish/index' },
        { icon: '📖', label: '课程管理', bg: '#E8ECF5', url: '/pages/teacher/courses/index' },
        { icon: '📋', label: '订单管理', bg: '#FFF1E8', url: '/pages/teacher/orders/index' },
        { icon: '📅', label: '上课管理', bg: '#EAF0FF', url: '/pages/teacher/schedule/index' },
        { icon: '👥', label: '学生管理', bg: '#E6F7EF', url: '/pages/teacher/students/index' },
        { icon: '💰', label: '收入管理', bg: '#FFF7E0', url: '/pages/teacher/income/index' }
      ]
    }
  },
  created() {
    this.statusBarHeight = uni.getSystemInfoSync().statusBarHeight || 20
  },
  methods: {
    go(url) {
      uni.navigateTo({ url })
    }
  }
}
</script>

<style scoped>
.top {
  background: #122A54;
  padding-bottom: 36rpx;
  border-radius: 0 0 32rpx 32rpx;
}
.top__bar {
  height: 88rpx;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 28rpx;
  position: relative;
}
.top__loc {
  color: #ffffff;
  font-size: 26rpx;
}
.top__brand {
  display: flex;
  align-items: center;
  position: absolute;
  left: 50%;
  transform: translateX(-50%);
}
.top__name {
  color: #ffffff;
  font-size: 32rpx;
  font-weight: 700;
}
.top__badge {
  background: #F7A400;
  color: #122A54;
  font-size: 20rpx;
  border-radius: 8rpx;
  padding: 2rpx 10rpx;
  margin-left: 10rpx;
  font-weight: 700;
}
.top__caps {
  color: rgba(255, 255, 255, 0.85);
  font-size: 32rpx;
}
.tinfo {
  display: flex;
  align-items: center;
  padding: 20rpx 32rpx 0;
}
.tinfo__name {
  color: #ffffff;
  font-size: 36rpx;
  font-weight: 700;
}
.tinfo__line {
  color: rgba(255, 255, 255, 0.65);
  font-size: 24rpx;
  margin-top: 8rpx;
}
.stats {
  display: flex;
  margin: 32rpx 32rpx 0;
  background: rgba(255, 255, 255, 0.08);
  border-radius: 20rpx;
  padding: 24rpx 0;
}
.stats__item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
}
.stats__num {
  color: #ffffff;
  font-size: 38rpx;
  font-weight: 700;
}
.stats__label {
  color: rgba(255, 255, 255, 0.6);
  font-size: 22rpx;
  margin-top: 8rpx;
}

.banner {
  margin: 24rpx;
  background: linear-gradient(120deg, #2B4ACB 0%, #3E6AE1 100%);
  border-radius: 24rpx;
  padding: 32rpx;
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.banner__title {
  color: #ffffff;
  font-size: 30rpx;
  font-weight: 600;
}
.banner__btn {
  margin-top: 20rpx;
  display: inline-flex;
  background: #F7A400;
  color: #122A54;
  font-size: 22rpx;
  font-weight: 600;
  border-radius: 26rpx;
  padding: 8rpx 24rpx;
  width: fit-content;
}
.banner__icon {
  font-size: 80rpx;
}

.entries {
  display: flex;
  flex-wrap: wrap;
}
.entries__item {
  width: 33.33%;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 16rpx 0;
}
.entries__icon-wrap {
  position: relative;
}
.entries__icon {
  width: 88rpx;
  height: 88rpx;
  border-radius: 24rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 40rpx;
}
.entries__badge {
  position: absolute;
  top: -8rpx;
  right: -8rpx;
}
.entries__label {
  font-size: 22rpx;
  color: #4A5568;
  margin-top: 12rpx;
}

.today {
  display: flex;
  margin-top: 28rpx;
}
.today__item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
}
.today__num {
  font-size: 36rpx;
  font-weight: 700;
  color: #122A54;
}
.today__label {
  font-size: 22rpx;
  color: #8A94A6;
  margin-top: 8rpx;
}

.todo {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 20rpx;
  background: #F5F7FB;
  border-radius: 16rpx;
  padding: 24rpx;
}
.todo__title {
  font-size: 28rpx;
  font-weight: 600;
  color: #1F2A44;
}
</style>
