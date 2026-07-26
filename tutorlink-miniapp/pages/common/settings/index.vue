<template>
  <view class="st">
    <view class="st__hero">
      <view :style="{ height: statusBarHeight + 'px' }"></view>
      <view class="st__nav">
        <text class="st__back" @click="back">‹</text>
        <text class="st__nav-title">设置</text>
      </view>
    </view>

    <view class="st__sheet">
      <view class="card menu-card">
        <view class="menu" v-for="(m, i) in menus" :key="i" @click="go(m)">
          <view class="menu__icon">
            <tl-icon :name="m.icon" :size="32" color="#2B4ACB" />
          </view>
          <text class="menu__name">{{ m.name }}</text>
          <text v-if="m.extra" class="menu__extra">{{ m.extra }}</text>
          <text class="menu__arrow">›</text>
        </view>
      </view>

      <view class="card menu-card">
        <view class="menu" v-for="(m, i) in abouts" :key="i" @click="go(m)">
          <view class="menu__icon">
            <tl-icon :name="m.icon" :size="32" color="#2B4ACB" />
          </view>
          <text class="menu__name">{{ m.name }}</text>
          <text v-if="m.extra" class="menu__extra">{{ m.extra }}</text>
          <text class="menu__arrow">›</text>
        </view>
      </view>

      <view class="st__logout" @click="logout">退出登录</view>
    </view>
  </view>
</template>

<script>
import { getStatusBarHeight } from '@/utils/system.js'
import { logout } from '@/api/auth.js'
import { clearAuth } from '@/utils/request.js'

export default {
  data() {
    return {
      statusBarHeight: 20,
      menus: [
        { icon: 'lock', name: '账号与安全', url: '' },
        { icon: 'id-card', name: '身份管理', url: '/pages/common/identity-manage/index' },
        { icon: 'child', name: '孩子管理', url: '/pages/login/children/index' },
        { icon: 'bell', name: '消息通知', url: '' },
        { icon: 'eye', name: '隐私设置', url: '' }
      ],
      abouts: [
        { icon: 'broom', name: '清除缓存', extra: '12.5MB', url: '' },
        { icon: 'info', name: '关于我们', extra: '版本号 1.0.0', url: '' }
      ]
    }
  },
  created() {
    this.statusBarHeight = getStatusBarHeight()
  },
  methods: {
    back() {
      uni.navigateBack()
    },
    go(m) {
      if (m.url) {
        uni.navigateTo({ url: m.url })
      } else if (m.icon === 'broom') {
        uni.showToast({ title: '缓存已清除', icon: 'none' })
      } else {
        uni.showToast({ title: '功能演示', icon: 'none' })
      }
    },
    logout() {
      uni.showModal({
        title: '提示',
        content: '确定退出登录吗？',
        success: (res) => {
          if (res.confirm) {
            logout()
              .catch(() => {})
              .finally(() => {
                clearAuth()
                uni.reLaunch({ url: '/pages/index/index' })
              })
          }
        }
      })
    }
  }
}
</script>

<style scoped>
.st {
  min-height: 100vh;
  background: linear-gradient(180deg, #0E1E3E 0%, #122A54 60%, #1B3868 100%);
  display: flex;
  flex-direction: column;
}
.st__hero {
  padding-bottom: 40rpx;
}
.st__nav {
  height: 88rpx;
  display: flex;
  align-items: center;
  padding: 0 32rpx;
  position: relative;
}
.st__back {
  color: #ffffff;
  font-size: 56rpx;
  line-height: 1;
  padding: 0 20rpx 6rpx 0;
}
.st__nav-title {
  position: absolute;
  left: 50%;
  transform: translateX(-50%);
  color: #ffffff;
  font-size: 34rpx;
  font-weight: 600;
}
.st__sheet {
  flex: 1;
  background: #F5F7FB;
  border-radius: 40rpx 40rpx 0 0;
  padding: 32rpx 0 60rpx;
}
.menu-card {
  padding: 8rpx 28rpx;
  margin-top: 0;
}
.menu-card + .menu-card {
  margin-top: 24rpx;
}
.menu {
  display: flex;
  align-items: center;
  padding: 28rpx 0;
  border-bottom: 1rpx solid #F0F3F9;
}
.menu:last-child {
  border-bottom: none;
}
.menu__icon {
  width: 64rpx;
  height: 64rpx;
  background: #EAF0FF;
  border-radius: 18rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 22rpx;
}
.menu__name {
  flex: 1;
  font-size: 28rpx;
  color: #1F2A44;
}
.menu__extra {
  font-size: 24rpx;
  color: #A8B2C4;
  margin-right: 8rpx;
}
.menu__arrow {
  font-size: 36rpx;
  color: #C9D3E6;
}
.st__logout {
  margin: 48rpx 32rpx 0;
  background: #ffffff;
  border-radius: 24rpx;
  text-align: center;
  padding: 30rpx;
  font-size: 30rpx;
  color: #E5484D;
  font-weight: 600;
}
</style>
