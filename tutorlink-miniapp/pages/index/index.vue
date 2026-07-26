<template>
  <view class="launch">
    <view class="launch__body">
      <view class="launch__logo">
        <tl-icon name="book" :size="76" color="#ffffff" />
      </view>
      <view class="launch__brand">TutorLink</view>
      <view class="launch__slogan">让每一次学习</view>
      <view class="launch__slogan">都找到合适的老师</view>
    </view>

    <view class="launch__foot">
      <view class="launch__wx-btn" @click="onWxLogin">
        <tl-icon name="wechat" :size="36" color="#122A54" />
        <text class="launch__wx-text">微信一键登录</text>
      </view>
      <view class="launch__agree">
        <text>登录即代表已阅读并同意《用户协议》和《隐私政策》</text>
      </view>
      <view class="launch__indicator"></view>
    </view>
  </view>
</template>

<script>
import { wxLogin } from '@/api/auth.js'
import { setToken, setUser, setIdentities, HOME_PAGES } from '@/utils/request.js'

export default {
  methods: {
    onWxLogin() {
      uni.showLoading({ title: '授权登录中', mask: true })
      uni.login({
        provider: 'weixin',
        success: (res) => {
          wxLogin(res.code)
            .then((data) => {
              uni.hideLoading()
              setToken(data.token)
              setUser(data.user)
              setIdentities(data.identities)
              const role = data.user && data.user.role
              if (role && HOME_PAGES[role]) {
                uni.reLaunch({ url: HOME_PAGES[role] })
              } else {
                uni.navigateTo({ url: '/pages/login/identity/index' })
              }
            })
            .catch(() => uni.hideLoading())
        },
        fail: () => {
          uni.hideLoading()
          uni.showToast({ title: '微信授权失败', icon: 'none' })
        }
      })
    }
  }
}
</script>

<style scoped>
.launch {
  min-height: 100vh;
  background: linear-gradient(180deg, #0E1E3E 0%, #122A54 60%, #1B3868 100%);
  display: flex;
  flex-direction: column;
}
.launch__body {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding-bottom: 120rpx;
}
.launch__logo {
  width: 152rpx;
  height: 152rpx;
  background: rgba(255, 255, 255, 0.1);
  border: 2rpx solid rgba(255, 255, 255, 0.25);
  border-radius: 40rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 16rpx 48rpx rgba(0, 0, 0, 0.25);
}
.launch__brand {
  color: #ffffff;
  font-size: 56rpx;
  font-weight: 700;
  letter-spacing: 2rpx;
  margin: 36rpx 0 28rpx;
}
.launch__slogan {
  color: rgba(255, 255, 255, 0.85);
  font-size: 34rpx;
  line-height: 1.7;
}
.launch__foot {
  padding: 0 56rpx 60rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
}
.launch__wx-btn {
  width: 100%;
  height: 92rpx;
  background: #ffffff;
  border-radius: 46rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}
.launch__wx-text {
  color: #122A54;
  font-size: 32rpx;
  font-weight: 600;
  margin-left: 14rpx;
}
.launch__agree {
  margin-top: 28rpx;
  color: rgba(255, 255, 255, 0.5);
  font-size: 22rpx;
}
.launch__indicator {
  width: 120rpx;
  height: 8rpx;
  border-radius: 4rpx;
  background: rgba(255, 255, 255, 0.3);
  margin-top: 40rpx;
}
</style>
