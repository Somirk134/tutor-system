<template>
  <view class="page">
    <tl-navbar title="我的" :show-back="false" right-icon="gear" />

    <!-- 教师信息头部 -->
    <view class="head">
      <view class="flex">
        <tl-avatar :name="user.name" :size="120" />
        <view class="flex-1" style="margin-left:24rpx;">
          <view class="flex-between">
            <view class="flex">
              <text class="head__name">{{ user.name }}</text>
              <text class="head__cert">{{ user.cert }}</text>
            </view>
            <view class="flex">
              <tl-icon name="star-fill" :size="26" color="#F7A400" />
              <text class="t-star" style="font-size:26rpx;margin-left:8rpx;">{{ user.rating }}</text>
            </view>
          </view>
          <view class="head__line">{{ user.line }}</view>
        </view>
      </view>
      <!-- 数据统计 -->
      <view class="head__stats">
        <view class="head__stat">
          <text class="head__stat-num">{{ user.students }}</text>
          <text class="head__stat-label">学生</text>
        </view>
        <view class="head__stat">
          <text class="head__stat-num">{{ user.orders }}</text>
          <text class="head__stat-label">订单</text>
        </view>
        <view class="head__stat">
          <text class="head__stat-num">{{ user.score }}</text>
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
        <view class="grid__item" v-for="(s, i) in services" :key="i" @click="onMenu(s)">
          <view class="grid__icon"><tl-icon :name="s.icon" :size="40" color="#2B4ACB" /></view>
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
        <view class="grid__item" v-for="(f, i) in features" :key="i" @click="onMenu(f)">
          <view class="grid__icon"><tl-icon :name="f.icon" :size="40" color="#2B4ACB" /></view>
          <text class="grid__label">{{ f.label }}</text>
        </view>
      </view>
    </view>

    <tl-tabbar role="teacher" :current="3" />
  </view>
</template>

<script>
import { fetchTeacherProfile } from '@/api/teacher.js'

export default {
  data() {
    return {
      user: { name: '', cert: '', rating: '', line: '', students: 0, orders: 0, score: '' },
      services: [
        { icon: 'book', label: '我的课程', url: '/pages/teacher/courses/index' },
        { icon: 'list', label: '我的订单', url: '/pages/teacher/orders/index' },
        { icon: 'calendar', label: '我的课表', url: '/pages/teacher/schedule/index' },
        { icon: 'users', label: '学生管理', url: '/pages/teacher/students/index' },
        { icon: 'wallet', label: '收入管理', url: '/pages/teacher/income/index' },
        { icon: 'star', label: '我的评价', url: '/pages/teacher/reviews/index' },
        { icon: 'chart', label: '流量互动', url: '/pages/teacher/course-data/index' },
        { icon: 'swap', label: '切换身份', url: '/pages/common/role-switch/index' }
      ],
      features: [
        { icon: 'users', label: '邀请好友', url: '' },
        { icon: 'check-circle', label: '教师认证', url: '' },
        { icon: 'headset', label: '帮助中心', url: '' },
        { icon: 'gear', label: '设置', url: '/pages/common/settings/index' }
      ]
    }
  },
  onShow() {
    this.loadData()
  },
  methods: {
    async loadData() {
      try {
        this.user = await fetchTeacherProfile()
      } catch (e) {
        // 请求层已统一提示
      }
    },
    go(url) {
      uni.navigateTo({ url })
    },
    onMenu(m) {
      if (m.url) {
        uni.navigateTo({ url: m.url })
      } else {
        uni.showToast({ title: '功能演示', icon: 'none' })
      }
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
  background: #EAF0FF;
  border-radius: 20rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}
.grid__label {
  font-size: 22rpx;
  color: #4A5568;
  margin-top: 10rpx;
}
</style>
