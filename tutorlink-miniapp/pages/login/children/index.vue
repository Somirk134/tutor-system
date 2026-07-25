<template>
  <view class="children">
    <tl-navbar title="选择/新增孩子" />

    <view class="children__head">
      <view class="children__title">选择/新增孩子</view>
      <view class="children__sub">请完善孩子信息，方便为TA推荐合适老师</view>
    </view>

    <view class="children__list">
      <view
        class="children__item"
        v-for="(c, i) in kids"
        :key="i"
        :class="{ active: current === i }"
        @click="current = i"
      >
        <view class="children__avatar">
          <tl-icon name="child" :size="40" color="#2B4ACB" />
        </view>
        <view class="flex-1">
          <view class="children__name">{{ c.name }}</view>
          <view class="children__grade">{{ c.grade }}</view>
        </view>
        <text class="children__arrow">›</text>
      </view>

      <view class="children__add" @click="addKid">
        <view class="children__add-icon">
          <tl-icon name="plus" :size="32" color="#2B4ACB" />
        </view>
        <text class="children__add-text">新增孩子</text>
      </view>
    </view>

    <view class="children__foot">
      <view class="btn-primary" @click="done">完成</view>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      current: 0,
      kids: [
        { name: '张小明', grade: '初中二年级' },
        { name: '李小美', grade: '小学五年级' }
      ]
    }
  },
  methods: {
    addKid() {
      uni.showToast({ title: '新增孩子（演示）', icon: 'none' })
    },
    done() {
      uni.reLaunch({ url: '/pages/parent/home/index' })
    }
  }
}
</script>

<style scoped>
.children {
  min-height: 100vh;
  background: #ffffff;
  display: flex;
  flex-direction: column;
}
.children__head {
  padding: 60rpx 48rpx 0;
}
.children__title {
  font-size: 42rpx;
  font-weight: 700;
  color: #1F2A44;
}
.children__sub {
  font-size: 26rpx;
  color: #8A94A6;
  margin-top: 16rpx;
}
.children__list {
  flex: 1;
  padding: 48rpx 48rpx 0;
}
.children__item {
  display: flex;
  align-items: center;
  background: #F5F7FB;
  border: 3rpx solid transparent;
  border-radius: 24rpx;
  padding: 28rpx;
  margin-bottom: 28rpx;
}
.children__item.active {
  background: #EAF0FF;
  border-color: #2B4ACB;
}
.children__avatar {
  width: 84rpx;
  height: 84rpx;
  background: #ffffff;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 24rpx;
}
.children__name {
  font-size: 30rpx;
  font-weight: 600;
  color: #1F2A44;
}
.children__grade {
  font-size: 24rpx;
  color: #8A94A6;
  margin-top: 6rpx;
}
.children__arrow {
  font-size: 40rpx;
  color: #C9D3E6;
}
.children__add {
  display: flex;
  align-items: center;
  justify-content: center;
  border: 3rpx dashed #C9D3E6;
  border-radius: 24rpx;
  padding: 30rpx;
}
.children__add-icon {
  width: 56rpx;
  height: 56rpx;
  background: #EAF0FF;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}
.children__add-text {
  font-size: 28rpx;
  color: #2B4ACB;
  margin-left: 16rpx;
}
.children__foot {
  padding: 0 48rpx 80rpx;
}
</style>
