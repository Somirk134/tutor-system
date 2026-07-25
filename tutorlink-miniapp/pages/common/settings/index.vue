<template>
  <view class="page-no-tab">
    <tl-navbar title="设置" />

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

    <view class="logout" @click="logout">退出登录</view>
  </view>
</template>

<script>
export default {
  data() {
    return {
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
  methods: {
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
            uni.reLaunch({ url: '/pages/index/index' })
          }
        }
      })
    }
  }
}
</script>

<style scoped>
.menu-card {
  padding: 8rpx 28rpx;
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
.logout {
  margin: 48rpx 32rpx;
  background: #ffffff;
  border-radius: 24rpx;
  text-align: center;
  padding: 30rpx;
  font-size: 30rpx;
  color: #E5484D;
  font-weight: 600;
}
</style>
