<template>
  <view class="page-no-tab">
    <tl-navbar title="身份管理" />

    <view class="sec-title">我的身份（可多选开通）</view>
    <view class="card idm" v-for="(r, i) in roles" :key="i" :class="{ active: r.opened }">
      <view class="idm__icon" :class="{ active: r.opened }">
        <tl-icon :name="r.icon" :size="40" :color="r.opened ? '#ffffff' : '#2B4ACB'" />
      </view>
      <view class="flex-1">
        <view class="idm__name">{{ r.name }}</view>
        <view class="idm__desc">{{ r.desc }}</view>
      </view>
      <view v-if="r.opened" class="idm__state">
        <tl-icon name="check-circle" :size="26" color="#2B4ACB" />
        <text class="idm__state-text">已开通</text>
      </view>
      <view v-else class="idm__apply" @click="apply(r)">去开通</view>
    </view>

    <view class="tip">
      <tl-icon name="info" :size="26" color="#8A94A6" />
      <text class="tip__text">开通多个身份后，可在「切换身份」中自由切换，各身份数据独立展示</text>
    </view>

    <view class="idm__foot">
      <view class="btn-primary" @click="back">我知道了</view>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      roles: [
        { icon: 'users', name: '家长身份', desc: '为孩子寻找合适的老师', opened: true },
        { icon: 'cap', name: '学生身份', desc: '提升学习成绩，规划未来', opened: true },
        { icon: 'blackboard', name: '教师身份', desc: '自由授课，成就更多学生', opened: false }
      ]
    }
  },
  methods: {
    apply(r) {
      if (r.icon === 'blackboard') {
        uni.navigateTo({ url: '/pages/common/become-teacher/index' })
      }
    },
    back() {
      uni.navigateBack()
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
.idm {
  display: flex;
  align-items: center;
  border: 3rpx solid transparent;
}
.idm.active {
  background: #EAF0FF;
  border-color: #2B4ACB;
}
.idm__icon {
  width: 84rpx;
  height: 84rpx;
  background: #EAF0FF;
  border-radius: 22rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 22rpx;
}
.idm__icon.active {
  background: #2B4ACB;
}
.idm__name {
  font-size: 30rpx;
  font-weight: 600;
  color: #1F2A44;
}
.idm__desc {
  font-size: 24rpx;
  color: #8A94A6;
  margin-top: 6rpx;
}
.idm__state {
  display: flex;
  align-items: center;
}
.idm__state-text {
  font-size: 24rpx;
  color: #2B4ACB;
  margin-left: 8rpx;
}
.idm__apply {
  font-size: 24rpx;
  color: #ffffff;
  background: #2B4ACB;
  border-radius: 999rpx;
  padding: 12rpx 32rpx;
}
.tip {
  display: flex;
  align-items: flex-start;
  padding: 24rpx 40rpx;
}
.tip__text {
  font-size: 22rpx;
  color: #8A94A6;
  margin-left: 12rpx;
  line-height: 1.6;
}
.idm__foot {
  padding: 24rpx 32rpx 60rpx;
}
</style>
