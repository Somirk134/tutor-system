<template>
  <view class="rs">
    <view class="rs__hero">
      <view :style="{ height: statusBarHeight + 'px' }"></view>
      <view class="rs__nav">
        <text class="rs__back" @click="back">‹</text>
        <text class="rs__nav-title">切换身份</text>
      </view>
      <view class="rs__head">
        <view class="rs__title">选择使用身份</view>
        <view class="rs__sub">不同身份数据独立展示，互不干扰</view>
      </view>
    </view>

    <view class="rs__sheet">
      <view class="rs__sec">当前身份</view>
      <view class="rs__item active">
        <view class="rs__icon active">
          <tl-icon :name="current.icon" :size="44" color="#ffffff" />
        </view>
        <view class="flex-1">
          <view class="rs__name">{{ current.name }}</view>
          <view class="rs__desc">默认使用 · {{ current.desc }}</view>
        </view>
        <view class="rs__check">
          <tl-icon name="check" :size="24" color="#ffffff" />
        </view>
      </view>

      <view class="rs__sec">可切换身份</view>
      <view class="rs__item" v-for="(r, i) in roles" :key="i" @click="switchTo(r)">
        <view class="rs__icon">
          <tl-icon :name="r.icon" :size="44" color="#2B4ACB" />
        </view>
        <view class="flex-1">
          <view class="rs__name">{{ r.name }}</view>
          <view class="rs__desc">{{ r.desc }}</view>
        </view>
        <view class="rs__go">切换</view>
      </view>

      <view class="rs__tip">
        <tl-icon name="info" :size="26" color="#8A94A6" />
        <text class="rs__tip-text">可在「设置 - 身份管理」中开通更多身份</text>
      </view>
    </view>
  </view>
</template>

<script>
import { getStatusBarHeight } from '@/utils/system.js'
import { chooseIdentity } from '@/api/auth.js'
import { getUser, getIdentities, setUser, HOME_PAGES } from '@/utils/request.js'

const ROLE_META = {
  parent: { icon: 'users', name: '家长身份', desc: '为孩子寻找合适的老师' },
  student: { icon: 'cap', name: '学生身份', desc: '提升学习成绩，高效学习' },
  teacher: { icon: 'blackboard', name: '教师身份', desc: '自由授课，成就学生' }
}

export default {
  data() {
    return {
      statusBarHeight: 20,
      current: { icon: 'users', name: '家长身份', desc: '为孩子寻找合适的老师' },
      roles: []
    }
  },
  created() {
    this.statusBarHeight = getStatusBarHeight()
    this.loadRoles()
  },
  methods: {
    loadRoles() {
      const user = getUser() || {}
      const currentRole = user.role || 'parent'
      if (ROLE_META[currentRole]) {
        this.current = ROLE_META[currentRole]
      }
      const opened = getIdentities() || []
      this.roles = opened
        .filter((role) => role !== currentRole && ROLE_META[role])
        .map((role) => ({ role, ...ROLE_META[role] }))
    },
    back() {
      uni.navigateBack()
    },
    switchTo(r) {
      uni.showLoading({ title: '切换中', mask: true })
      chooseIdentity([r.role], r.role)
        .then((data) => {
          uni.hideLoading()
          setUser(data.user)
          uni.reLaunch({ url: HOME_PAGES[r.role] })
        })
        .catch(() => uni.hideLoading())
    }
  }
}
</script>

<style scoped>
.rs {
  min-height: 100vh;
  background: linear-gradient(180deg, #0E1E3E 0%, #122A54 60%, #1B3868 100%);
  display: flex;
  flex-direction: column;
}
.rs__hero {
  padding-bottom: 56rpx;
}
.rs__nav {
  height: 88rpx;
  display: flex;
  align-items: center;
  padding: 0 32rpx;
  position: relative;
}
.rs__back {
  color: #ffffff;
  font-size: 56rpx;
  line-height: 1;
  padding: 0 20rpx 6rpx 0;
}
.rs__nav-title {
  position: absolute;
  left: 50%;
  transform: translateX(-50%);
  color: #ffffff;
  font-size: 34rpx;
  font-weight: 600;
}
.rs__head {
  padding: 24rpx 48rpx 0;
}
.rs__title {
  font-size: 46rpx;
  font-weight: 700;
  color: #ffffff;
}
.rs__sub {
  font-size: 26rpx;
  color: rgba(255, 255, 255, 0.6);
  margin-top: 16rpx;
}
.rs__sheet {
  flex: 1;
  background: #ffffff;
  border-radius: 40rpx 40rpx 0 0;
  padding: 48rpx 48rpx 80rpx;
}
.rs__sec {
  font-size: 26rpx;
  color: #8A94A6;
  margin: 8rpx 0 20rpx;
}
.rs__sec + .rs__sec,
.rs__item + .rs__sec {
  margin-top: 40rpx;
}
.rs__item {
  display: flex;
  align-items: center;
  background: #F5F7FB;
  border: 3rpx solid transparent;
  border-radius: 24rpx;
  padding: 32rpx 28rpx;
  margin-bottom: 28rpx;
}
.rs__item.active {
  background: #EAF0FF;
  border-color: #2B4ACB;
}
.rs__icon {
  width: 92rpx;
  height: 92rpx;
  background: #EAF0FF;
  border-radius: 24rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 24rpx;
}
.rs__icon.active {
  background: #2B4ACB;
}
.rs__name {
  font-size: 32rpx;
  font-weight: 600;
  color: #1F2A44;
}
.rs__desc {
  font-size: 24rpx;
  color: #8A94A6;
  margin-top: 8rpx;
}
.rs__check {
  width: 44rpx;
  height: 44rpx;
  border-radius: 50%;
  background: #2B4ACB;
  display: flex;
  align-items: center;
  justify-content: center;
}
.rs__go {
  font-size: 24rpx;
  color: #ffffff;
  background: #2B4ACB;
  border-radius: 999rpx;
  padding: 12rpx 32rpx;
}
.rs__tip {
  display: flex;
  align-items: flex-start;
  justify-content: center;
  margin-top: 24rpx;
}
.rs__tip-text {
  font-size: 22rpx;
  color: #8A94A6;
  margin-left: 12rpx;
  line-height: 1.6;
}
</style>
