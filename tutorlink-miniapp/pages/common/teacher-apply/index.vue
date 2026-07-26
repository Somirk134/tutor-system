<template>
  <view class="ta">
    <view class="ta__hero">
      <view :style="{ height: statusBarHeight + 'px' }"></view>
      <view class="ta__nav">
        <text class="ta__back" @click="back">‹</text>
        <text class="ta__nav-title">完善资料</text>
      </view>
      <view class="ta__head">
        <view class="ta__title">完善教师资料</view>
        <view class="ta__sub">请按步骤完成资料填写，以便平台审核</view>
      </view>
    </view>

    <view class="ta__sheet">
      <view class="ta__step" v-for="(s, i) in steps" :key="i" :class="{ done: s.done }">
        <view class="ta__step-icon" :class="{ done: s.done }">
          <tl-icon :name="s.icon" :size="40" :color="s.done ? '#ffffff' : '#2B4ACB'" />
        </view>
        <view class="flex-1">
          <view class="ta__step-name">{{ s.name }}</view>
          <view class="ta__step-desc">{{ s.desc }}</view>
        </view>
        <view v-if="s.done" class="ta__step-state">
          <tl-icon name="check-circle" :size="26" color="#2B4ACB" />
          <text class="ta__step-state-text">已完成</text>
        </view>
        <text v-else class="ta__step-arrow">›</text>
      </view>

      <view class="ta__foot">
        <view class="btn-primary" @click="next">提交审核</view>
        <view class="ta__tip">
          <tl-icon name="shield-check" :size="26" color="#8A94A6" />
          <text class="ta__tip-text">您的资料仅用于平台审核，将被严格保密</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
import { getStatusBarHeight } from '@/utils/system.js'
import { submitTeacherApply } from '@/api/common.js'
import { getUser } from '@/utils/request.js'

export default {
  data() {
    return {
      statusBarHeight: 20,
      steps: [
        { icon: 'user', name: '基本信息', desc: '姓名、性别、联系方式', done: true },
        { icon: 'certificate', name: '教学资质', desc: '教师资格证、学历证明', done: true },
        { icon: 'card', name: '银行卡信息', desc: '用于课酬结算的收款账户', done: true },
        { icon: 'file-text', name: '提交审核', desc: '确认资料无误后提交平台审核', done: false }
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
    next() {
      const user = getUser() || {}
      uni.showLoading({ title: '提交中', mask: true })
      submitTeacherApply({
        name: user.nickname || '微信用户',
        phone: user.phone || '',
        school: '待完善',
        education: '待完善',
        major: '待完善',
        experience: '小程序提交的入驻申请，资料待平台审核补充'
      })
        .then(() => {
          uni.hideLoading()
          uni.navigateTo({ url: '/pages/common/apply-result/index' })
        })
        .catch(() => uni.hideLoading())
    }
  }
}
</script>

<style scoped>
.ta {
  min-height: 100vh;
  background: linear-gradient(180deg, #0E1E3E 0%, #122A54 60%, #1B3868 100%);
  display: flex;
  flex-direction: column;
}
.ta__hero {
  padding-bottom: 56rpx;
}
.ta__nav {
  height: 88rpx;
  display: flex;
  align-items: center;
  padding: 0 32rpx;
  position: relative;
}
.ta__back {
  color: #ffffff;
  font-size: 56rpx;
  line-height: 1;
  padding: 0 20rpx 6rpx 0;
}
.ta__nav-title {
  position: absolute;
  left: 0;
  right: 0;
  text-align: center;
  font-size: 34rpx;
  font-weight: 600;
  color: #ffffff;
  pointer-events: none;
}
.ta__head {
  padding: 32rpx 48rpx 0;
}
.ta__title {
  font-size: 46rpx;
  font-weight: 700;
  color: #ffffff;
}
.ta__sub {
  font-size: 26rpx;
  color: rgba(255, 255, 255, 0.6);
  margin-top: 16rpx;
}
.ta__sheet {
  flex: 1;
  background: #ffffff;
  border-radius: 40rpx 40rpx 0 0;
  padding: 56rpx 48rpx 0;
  display: flex;
  flex-direction: column;
}
.ta__step {
  display: flex;
  align-items: center;
  background: #F5F7FB;
  border: 3rpx solid transparent;
  border-radius: 24rpx;
  padding: 30rpx 28rpx;
}
.ta__step + .ta__step {
  margin-top: 24rpx;
}
.ta__step.done {
  background: #EAF0FF;
}
.ta__step-icon {
  width: 84rpx;
  height: 84rpx;
  background: #EAF0FF;
  border-radius: 22rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 22rpx;
}
.ta__step-icon.done {
  background: #2B4ACB;
}
.ta__step-name {
  font-size: 30rpx;
  font-weight: 600;
  color: #1F2A44;
}
.ta__step-desc {
  font-size: 24rpx;
  color: #8A94A6;
  margin-top: 6rpx;
}
.ta__step-state {
  display: flex;
  align-items: center;
}
.ta__step-state-text {
  font-size: 24rpx;
  color: #2B4ACB;
  margin-left: 8rpx;
}
.ta__step-arrow {
  font-size: 40rpx;
  color: #C9D3E6;
}
.ta__foot {
  margin-top: auto;
  padding: 40rpx 0 80rpx;
}
.ta__tip {
  display: flex;
  align-items: center;
  justify-content: center;
  margin-top: 24rpx;
}
.ta__tip-text {
  font-size: 24rpx;
  color: #A8B2C4;
  margin-left: 10rpx;
}
</style>
