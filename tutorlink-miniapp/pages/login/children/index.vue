<template>
  <view class="children">
    <view class="children__hero">
      <view :style="{ height: statusBarHeight + 'px' }"></view>
      <view class="children__nav">
        <text class="children__back" @click="back">‹</text>
      </view>
      <view class="children__head">
        <view class="children__title">选择/新增孩子</view>
        <view class="children__sub">请完善孩子信息，方便为TA推荐合适老师</view>
      </view>
    </view>

    <view class="children__sheet">
      <view
        class="children__item"
        v-for="(c, i) in kids"
        :key="i"
        :class="{ active: current === i }"
        @click="current = i"
      >
        <view class="children__avatar" :class="{ active: current === i }">
          <tl-icon name="child" :size="40" :color="current === i ? '#ffffff' : '#2B4ACB'" />
        </view>
        <view class="flex-1">
          <view class="children__name">{{ c.name }}</view>
          <view class="children__grade">{{ c.grade }}</view>
        </view>
        <view class="children__check" :class="{ active: current === i }">
          <tl-icon v-if="current === i" name="check" :size="24" color="#ffffff" />
        </view>
      </view>

      <view class="children__add" @click="addKid">
        <view class="children__add-icon">
          <tl-icon name="plus" :size="32" color="#2B4ACB" />
        </view>
        <text class="children__add-text">新增孩子</text>
      </view>

      <view class="children__foot">
        <view class="btn-primary" @click="done">完成</view>
      </view>
    </view>
  </view>
</template>

<script>
import { getStatusBarHeight } from '@/utils/system.js'
import { fetchChildren, chooseChild } from '@/api/auth.js'

export default {
  data() {
    return {
      statusBarHeight: 20,
      current: 0,
      kids: []
    }
  },
  created() {
    this.statusBarHeight = getStatusBarHeight()
  },
  onLoad() {
    this.loadChildren()
  },
  methods: {
    loadChildren() {
      fetchChildren().then((data) => {
        this.kids = data.children || []
        if (data.currentStudentId) {
          const idx = this.kids.findIndex((c) => String(c.studentId) === String(data.currentStudentId))
          if (idx >= 0) this.current = idx
        }
      })
    },
    back() {
      uni.navigateBack()
    },
    addKid() {
      uni.showToast({ title: '新增孩子（演示）', icon: 'none' })
    },
    done() {
      const kid = this.kids[this.current]
      if (!kid) {
        uni.showToast({ title: '请先选择孩子', icon: 'none' })
        return
      }
      chooseChild(kid.studentId).then(() => {
        uni.reLaunch({ url: '/pages/parent/home/index' })
      })
    }
  }
}
</script>

<style scoped>
.children {
  min-height: 100vh;
  background: linear-gradient(180deg, #0E1E3E 0%, #122A54 60%, #1B3868 100%);
  display: flex;
  flex-direction: column;
}
.children__hero {
  padding-bottom: 56rpx;
}
.children__nav {
  height: 88rpx;
  display: flex;
  align-items: center;
  padding: 0 32rpx;
}
.children__back {
  color: #ffffff;
  font-size: 56rpx;
  line-height: 1;
  padding: 0 20rpx 6rpx 0;
}
.children__head {
  padding: 24rpx 48rpx 0;
}
.children__title {
  font-size: 46rpx;
  font-weight: 700;
  color: #ffffff;
}
.children__sub {
  font-size: 26rpx;
  color: rgba(255, 255, 255, 0.6);
  margin-top: 16rpx;
}
.children__sheet {
  flex: 1;
  background: #ffffff;
  border-radius: 40rpx 40rpx 0 0;
  padding: 56rpx 48rpx 0;
  display: flex;
  flex-direction: column;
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
  background: #EAF0FF;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 24rpx;
}
.children__avatar.active {
  background: #2B4ACB;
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
.children__check {
  width: 44rpx;
  height: 44rpx;
  border-radius: 50%;
  border: 3rpx solid #C9D3E6;
  display: flex;
  align-items: center;
  justify-content: center;
}
.children__check.active {
  background: #2B4ACB;
  border-color: #2B4ACB;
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
  margin-top: auto;
  padding: 40rpx 0 80rpx;
}
</style>
