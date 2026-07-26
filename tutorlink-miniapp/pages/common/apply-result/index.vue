<template>
  <view class="result">
    <view :style="{ height: statusBarHeight + 'px' }"></view>
    <view class="result__nav">
      <text class="result__nav-title">申请结果</text>
    </view>

    <view class="result__body">
      <view class="result__icon">
        <tl-icon name="check" :size="90" color="#ffffff" />
      </view>
      <view class="result__title">申请已提交</view>
      <view class="result__sub">我们将于 1-3 个工作日内审核您的资料</view>
      <view class="result__sub">审核结果将通过消息通知您，请留意查收</view>
    </view>

    <view class="result__foot">
      <view class="result__btn" @click="done">我知道了</view>
    </view>
  </view>
</template>

<script>
import { getStatusBarHeight } from '@/utils/system.js'

export default {
  data() {
    return {
      statusBarHeight: 20
    }
  },
  created() {
    this.statusBarHeight = getStatusBarHeight()
  },
  methods: {
    done() {
      uni.reLaunch({ url: '/pages/parent/profile/index' })
    }
  }
}
</script>

<style scoped>
.result {
  min-height: 100vh;
  background: linear-gradient(180deg, #0E1E3E 0%, #122A54 55%, #1B3868 100%);
  display: flex;
  flex-direction: column;
}
.result__nav {
  height: 88rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}
.result__nav-title {
  font-size: 34rpx;
  font-weight: 600;
  color: #ffffff;
}
.result__body {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 0 56rpx;
}
.result__icon {
  width: 200rpx;
  height: 200rpx;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.12);
  border: 2rpx solid rgba(255, 255, 255, 0.18);
  display: flex;
  align-items: center;
  justify-content: center;
}
.result__title {
  font-size: 44rpx;
  font-weight: 700;
  color: #ffffff;
  margin-top: 56rpx;
}
.result__sub {
  font-size: 26rpx;
  color: rgba(255, 255, 255, 0.6);
  margin-top: 16rpx;
}
.result__foot {
  padding: 0 56rpx 100rpx;
}
.result__btn {
  height: 96rpx;
  background: #ffffff;
  border-radius: 48rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 32rpx;
  font-weight: 600;
  color: #122A54;
  box-shadow: 0 12rpx 32rpx rgba(0, 0, 0, 0.2);
}
</style>
