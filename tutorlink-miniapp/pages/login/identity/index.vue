<template>
  <view class="identity">
    <view class="identity__hero">
      <view :style="{ height: statusBarHeight + 'px' }"></view>
      <view class="identity__nav">
        <text class="identity__back" @click="back">‹</text>
      </view>
      <view class="identity__head">
        <view class="identity__title">完善身份信息</view>
        <view class="identity__sub">请选择您的身份（可多选）</view>
      </view>
    </view>

    <view class="identity__sheet">
      <view
        class="identity__item"
        v-for="(r, i) in roles"
        :key="i"
        :class="{ active: r.checked }"
        @click="toggle(i)"
      >
        <view class="identity__icon" :class="{ active: r.checked }">
          <tl-icon :name="r.icon" :size="44" :color="r.checked ? '#ffffff' : '#2B4ACB'" />
        </view>
        <view class="flex-1">
          <view class="identity__name">{{ r.name }}</view>
          <view class="identity__desc">{{ r.desc }}</view>
        </view>
        <view class="identity__check" :class="{ active: r.checked }">
          <tl-icon v-if="r.checked" name="check" :size="24" color="#ffffff" />
        </view>
      </view>

      <view class="identity__foot">
        <view class="btn-primary" @click="confirm">完成</view>
        <view class="identity__tip">可在「我的-设置」中切换身份</view>
      </view>
    </view>
  </view>
</template>

<script>
import { getStatusBarHeight } from '@/utils/system.js'
import { chooseIdentity } from '@/api/auth.js'
import { setUser, setIdentities, HOME_PAGES } from '@/utils/request.js'

export default {
  data() {
    return {
      statusBarHeight: 20,
      roles: [
        { icon: 'users', name: '我是家长', desc: '为孩子寻找合适的老师', role: 'parent', checked: true },
        { icon: 'cap', name: '我是学生', desc: '提升学习成绩，规划未来', role: 'student', checked: false },
        { icon: 'blackboard', name: '我是教师', desc: '自由授课，成就更多学生', role: 'teacher', checked: false }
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
    toggle(i) {
      this.roles[i].checked = !this.roles[i].checked
    },
    confirm() {
      const selected = this.roles.filter((r) => r.checked).map((r) => r.role)
      if (!selected.length) {
        uni.showToast({ title: '请至少选择一个身份', icon: 'none' })
        return
      }
      const currentRole = selected[0]
      uni.showLoading({ title: '提交中', mask: true })
      chooseIdentity(selected, currentRole)
        .then((data) => {
          uni.hideLoading()
          setUser(data.user)
          setIdentities(data.identities)
          if (currentRole === 'parent') {
            uni.navigateTo({ url: '/pages/login/children/index' })
          } else {
            uni.reLaunch({ url: HOME_PAGES[currentRole] })
          }
        })
        .catch(() => uni.hideLoading())
    }
  }
}
</script>

<style scoped>
.identity {
  min-height: 100vh;
  background: linear-gradient(180deg, #0E1E3E 0%, #122A54 60%, #1B3868 100%);
  display: flex;
  flex-direction: column;
}
.identity__hero {
  padding-bottom: 56rpx;
}
.identity__nav {
  height: 88rpx;
  display: flex;
  align-items: center;
  padding: 0 32rpx;
}
.identity__back {
  color: #ffffff;
  font-size: 56rpx;
  line-height: 1;
  padding: 0 20rpx 6rpx 0;
}
.identity__head {
  padding: 24rpx 48rpx 0;
}
.identity__title {
  font-size: 46rpx;
  font-weight: 700;
  color: #ffffff;
}
.identity__sub {
  font-size: 26rpx;
  color: rgba(255, 255, 255, 0.6);
  margin-top: 16rpx;
}
.identity__sheet {
  flex: 1;
  background: #ffffff;
  border-radius: 40rpx 40rpx 0 0;
  padding: 56rpx 48rpx 0;
  display: flex;
  flex-direction: column;
}
.identity__item {
  display: flex;
  align-items: center;
  background: #F5F7FB;
  border: 3rpx solid transparent;
  border-radius: 24rpx;
  padding: 32rpx 28rpx;
  margin-bottom: 28rpx;
}
.identity__item.active {
  background: #EAF0FF;
  border-color: #2B4ACB;
}
.identity__icon {
  width: 92rpx;
  height: 92rpx;
  background: #EAF0FF;
  border-radius: 24rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 24rpx;
}
.identity__icon.active {
  background: #2B4ACB;
}
.identity__name {
  font-size: 32rpx;
  font-weight: 600;
  color: #1F2A44;
}
.identity__desc {
  font-size: 24rpx;
  color: #8A94A6;
  margin-top: 8rpx;
}
.identity__check {
  width: 44rpx;
  height: 44rpx;
  border-radius: 50%;
  border: 3rpx solid #C9D3E6;
  display: flex;
  align-items: center;
  justify-content: center;
}
.identity__check.active {
  background: #2B4ACB;
  border-color: #2B4ACB;
}
.identity__foot {
  margin-top: auto;
  padding: 40rpx 0 80rpx;
}
.identity__tip {
  text-align: center;
  font-size: 24rpx;
  color: #A8B2C4;
  margin-top: 24rpx;
}
</style>
