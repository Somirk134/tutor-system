<template>
  <view class="tl-stars">
    <tl-icon
      v-for="i in 5"
      :key="i"
      class="tl-stars__star"
      name="star-fill"
      :size="size"
      :color="i <= Math.round(value) ? '#F7A400' : '#D9DEE9'"
    />
    <text v-if="showValue" class="tl-stars__value" :style="{ fontSize: size + 'rpx' }">{{ value.toFixed(1) }}</text>
  </view>
</template>

<script>
export default {
  name: 'tl-stars',
  props: {
    value: { type: Number, default: 5 },
    size: { type: Number, default: 24 },
    showValue: { type: Boolean, default: false }
  }
}
</script>

<style scoped>
.tl-stars {
  display: inline-flex;
  align-items: center;
}
.tl-stars__star {
  margin-right: 2rpx;
}
.tl-stars__value {
  color: #F7A400;
  font-weight: 600;
  margin-left: 8rpx;
}
</style>
