<template>
  <view class="become">
    <view class="become__hero">
      <view :style="{ height: statusBarHeight + 'px' }"></view>
      <view class="become__nav">
        <text class="become__back" @click="back">‹</text>
        <text class="become__nav-title">成为教师</text>
      </view>
      <view class="become__hero-icon">
        <tl-icon name="blackboard" :size="100" color="#ffffff" />
      </view>
      <view class="become__hero-title">成为教师，收获更多</view>
      <view class="become__hero-sub">加入 TutorLink 教师团队，开启自由授课之旅</view>
    </view>

    <view class="become__body">
      <view class="card benefit" v-for="(b, i) in benefits" :key="i">
        <view class="benefit__icon">
          <tl-icon :name="b.icon" :size="40" color="#2B4ACB" />
        </view>
        <view class="flex-1">
          <view class="benefit__name">{{ b.name }}</view>
          <view class="benefit__desc">{{ b.desc }}</view>
        </view>
      </view>

      <view class="become__foot">
        <view class="btn-primary" @click="apply">立即申请</view>
        <view class="become__tip">提交申请后，平台将在 1-3 个工作日内完成审核</view>
      </view>
    </view>
  </view>
</template>

<script>
import { getStatusBarHeight } from '@/utils/system.js'
import { fetchTeacherApplyProgress } from '@/api/common.js'

export default {
  data() {
    return {
      statusBarHeight: 20,
      benefits: [
        { icon: 'calendar-check', name: '自由安排教学时间', desc: '自主排课，时间灵活可控' },
        { icon: 'users', name: '拓展学生资源', desc: '平台海量学员，精准匹配生源' },
        { icon: 'trend', name: '提升个人影响力', desc: '打造个人品牌，收获更多认可' }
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
    apply() {
      fetchTeacherApplyProgress()
        .then((data) => {
          if (data.status === '待审核') {
            uni.showToast({ title: '申请审核中，请耐心等待', icon: 'none' })
          } else if (data.status === '已通过') {
            uni.showToast({ title: '您已通过教师认证', icon: 'none' })
          } else {
            uni.navigateTo({ url: '/pages/common/teacher-apply/index' })
          }
        })
        .catch(() => {
          uni.navigateTo({ url: '/pages/common/teacher-apply/index' })
        })
    }
  }
}
</script>

<style scoped>
.become {
  min-height: 100vh;
  background: #F5F7FB;
}
.become__hero {
  background: linear-gradient(160deg, #0E1E3E, #122A54 55%, #2B4ACB);
  padding: 0 48rpx 120rpx;
  text-align: center;
}
.become__nav {
  height: 88rpx;
  display: flex;
  align-items: center;
  position: relative;
  margin: 0 -16rpx;
}
.become__back {
  color: #ffffff;
  font-size: 56rpx;
  line-height: 1;
  padding: 0 20rpx 6rpx 0;
}
.become__nav-title {
  position: absolute;
  left: 50%;
  transform: translateX(-50%);
  color: #ffffff;
  font-size: 34rpx;
  font-weight: 600;
}
.become__hero-icon {
  width: 180rpx;
  height: 180rpx;
  margin: 40rpx auto 0;
  background: rgba(255, 255, 255, 0.12);
  border-radius: 48rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}
.become__hero-title {
  font-size: 42rpx;
  font-weight: 700;
  color: #ffffff;
  margin-top: 40rpx;
}
.become__hero-sub {
  font-size: 26rpx;
  color: rgba(255, 255, 255, 0.7);
  margin-top: 16rpx;
}
.become__body {
  margin-top: -60rpx;
  padding: 0 0 60rpx;
}
.benefit {
  display: flex;
  align-items: center;
}
.benefit__icon {
  width: 84rpx;
  height: 84rpx;
  background: #EAF0FF;
  border-radius: 22rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 22rpx;
}
.benefit__name {
  font-size: 30rpx;
  font-weight: 600;
  color: #1F2A44;
}
.benefit__desc {
  font-size: 24rpx;
  color: #8A94A6;
  margin-top: 6rpx;
}
.become__foot {
  padding: 24rpx 32rpx 0;
}
.become__tip {
  text-align: center;
  font-size: 24rpx;
  color: #A8B2C4;
  margin-top: 24rpx;
}
</style>
