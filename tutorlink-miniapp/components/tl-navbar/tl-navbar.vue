<template>
  <view class="tl-navbar" :style="{ background: bg }">
    <view :style="{ height: statusBarHeight + 'px' }"></view>
    <view class="tl-navbar__bar">
      <view class="tl-navbar__left" @click="onBack">
        <text v-if="showBack" class="tl-navbar__back">‹</text>
      </view>
      <view class="tl-navbar__title">{{ title }}</view>
      <view class="tl-navbar__right">
        <tl-icon v-if="iconName" :name="iconName" :size="36" color="#ffffff" />
      </view>
    </view>
  </view>
</template>

<script>
import { getStatusBarHeight } from '@/utils/system.js'

export default {
  name: 'tl-navbar',
  props: {
    title: { type: String, default: '' },
    showBack: { type: Boolean, default: true },
    rightIcon: { type: String, default: '' },
    bg: { type: String, default: '#122A54' }
  },
  data() {
    return {
      statusBarHeight: 20
    }
  },
  computed: {
    // 兼容旧的字符取值，统一映射为图标名
    iconName() {
      const map = { '⊕': 'plus', '+': 'plus', '⇪': 'share', '⋯': 'dots' }
      return map[this.rightIcon] || this.rightIcon
    }
  },
  created() {
    this.statusBarHeight = getStatusBarHeight()
  },
  methods: {
    onBack() {
      if (!this.showBack) return
      const pages = getCurrentPages()
      if (pages.length > 1) {
        uni.navigateBack()
      } else {
        uni.reLaunch({ url: '/pages/index/index' })
      }
    }
  }
}
</script>

<style scoped>
.tl-navbar {
  position: sticky;
  top: 0;
  z-index: 100;
}
.tl-navbar__bar {
  height: 88rpx;
  display: flex;
  align-items: center;
  padding: 0 24rpx;
  position: relative;
}
.tl-navbar__left {
  width: 120rpx;
  display: flex;
  align-items: center;
}
.tl-navbar__back {
  color: #ffffff;
  font-size: 56rpx;
  line-height: 1;
  padding: 0 16rpx 6rpx 0;
}
.tl-navbar__title {
  position: absolute;
  left: 50%;
  transform: translateX(-50%);
  color: #ffffff;
  font-size: 34rpx;
  font-weight: 600;
  max-width: 400rpx;
  white-space: nowrap;
  overflow: hidden;
}
.tl-navbar__right {
  margin-left: auto;
  width: 120rpx;
  display: flex;
  justify-content: flex-end;
}
</style>
