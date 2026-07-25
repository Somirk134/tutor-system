<template>
  <view class="result">
    <tl-navbar title="申请结果" :showBack="false" />

    <view class="result__body">
      <view class="result__icon">
        <tl-icon name="check" :size="80" color="#ffffff" />
      </view>
      <view class="result__title">申请已提交</view>
      <view class="result__sub">我们将于 1-3 个工作日内审核您的资料</view>
      <view class="result__sub">审核结果将通过消息通知您，请留意查收</view>
    </view>

    <view class="result__foot">
      <view class="btn-primary" @click="done">我知道了</view>
    </view>
  </view>
</template>

<script>
export default {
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
  background: #ffffff;
  display: flex;
  flex-direction: column;
}
.result__body {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding-top: 160rpx;
}
.result__icon {
  width: 180rpx;
  height: 180rpx;
  border-radius: 50%;
  background: #122A54;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 16rpx 40rpx rgba(18, 42, 84, 0.25);
}
.result__title {
  font-size: 42rpx;
  font-weight: 700;
  color: #1F2A44;
  margin-top: 48rpx;
}
.result__sub {
  font-size: 26rpx;
  color: #8A94A6;
  margin-top: 16rpx;
}
.result__foot {
  padding: 0 48rpx 100rpx;
}
</style>
