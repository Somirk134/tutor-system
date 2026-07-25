<template>
  <view class="page-no-tab">
    <tl-navbar title="设置中心" right-icon="⊕" />

    <!-- 设置菜单 -->
    <view class="card menu" style="margin-top:24rpx;">
      <view class="menu__row" v-for="(m, i) in menus" :key="i">
        <view class="flex">
          <view class="menu__icon">{{ m.icon }}</view>
          <text class="menu__label">{{ m.label }}</text>
        </view>
        <view class="flex">
          <text class="t-sub" v-if="m.extra">{{ m.extra }}</text>
          <text class="menu__arrow">›</text>
        </view>
      </view>
    </view>

    <!-- 退出登录 -->
    <view style="padding: 40rpx 24rpx 0;">
      <view class="btn-primary" @click="logout">退出登录</view>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      menus: [
        { icon: '🔐', label: '账号与安全', extra: '' },
        { icon: '🔑', label: '修改密码', extra: '' },
        { icon: '💳', label: '支付设置', extra: '' },
        { icon: '📳', label: '活动设置', extra: '' },
        { icon: '🔔', label: '通知设置', extra: '' },
        { icon: '🖥️', label: '隐私设置', extra: '' },
        { icon: '🧹', label: '清除缓存', extra: '' },
        { icon: 'ℹ️', label: '关于我们', extra: '版本号 1.0.0' }
      ]
    }
  },
  methods: {
    logout() {
      uni.reLaunch({ url: '/pages/index/index' })
    }
  }
}
</script>

<style scoped>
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
  margin-left: 12rpx;
}
</style>
