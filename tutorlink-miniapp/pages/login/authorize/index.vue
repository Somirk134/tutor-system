<template>
  <view class="auth">
    <view :style="{ height: statusBarHeight + 'px' }"></view>
    <view class="auth__nav">
      <text class="auth__back" @click="skip">‹</text>
    </view>

    <view class="auth__body">
      <view class="auth__shield">
        <tl-icon name="shield-check" :size="110" color="#ffffff" />
      </view>
      <view class="auth__title">微信授权登录</view>
      <view class="auth__sub">登录后可体验 TutorLink 更多功能</view>

      <view class="auth__points">
        <view class="auth__point">
          <view class="auth__point-icon">
            <tl-icon name="user" :size="28" color="#ffffff" />
          </view>
          <text class="auth__point-text">获取你的昵称、头像</text>
        </view>
        <view class="auth__point">
          <view class="auth__point-icon">
            <tl-icon name="lock" :size="28" color="#ffffff" />
          </view>
          <text class="auth__point-text">保障你的账号安全</text>
        </view>
      </view>
    </view>

    <view class="auth__foot">
      <view class="auth__wx-btn" @click="go('/pages/login/identity/index')">
        <tl-icon name="wechat" :size="34" color="#122A54" />
        <text class="auth__wx-text">微信授权登录</text>
      </view>
      <view class="auth__skip" @click="skip">暂不登录</view>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      statusBarHeight: 20
    }
  },
  created() {
    const info = uni.getSystemInfoSync()
    this.statusBarHeight = info.statusBarHeight || 20
  },
  methods: {
    go(url) {
      uni.navigateTo({ url })
    },
    skip() {
      uni.navigateBack()
    }
  }
}
</script>

<style scoped>
.auth {
  min-height: 100vh;
  background: linear-gradient(180deg, #0E1E3E 0%, #122A54 55%, #1B3868 100%);
  display: flex;
  flex-direction: column;
}
.auth__nav {
  height: 88rpx;
  display: flex;
  align-items: center;
  padding: 0 32rpx;
}
.auth__back {
  color: #ffffff;
  font-size: 56rpx;
  line-height: 1;
  padding: 0 20rpx 6rpx 0;
}
.auth__body {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 0 56rpx;
}
.auth__shield {
  width: 240rpx;
  height: 240rpx;
  background: rgba(255, 255, 255, 0.1);
  border: 2rpx solid rgba(255, 255, 255, 0.16);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}
.auth__title {
  font-size: 44rpx;
  font-weight: 700;
  color: #ffffff;
  margin-top: 56rpx;
}
.auth__sub {
  font-size: 26rpx;
  color: rgba(255, 255, 255, 0.6);
  margin-top: 18rpx;
}
.auth__points {
  margin-top: 72rpx;
  width: 100%;
  background: rgba(255, 255, 255, 0.08);
  border-radius: 24rpx;
  padding: 36rpx 40rpx;
}
.auth__point {
  display: flex;
  align-items: center;
}
.auth__point + .auth__point {
  margin-top: 30rpx;
}
.auth__point-icon {
  width: 56rpx;
  height: 56rpx;
  background: rgba(255, 255, 255, 0.12);
  border-radius: 16rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}
.auth__point-text {
  font-size: 27rpx;
  color: rgba(255, 255, 255, 0.85);
  margin-left: 20rpx;
}
.auth__foot {
  padding: 40rpx 56rpx 90rpx;
}
.auth__wx-btn {
  height: 96rpx;
  background: #ffffff;
  border-radius: 48rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 12rpx 32rpx rgba(0, 0, 0, 0.2);
}
.auth__wx-text {
  color: #122A54;
  font-size: 32rpx;
  font-weight: 600;
  margin-left: 14rpx;
}
.auth__skip {
  text-align: center;
  font-size: 26rpx;
  color: rgba(255, 255, 255, 0.5);
  margin-top: 30rpx;
}
</style>
