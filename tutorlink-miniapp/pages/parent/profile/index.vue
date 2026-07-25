<template>
  <view class="page">
    <tl-navbar title="我的" :show-back="true" right-icon="⊕" />

    <!-- 用户信息头部 -->
    <view class="prof-head">
      <view class="flex">
        <tl-avatar name="张同学家长" :size="120" />
        <view style="margin-left:24rpx;">
          <view class="prof-head__name">张同学家长</view>
          <view class="prof-head__phone">138****5678</view>
        </view>
      </view>
    </view>

    <!-- 我的订单 -->
    <view class="card" style="margin-top:-60rpx;">
      <view class="flex-between">
        <text class="t-title">我的订单</text>
        <text class="t-sub" @click="go('/pages/parent/orders/index')">全部 ›</text>
      </view>
      <view class="order-entries">
        <view class="order-entries__item" v-for="(o, i) in orderEntries" :key="i" @click="go('/pages/parent/orders/index')">
          <view class="order-entries__icon">
            <tl-icon :name="o.icon" :size="36" color="#122A54" />
          </view>
          <text class="order-entries__label">{{ o.label }}</text>
        </view>
      </view>
    </view>

    <!-- 功能菜单 -->
    <view class="card menu">
      <view class="menu__row" v-for="(m, i) in menus" :key="i" @click="m.url && go(m.url)">
        <view class="flex">
          <view class="menu__icon">
            <tl-icon :name="m.icon" :size="32" color="#3E6AE1" />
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
export default {
  data() {
    return {
      orderEntries: [
        { icon: 'card', label: '待支付' },
        { icon: 'calendar', label: '待上课' },
        { icon: 'play', label: '进行中' },
        { icon: 'check-circle', label: '已完成' },
        { icon: 'ban', label: '已取消' }
      ],
      menus: [
        { icon: 'book', label: '我的课程', url: '/pages/parent/course-learning/index' },
        { icon: 'chart', label: '学习报告', url: '/pages/parent/study-report/index' },
        { icon: 'star', label: '我的收藏', url: '/pages/parent/favorites/index' },
        { icon: 'ticket', label: '优惠券', url: '' },
        { icon: 'gear', label: '设置', url: '' },
        { icon: 'headset', label: '帮助与反馈', url: '' }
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
.prof-head {
  background: #122A54;
  padding: 30rpx 32rpx 110rpx;
}
.prof-head__name {
  color: #ffffff;
  font-size: 36rpx;
  font-weight: 700;
}
.prof-head__phone {
  color: rgba(255, 255, 255, 0.65);
  font-size: 26rpx;
  margin-top: 10rpx;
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
  background: #F5F7FB;
  border-radius: 20rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 34rpx;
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
  font-size: 30rpx;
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
