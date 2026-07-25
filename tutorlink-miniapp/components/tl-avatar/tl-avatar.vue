<template>
  <view
    class="tl-avatar"
    :style="{
      width: size + 'rpx',
      height: size + 'rpx',
      borderRadius: round ? '50%' : '16rpx',
      background: bgColor,
      fontSize: size * 0.4 + 'rpx'
    }"
  >
    <text class="tl-avatar__text">{{ displayText }}</text>
  </view>
</template>

<script>
// 头像占位组件：以姓名首字生成藏蓝/蓝色系头像（mock 阶段无真实照片）
const COLORS = ['#122A54', '#2B4ACB', '#3E6AE1', '#5B7FE8', '#0E1E3E', '#4A5F8A']

export default {
  name: 'tl-avatar',
  props: {
    name: { type: String, default: '' },
    size: { type: Number, default: 96 },
    round: { type: Boolean, default: true }
  },
  computed: {
    displayText() {
      return this.name ? this.name.slice(0, 1) : '客'
    },
    bgColor() {
      let sum = 0
      for (let i = 0; i < this.name.length; i++) sum += this.name.charCodeAt(i)
      return COLORS[sum % COLORS.length]
    }
  }
}
</script>

<style scoped>
.tl-avatar {
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  overflow: hidden;
}
.tl-avatar__text {
  color: #ffffff;
  font-weight: 600;
}
</style>
