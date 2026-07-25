<template>
  <view class="page-no-tab">
    <tl-navbar title="完善资料" />

    <view class="apply__head">
      <view class="apply__title">完善教师资料</view>
      <view class="apply__sub">请按步骤完成资料填写，以便平台审核</view>
    </view>

    <view class="card step" v-for="(s, i) in steps" :key="i" :class="{ done: s.done }">
      <view class="step__icon" :class="{ done: s.done }">
        <tl-icon :name="s.icon" :size="40" :color="s.done ? '#ffffff' : '#2B4ACB'" />
      </view>
      <view class="flex-1">
        <view class="step__name">{{ s.name }}</view>
        <view class="step__desc">{{ s.desc }}</view>
      </view>
      <view v-if="s.done" class="step__state">
        <tl-icon name="check-circle" :size="26" color="#2B4ACB" />
        <text class="step__state-text">已完成</text>
      </view>
      <text v-else class="step__arrow">›</text>
    </view>

    <view class="apply__foot">
      <view class="btn-primary" @click="next">提交审核</view>
      <view class="apply__tip">
        <tl-icon name="shield-check" :size="26" color="#8A94A6" />
        <text class="apply__tip-text">您的资料仅用于平台审核，将被严格保密</text>
      </view>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      steps: [
        { icon: 'user', name: '基本信息', desc: '姓名、性别、联系方式', done: true },
        { icon: 'certificate', name: '教学资质', desc: '教师资格证、学历证明', done: true },
        { icon: 'card', name: '银行卡信息', desc: '用于课酬结算的收款账户', done: true },
        { icon: 'file-text', name: '提交审核', desc: '确认资料无误后提交平台审核', done: false }
      ]
    }
  },
  methods: {
    next() {
      uni.navigateTo({ url: '/pages/common/apply-result/index' })
    }
  }
}
</script>

<style scoped>
.apply__head {
  padding: 40rpx 32rpx 8rpx;
}
.apply__title {
  font-size: 40rpx;
  font-weight: 700;
  color: #1F2A44;
}
.apply__sub {
  font-size: 26rpx;
  color: #8A94A6;
  margin-top: 12rpx;
}
.step {
  display: flex;
  align-items: center;
  border: 3rpx solid transparent;
}
.step.done {
  background: #EAF0FF;
}
.step__icon {
  width: 84rpx;
  height: 84rpx;
  background: #EAF0FF;
  border-radius: 22rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 22rpx;
}
.step__icon.done {
  background: #2B4ACB;
}
.step__name {
  font-size: 30rpx;
  font-weight: 600;
  color: #1F2A44;
}
.step__desc {
  font-size: 24rpx;
  color: #8A94A6;
  margin-top: 6rpx;
}
.step__state {
  display: flex;
  align-items: center;
}
.step__state-text {
  font-size: 24rpx;
  color: #2B4ACB;
  margin-left: 8rpx;
}
.step__arrow {
  font-size: 40rpx;
  color: #C9D3E6;
}
.apply__foot {
  padding: 40rpx 32rpx 60rpx;
}
.apply__tip {
  display: flex;
  align-items: center;
  justify-content: center;
  margin-top: 24rpx;
}
.apply__tip-text {
  font-size: 24rpx;
  color: #A8B2C4;
  margin-left: 10rpx;
}
</style>
