<template>
  <view class="page">
    <!-- 用户信息头部 -->
    <view class="prof-head">
      <view :style="{ height: statusBarHeight + 'px' }"></view>
      <view class="prof-head__bar">
        <text class="prof-head__bar-title">个人中心</text>
        <view class="prof-head__gear" @click="go('/pages/common/settings/index')">
          <tl-icon name="gear" :size="36" color="#ffffff" />
        </view>
      </view>
      <view class="flex prof-head__user">
        <tl-avatar :name="user.name" :size="120" />
        <view style="margin-left:24rpx;" class="flex-1">
          <view class="flex">
            <text class="prof-head__name">{{ user.name }}</text>
            <view class="prof-head__role" @click="go('/pages/common/role-switch/index')">
              <tl-icon name="swap" :size="22" color="#ffffff" />
              <text class="prof-head__role-text">家长身份</text>
            </view>
          </view>
          <view class="prof-head__phone">{{ user.phone }}</view>
        </view>
      </view>

      <!-- 会员横幅 -->
      <view class="vip" @click="toast">
        <view class="vip__icon">
          <tl-icon name="crown" :size="36" color="#7A5200" />
        </view>
        <view class="flex-1">
          <view class="vip__title">开通会员</view>
          <view class="vip__sub">尊享课程折扣、专属客服等权益</view>
        </view>
        <view class="vip__btn">查看更多权益</view>
      </view>
    </view>

    <!-- 我的订单 -->
    <view class="card" style="margin-top:-56rpx;">
      <view class="flex-between">
        <text class="t-title">我的订单</text>
        <text class="t-sub" @click="go('/pages/parent/orders/index')">全部 ›</text>
      </view>
      <view class="order-entries">
        <view class="order-entries__item" v-for="(o, i) in orderEntries" :key="i" @click="go('/pages/parent/orders/index')">
          <view class="order-entries__icon">
            <tl-icon :name="o.icon" :size="36" color="#2B4ACB" />
          </view>
          <text class="order-entries__label">{{ o.label }}</text>
        </view>
      </view>
    </view>

    <!-- 常用功能 -->
    <view class="card menu">
      <view class="menu__row" v-for="(m, i) in menus" :key="i" @click="onMenu(m)">
        <view class="flex">
          <view class="menu__icon">
            <tl-icon :name="m.icon" :size="32" color="#2B4ACB" />
          </view>
          <text class="menu__label">{{ m.label }}</text>
        </view>
        <text class="menu__arrow">›</text>
      </view>
    </view>

    <!-- 身份服务 -->
    <view class="card menu">
      <view class="menu__row" v-for="(m, i) in roleMenus" :key="i" @click="onMenu(m)">
        <view class="flex">
          <view class="menu__icon">
            <tl-icon :name="m.icon" :size="32" color="#2B4ACB" />
          </view>
          <text class="menu__label">{{ m.label }}</text>
        </view>
        <text class="menu__arrow">›</text>
      </view>
    </view>

    <tl-tabbar role="parent" :current="4" />
  </view>
</template>

<script>
import { getStatusBarHeight } from '@/utils/system.js'
import { fetchParentProfile } from '@/api/parent.js'

export default {
  data() {
    return {
      statusBarHeight: 20,
      user: { name: '', phone: '' },
      orderEntries: [
        { icon: 'card', label: '待支付' },
        { icon: 'calendar', label: '待上课' },
        { icon: 'play', label: '进行中' },
        { icon: 'check-circle', label: '已完成' },
        { icon: 'ban', label: '已取消' }
      ],
      menus: [
        { icon: 'book', label: '我的课程', url: '/pages/parent/lesson-monitor/index' },
        { icon: 'chart', label: '学习报告', url: '/pages/parent/study-report/index' },
        { icon: 'star', label: '我的收藏', url: '/pages/parent/favorites/index' },
        { icon: 'ticket', label: '优惠券', url: '' },
        { icon: 'headset', label: '帮助与反馈', url: '' }
      ],
      roleMenus: [
        { icon: 'swap', label: '切换身份', url: '/pages/common/role-switch/index' },
        { icon: 'blackboard', label: '成为教师', url: '/pages/common/become-teacher/index' },
        { icon: 'gear', label: '设置', url: '/pages/common/settings/index' }
      ]
    }
  },
  created() {
    this.statusBarHeight = getStatusBarHeight()
  },
  onShow() {
    fetchParentProfile().then(data => {
      this.user = data
    })
  },
  methods: {
    go(url) {
      uni.navigateTo({ url })
    },
    onMenu(m) {
      if (m.url) {
        uni.navigateTo({ url: m.url })
      } else {
        uni.showToast({ title: '功能演示', icon: 'none' })
      }
    },
    toast() {
      uni.showToast({ title: '会员权益（演示）', icon: 'none' })
    }
  }
}
</script>

<style scoped>
.prof-head {
  background: linear-gradient(160deg, #122A54, #1B3868);
  padding: 0 32rpx 100rpx;
}
.prof-head__bar {
  height: 88rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
}
.prof-head__bar-title {
  color: #ffffff;
  font-size: 34rpx;
  font-weight: 600;
}
.prof-head__gear {
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
}
.prof-head__user {
  margin-top: 16rpx;
}
.prof-head__name {
  color: #ffffff;
  font-size: 38rpx;
  font-weight: 700;
}
.prof-head__role {
  display: flex;
  align-items: center;
  background: rgba(255, 255, 255, 0.16);
  border-radius: 999rpx;
  padding: 8rpx 20rpx;
  margin-left: 20rpx;
}
.prof-head__role-text {
  color: #ffffff;
  font-size: 22rpx;
  margin-left: 8rpx;
}
.prof-head__phone {
  color: rgba(255, 255, 255, 0.65);
  font-size: 26rpx;
  margin-top: 10rpx;
}

.vip {
  display: flex;
  align-items: center;
  background: linear-gradient(120deg, #FFE9B8, #F7C56A);
  border-radius: 24rpx;
  padding: 24rpx;
  margin-top: 36rpx;
}
.vip__icon {
  width: 68rpx;
  height: 68rpx;
  background: rgba(255, 255, 255, 0.5);
  border-radius: 18rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 20rpx;
}
.vip__title {
  font-size: 28rpx;
  font-weight: 700;
  color: #5C3D00;
}
.vip__sub {
  font-size: 22rpx;
  color: #8A6A24;
  margin-top: 4rpx;
}
.vip__btn {
  background: #122A54;
  color: #FFE9B8;
  font-size: 22rpx;
  border-radius: 999rpx;
  padding: 12rpx 24rpx;
}

.order-entries {
  display: flex;
  justify-content: space-between;
  margin-top: 28rpx;
  padding: 0 8rpx;
}
.order-entries__item {
  display: flex;
  flex-direction: column;
  align-items: center;
}
.order-entries__icon {
  width: 76rpx;
  height: 76rpx;
  background: #EAF0FF;
  border-radius: 20rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}
.order-entries__label {
  font-size: 22rpx;
  color: #4A5568;
  margin-top: 10rpx;
}

.menu {
  padding: 8rpx 28rpx;
}
.menu__row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 28rpx 0;
  border-bottom: 2rpx solid #F5F7FB;
}
.menu__row:last-child {
  border-bottom: none;
}
.menu__icon {
  width: 64rpx;
  height: 64rpx;
  background: #EAF0FF;
  border-radius: 16rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 20rpx;
}
.menu__label {
  font-size: 28rpx;
  color: #1F2A44;
}
.menu__arrow {
  font-size: 36rpx;
  color: #C9D3E6;
}
</style>
