<template>
  <view class="page">
    <tl-navbar title="" right-icon="⊕" />

    <!-- 教师信息头部 -->
    <view class="head">
      <view class="flex">
        <tl-avatar name="李老师" :size="120" />
        <view class="flex-1" style="margin-left:24rpx;">
          <view class="flex-between">
            <view class="flex">
              <text class="head__name">李老师</text>
              <text class="head__cert">已认证</text>
            </view>
            <text class="t-star" style="font-size:26rpx;">★ 4.9</text>
          </view>
          <view class="head__line">高中数学 · 5年教龄</view>
        </view>
      </view>
      <!-- 数据统计 -->
      <view class="head__stats">
        <view class="head__stat">
          <text class="head__stat-num">128</text>
          <text class="head__stat-label">学生</text>
        </view>
        <view class="head__stat">
          <text class="head__stat-num">156</text>
          <text class="head__stat-label">订单</text>
        </view>
        <view class="head__stat">
          <text class="head__stat-num">4.9</text>
          <text class="head__stat-label">评分</text>
        </view>
      </view>
    </view>

    <!-- 我的服务 -->
    <view class="card" style="margin-top:-50rpx;">
      <view class="flex-between">
        <text class="t-title">我的服务</text>
        <text class="t-sub">更多 ›</text>
      </view>
      <view class="grid">
        <view class="grid__item" v-for="(s, i) in services" :key="i" @click="s.url && go(s.url)">
          <view class="grid__icon">{{ s.icon }}</view>
          <text class="grid__label">{{ s.label }}</text>
        </view>
      </view>
    </view>

    <!-- 更多功能 -->
    <view class="card">
      <view class="flex-between">
        <text class="t-title">更多功能</text>
        <text class="t-sub">更多 ›</text>
      </view>
      <view class="grid">
        <view class="grid__item" v-for="(f, i) in features" :key="i" @click="f.url && go(f.url)">
          <view class="grid__icon">{{ f.icon }}</view>
          <text class="grid__label">{{ f.label }}</text>
        </view>
      </view>
    </view>

    <tl-tabbar role="teacher" :current="3" />
  </view>
</template>

<script>
export default {
  data() {
    return {
      services: [
        { icon: '📘', label: '我的课程', url: '/pages/teacher/courses/index' },
        { icon: '📋', label: '我的订单', url: '/pages/teacher/orders/index' },
        { icon: '📅', label: '我的课表', url: '/pages/teacher/schedule/index' },
        { icon: '👥', label: '学生管理', url: '/pages/teacher/students/index' },
        { icon: '💰', label: '收入管理', url: '/pages/teacher/income/index' },
        { icon: '⭐', label: '我的评价', url: '/pages/teacher/reviews/index' },
        { icon: '🧡', label: '收藏夹', url: '' },
        { icon: '📊', label: '流量互动', url: '/pages/teacher/course-data/index' }
      ],
      features: [
        { icon: '🤝', label: '邀请好友', url: '' },
        { icon: '🛡️', label: '教师认证', url: '' },
        { icon: '🎧', label: '帮助中心', url: '' },
        { icon: '💬', label: '意见反馈', url: '/pages/teacher/settings/index' }
      ]
    }
  },
  methods: {
    go(url) {
      uni.navigateTo({ url })
    }
  }
}
</script>

<style scoped>
.head {
  background: #122A54;
  margin-top: -2rpx;
  padding: 10rpx 32rpx 90rpx;
}
.head__name {
  color: #ffffff;
  font-size: 38rpx;
  font-weight: 700;
}
.head__cert {
  background: #F7A400;
  color: #122A54;
  font-size: 20rpx;
  border-radius: 8rpx;
  padding: 2rpx 12rpx;
  margin-left: 16rpx;
  font-weight: 600;
}
.head__line {
  color: rgba(255, 255, 255, 0.65);
  font-size: 24rpx;
  margin-top: 10rpx;
}
.head__stats {
  display: flex;
  margin-top: 30rpx;
  background: rgba(255, 255, 255, 0.08);
  border-radius: 20rpx;
  padding: 22rpx 0;
}
.head__stat {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
}
.head__stat-num {
  color: #ffffff;
  font-size: 36rpx;
  font-weight: 700;
}
.head__stat-label {
  color: rgba(255, 255, 255, 0.6);
  font-size: 22rpx;
  margin-top: 6rpx;
}

.grid {
  display: flex;
  flex-wrap: wrap;
  margin-top: 12rpx;
}
.grid__item {
  width: 25%;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20rpx 0;
}
.grid__icon {
  width: 80rpx;
  height: 80rpx;
  background: #F5F7FB;
  border-radius: 20rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 36rpx;
}
.grid__label {
  font-size: 22rpx;
  color: #4A5568;
  margin-top: 10rpx;
}
</style>
