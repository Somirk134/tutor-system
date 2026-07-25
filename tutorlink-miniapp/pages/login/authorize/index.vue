<template>
  <view class="auth">
    <tl-navbar title="微信授权登录" />

    <view class="auth__body">
      <view class="auth__head">
        <view class="auth__title">微信授权登录</view>
        <view class="auth__sub">登录后可体验更多功能</view>
      </view>

      <view class="auth__illus">
        <view class="auth__shield">
          <tl-icon name="shield-check" :size="120" color="#2B4ACB" />
        </view>
      </view>

      <view class="auth__points">
        <view class="auth__point">
          <tl-icon name="user" :size="28" color="#2B4ACB" />
          <text class="auth__point-text">获取你的昵称、头像</text>
        </view>
        <view class="auth__point">
          <tl-icon name="lock" :size="28" color="#2B4ACB" />
          <text class="auth__point-text">保障你的账号安全</text>
        </view>
      </view>
    </view>

    <view class="auth__foot">
      <view class="auth__wx-btn" @click="go('/pages/login/identity/index')">
        <tl-icon name="wechat" :size="34" color="#ffffff" />
        <text class="auth__wx-text">微信授权登录</text>
      </view>
      <view class="auth__skip" @click="skip">暂不登录</view>
    </view>
  </view>
</template>

<script>
export default {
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
  background: #ffffff;
  display: flex;
  flex-direction: column;
}
.auth__body {
  flex: 1;
  padding: 40rpx 56rpx 0;
}
.auth__head {
  text-align: center;
  margin-top: 40rpx;
}
.auth__title {
  font-size: 40rpx;
  font-weight: 700;
  color: #1F2A44;
}
.auth__sub {
  font-size: 26rpx;
  color: #8A94A6;
  margin-top: 16rpx;
}
.auth__illus {
  display: flex;
  justify-content: center;
  margin-top: 90rpx;
}
.auth__shield {
  width: 260rpx;
  height: 260rpx;
  background: #EAF0FF;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 20rpx 60rpx rgba(43, 74, 203, 0.15);
}
.auth__points {
  margin-top: 90rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
}
.auth__point {
  display: flex;
  align-items: center;
  margin-bottom: 24rpx;
}
.auth__point-text {
  font-size: 26rpx;
  color: #4A5568;
  margin-left: 14rpx;
}
.auth__foot {
  padding: 0 56rpx 80rpx;
}
.auth__wx-btn {
  height: 92rpx;
  background: #122A54;
  border-radius: 46rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}
.auth__wx-text {
  color: #ffffff;
  font-size: 32rpx;
  font-weight: 600;
  margin-left: 14rpx;
}
.auth__skip {
  text-align: center;
  font-size: 26rpx;
  color: #8A94A6;
  margin-top: 28rpx;
}
</style>
