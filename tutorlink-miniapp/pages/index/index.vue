<template>
  <view class="entry">
    <view class="entry__logo">
      <view class="entry__logo-box">
        <tl-icon name="book" :size="72" color="#ffffff" />
      </view>
      <view class="entry__brand">TutorLink</view>
      <view class="entry__slogan">家教平台 · 为孩子找好老师，安心更放心</view>
    </view>

    <view class="entry__title">选择身份进入</view>

    <view class="entry__roles">
      <view class="entry__role" @click="go('/pages/parent/home/index')">
        <view class="entry__role-icon" style="background:#122A54;">
          <tl-icon name="users" :size="52" color="#ffffff" />
        </view>
        <view class="flex-1">
          <view class="entry__role-name">家长端</view>
          <view class="entry__role-desc">为孩子找好老师 · 安心更放心</view>
        </view>
        <text class="entry__arrow">›</text>
      </view>
      <view class="entry__role" @click="go('/pages/teacher/home/index')">
        <view class="entry__role-icon" style="background:#2B4ACB;">
          <tl-icon name="blackboard" :size="52" color="#ffffff" />
        </view>
        <view class="flex-1">
          <view class="entry__role-name">教师端</view>
          <view class="entry__role-desc">自由授课 · 灵活接单 · 收入提升</view>
        </view>
        <text class="entry__arrow">›</text>
      </view>
      <view class="entry__role" @click="go('/pages/student/home/index')">
        <view class="entry__role-icon" style="background:#3E6AE1;">
          <tl-icon name="cap" :size="52" color="#ffffff" />
        </view>
        <view class="flex-1">
          <view class="entry__role-name">学生端</view>
          <view class="entry__role-desc">学习提升 · 找好老师 · 快速提分</view>
        </view>
        <text class="entry__arrow">›</text>
      </view>
    </view>

    <view class="entry__footer">专为中小学生量身打造的在线家教平台</view>
  </view>
</template>

<script>
export default {
  methods: {
    go(url) {
      uni.redirectTo({ url })
    }
  }
}
</script>

<style scoped>
.entry {
  min-height: 100vh;
  background: linear-gradient(180deg, #0E1E3E 0%, #122A54 45%, #F5F7FB 45.1%);
  padding: 0 40rpx;
}
.entry__logo {
  padding-top: 160rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
}
.entry__logo-box {
  width: 140rpx;
  height: 140rpx;
  background: rgba(255, 255, 255, 0.12);
  border: 2rpx solid rgba(255, 255, 255, 0.3);
  border-radius: 36rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 72rpx;
}
.entry__brand {
  color: #ffffff;
  font-size: 52rpx;
  font-weight: 700;
  margin-top: 28rpx;
  letter-spacing: 2rpx;
}
.entry__slogan {
  color: rgba(255, 255, 255, 0.7);
  font-size: 26rpx;
  margin-top: 12rpx;
}
.entry__title {
  margin: 90rpx 0 28rpx;
  font-size: 32rpx;
  font-weight: 600;
  color: #1F2A44;
}
.entry__role {
  background: #ffffff;
  border-radius: 28rpx;
  padding: 36rpx 32rpx;
  display: flex;
  align-items: center;
  margin-bottom: 28rpx;
  box-shadow: 0 8rpx 24rpx rgba(18, 42, 84, 0.08);
}
.entry__role-icon {
  width: 96rpx;
  height: 96rpx;
  border-radius: 24rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 48rpx;
  margin-right: 28rpx;
}
.entry__role-name {
  font-size: 34rpx;
  font-weight: 600;
  color: #1F2A44;
}
.entry__role-desc {
  font-size: 24rpx;
  color: #8A94A6;
  margin-top: 8rpx;
}
.entry__arrow {
  font-size: 44rpx;
  color: #C9D3E6;
}
.entry__footer {
  text-align: center;
  color: #A8B2C4;
  font-size: 24rpx;
  margin-top: 80rpx;
}
</style>
