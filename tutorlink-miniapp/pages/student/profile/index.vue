<template>
  <view class="page">
    <tl-navbar title="我的" :show-back="false" />

    <!-- 用户信息头部 -->
    <view class="prof-head">
      <view class="flex">
        <tl-avatar :name="user.name || '同学'" :size="120" />
        <view style="margin-left:24rpx;">
          <view class="flex">
            <text class="prof-head__name">{{ user.name }}</text>
            <text class="prof-head__verify">已认证</text>
          </view>
          <view class="prof-head__sub">{{ user.desc }}</view>
        </view>
      </view>
    </view>

    <!-- VIP 会员横幅 -->
    <view class="vip" style="margin-top:-60rpx;">
      <view>
        <view class="vip__title flex">
          <tl-icon name="crown" :size="30" color="#FFD782" style="margin-right:10rpx;" />
          <text>开通VIP会员</text>
        </view>
        <view class="vip__desc">享专属折扣、免费资料等特权</view>
      </view>
      <view class="vip__btn">立即开通</view>
    </view>

    <!-- 功能菜单 -->
    <view class="card menu">
      <view class="menu__row" v-for="(m, i) in menus" :key="i" @click="onMenu(m)">
        <view class="flex">
          <view class="menu__icon"><tl-icon :name="m.icon" :size="32" color="#2B4ACB" /></view>
          <text class="menu__label">{{ m.label }}</text>
        </view>
        <text class="menu__arrow">›</text>
      </view>
    </view>

    <!-- 其他入口 -->
    <view class="card others">
      <view class="others__item" v-for="(o, i) in others" :key="i" @click="onMenu(o)">
        <view class="others__icon"><tl-icon :name="o.icon" :size="38" color="#2B4ACB" /></view>
        <text class="others__label">{{ o.label }}</text>
      </view>
    </view>

    <tl-tabbar role="student" :current="4" />
  </view>
</template>

<script>
import { fetchStudentProfile } from '@/api/student.js'

export default {
  data() {
    return {
      user: {},
      menus: [
        { icon: 'list', label: '我的订单', url: '' },
        { icon: 'star', label: '我的收藏', url: '' },
        { icon: 'ticket', label: '我的优惠券', url: '' },
        { icon: 'file-text', label: '我的资料', url: '' },
        { icon: 'swap', label: '切换身份', url: '/pages/common/role-switch/index' }
      ],
      others: [
        { icon: 'gear', label: '设置', url: '/pages/common/settings/index' },
        { icon: 'headset', label: '帮助与反馈', url: '' },
        { icon: 'info', label: '关于我们', url: '' }
      ]
    }
  },
  onShow() {
    this.loadData()
  },
  methods: {
    async loadData() {
      try {
        this.user = await fetchStudentProfile()
      } catch (e) {
        // 未登录等异常由请求层统一处理
      }
    },
    go(url) {
      uni.navigateTo({ url })
    },
    onMenu(m) {
      if (m.url) {
        uni.navigateTo({ url: m.url })
      } else {
        uni.showToast({ title: '功能演示', icon: 'none' })
      }
    }
  }
}
</script>

<style scoped>
.prof-head {
  background: #122A54;
  padding: 30rpx 32rpx 110rpx;
}
.prof-head__name {
  color: #ffffff;
  font-size: 36rpx;
  font-weight: 700;
}
.prof-head__verify {
  margin-left: 16rpx;
  font-size: 20rpx;
  color: #FFD782;
  border: 2rpx solid rgba(255, 215, 130, 0.6);
  border-radius: 20rpx;
  padding: 4rpx 14rpx;
}
.prof-head__sub {
  color: rgba(255, 255, 255, 0.65);
  font-size: 26rpx;
  margin-top: 10rpx;
}

.vip {
  margin: 0 24rpx;
  background: linear-gradient(135deg, #2E3A55, #4A3B22);
  border-radius: 20rpx;
  padding: 26rpx 28rpx;
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.vip__title {
  color: #FFD782;
  font-size: 30rpx;
  font-weight: 700;
}
.vip__desc {
  color: rgba(255, 215, 130, 0.7);
  font-size: 22rpx;
  margin-top: 8rpx;
}
.vip__btn {
  background: linear-gradient(90deg, #F5C36B, #E8A93E);
  color: #4A3417;
  font-size: 24rpx;
  font-weight: 600;
  border-radius: 30rpx;
  padding: 12rpx 30rpx;
}

.menu {
  padding: 8rpx 28rpx;
}
.menu__row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 28rpx 0;
  border-bottom: 2rpx solid #F5F7FB;
}
.menu__row:last-child {
  border-bottom: none;
}
.menu__icon {
  width: 64rpx;
  height: 64rpx;
  background: #EAF0FF;
  border-radius: 16rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 20rpx;
}
.menu__label {
  font-size: 28rpx;
  color: #1F2A44;
}
.menu__arrow {
  font-size: 36rpx;
  color: #C9D3E6;
}

.others {
  display: flex;
  justify-content: space-around;
}
.others__item {
  display: flex;
  flex-direction: column;
  align-items: center;
}
.others__icon {
  width: 84rpx;
  height: 84rpx;
  background: #EAF0FF;
  border-radius: 22rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}
.others__label {
  font-size: 24rpx;
  color: #4A5568;
  margin-top: 12rpx;
}
</style>
