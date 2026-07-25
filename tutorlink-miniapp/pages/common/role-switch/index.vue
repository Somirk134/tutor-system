<template>
  <view class="page-no-tab">
    <tl-navbar title="切换身份" />

    <view class="sec-title">当前身份</view>
    <view class="card role role--current">
      <view class="role__icon">
        <tl-icon name="users" :size="40" color="#2B4ACB" />
      </view>
      <view class="flex-1">
        <view class="role__name">家长身份</view>
        <view class="role__desc">默认使用</view>
      </view>
      <view class="role__check">
        <tl-icon name="check" :size="24" color="#ffffff" />
      </view>
    </view>

    <view class="sec-title">可切换身份</view>
    <view class="card role" v-for="(r, i) in roles" :key="i" @click="switchTo(r)">
      <view class="role__icon">
        <tl-icon :name="r.icon" :size="40" color="#2B4ACB" />
      </view>
      <view class="flex-1">
        <view class="role__name">{{ r.name }}</view>
        <view class="role__desc">{{ r.desc }}</view>
      </view>
      <text class="role__arrow">›</text>
    </view>

    <view class="tip">
      <tl-icon name="info" :size="26" color="#8A94A6" />
      <text class="tip__text">可在不同身份下体验对应功能，数据独立展示，互不干扰</text>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      roles: [
        { icon: 'cap', name: '学生身份', desc: '提升学习成绩，高效学习', url: '/pages/student/home/index' },
        { icon: 'blackboard', name: '教师身份', desc: '自由授课，成就学生', url: '/pages/teacher/home/index' }
      ]
    }
  },
  methods: {
    switchTo(r) {
      uni.reLaunch({ url: r.url })
    }
  }
}
</script>

<style scoped>
.sec-title {
  font-size: 26rpx;
  color: #8A94A6;
  padding: 32rpx 32rpx 16rpx;
}
.role {
  display: flex;
  align-items: center;
  margin-bottom: 0;
}
.role--current {
  border: 3rpx solid #2B4ACB;
  background: #EAF0FF;
}
.role__icon {
  width: 84rpx;
  height: 84rpx;
  background: #ffffff;
  border-radius: 22rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 22rpx;
  box-shadow: 0 4rpx 12rpx rgba(18, 42, 84, 0.06);
}
.role__name {
  font-size: 30rpx;
  font-weight: 600;
  color: #1F2A44;
}
.role__desc {
  font-size: 24rpx;
  color: #8A94A6;
  margin-top: 6rpx;
}
.role__check {
  width: 44rpx;
  height: 44rpx;
  border-radius: 50%;
  background: #2B4ACB;
  display: flex;
  align-items: center;
  justify-content: center;
}
.role__arrow {
  font-size: 40rpx;
  color: #C9D3E6;
}
.tip {
  display: flex;
  align-items: flex-start;
  padding: 32rpx 40rpx;
}
.tip__text {
  font-size: 22rpx;
  color: #8A94A6;
  margin-left: 12rpx;
  line-height: 1.6;
}
</style>
