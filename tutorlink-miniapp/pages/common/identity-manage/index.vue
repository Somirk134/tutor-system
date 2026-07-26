<template>
  <view class="idm">
    <view class="idm__hero">
      <view :style="{ height: statusBarHeight + 'px' }"></view>
      <view class="idm__nav">
        <text class="idm__back" @click="back">‹</text>
        <text class="idm__nav-title">身份管理</text>
      </view>
      <view class="idm__head">
        <view class="idm__title">我的身份</view>
        <view class="idm__sub">可开通多个身份，自由切换使用</view>
      </view>
    </view>

    <view class="idm__sheet">
      <view class="idm__item" v-for="(r, i) in roles" :key="i" :class="{ active: r.opened }">
        <view class="idm__icon" :class="{ active: r.opened }">
          <tl-icon :name="r.icon" :size="44" :color="r.opened ? '#ffffff' : '#2B4ACB'" />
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

      <view class="idm__tip">
        <tl-icon name="info" :size="26" color="#8A94A6" />
        <text class="idm__tip-text">开通多个身份后，可在「切换身份」中自由切换，各身份数据独立展示</text>
      </view>

      <view class="idm__foot">
        <view class="btn-primary" @click="back">我知道了</view>
      </view>
    </view>
  </view>
</template>

<script>
import { getStatusBarHeight } from '@/utils/system.js'
import { fetchIdentities, chooseIdentity } from '@/api/auth.js'
import { getUser, setUser, setIdentities } from '@/utils/request.js'

export default {
  data() {
    return {
      statusBarHeight: 20,
      roles: [
        { icon: 'users', role: 'parent', name: '家长身份', desc: '为孩子寻找合适的老师', opened: false },
        { icon: 'cap', role: 'student', name: '学生身份', desc: '提升学习成绩，规划未来', opened: false },
        { icon: 'blackboard', role: 'teacher', name: '教师身份', desc: '自由授课，成就更多学生', opened: false }
      ]
    }
  },
  created() {
    this.statusBarHeight = getStatusBarHeight()
  },
  onShow() {
    this.loadIdentities()
  },
  methods: {
    loadIdentities() {
      fetchIdentities().then((list) => {
        const opened = (list || []).map((item) => item.role)
        setIdentities(opened)
        this.roles.forEach((r) => {
          r.opened = opened.includes(r.role)
        })
      })
    },
    apply(r) {
      if (r.role === 'teacher') {
        uni.navigateTo({ url: '/pages/common/become-teacher/index' })
        return
      }
      const user = getUser() || {}
      uni.showLoading({ title: '开通中', mask: true })
      chooseIdentity([r.role], user.role || r.role)
        .then((data) => {
          uni.hideLoading()
          setUser(data.user)
          setIdentities(data.identities)
          r.opened = true
          uni.showToast({ title: '开通成功', icon: 'none' })
        })
        .catch(() => uni.hideLoading())
    },
    back() {
      uni.navigateBack()
    }
  }
}
</script>

<style scoped>
.idm {
  min-height: 100vh;
  background: linear-gradient(180deg, #0E1E3E 0%, #122A54 60%, #1B3868 100%);
  display: flex;
  flex-direction: column;
}
.idm__hero {
  padding-bottom: 56rpx;
}
.idm__nav {
  height: 88rpx;
  display: flex;
  align-items: center;
  padding: 0 32rpx;
  position: relative;
}
.idm__back {
  color: #ffffff;
  font-size: 56rpx;
  line-height: 1;
  padding: 0 20rpx 6rpx 0;
}
.idm__nav-title {
  position: absolute;
  left: 50%;
  transform: translateX(-50%);
  color: #ffffff;
  font-size: 34rpx;
  font-weight: 600;
}
.idm__head {
  padding: 24rpx 48rpx 0;
}
.idm__title {
  font-size: 46rpx;
  font-weight: 700;
  color: #ffffff;
}
.idm__sub {
  font-size: 26rpx;
  color: rgba(255, 255, 255, 0.6);
  margin-top: 16rpx;
}
.idm__sheet {
  flex: 1;
  background: #ffffff;
  border-radius: 40rpx 40rpx 0 0;
  padding: 56rpx 48rpx 0;
  display: flex;
  flex-direction: column;
}
.idm__item {
  display: flex;
  align-items: center;
  background: #F5F7FB;
  border: 3rpx solid transparent;
  border-radius: 24rpx;
  padding: 32rpx 28rpx;
  margin-bottom: 28rpx;
}
.idm__item.active {
  background: #EAF0FF;
  border-color: #2B4ACB;
}
.idm__icon {
  width: 92rpx;
  height: 92rpx;
  background: #EAF0FF;
  border-radius: 24rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 24rpx;
}
.idm__icon.active {
  background: #2B4ACB;
}
.idm__name {
  font-size: 32rpx;
  font-weight: 600;
  color: #1F2A44;
}
.idm__desc {
  font-size: 24rpx;
  color: #8A94A6;
  margin-top: 8rpx;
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
.idm__tip {
  display: flex;
  align-items: flex-start;
  justify-content: center;
  margin-top: 8rpx;
}
.idm__tip-text {
  font-size: 22rpx;
  color: #8A94A6;
  margin-left: 12rpx;
  line-height: 1.6;
}
.idm__foot {
  margin-top: auto;
  padding: 40rpx 0 80rpx;
}
</style>
