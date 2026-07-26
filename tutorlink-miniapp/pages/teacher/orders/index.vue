<template>
  <view class="page">
    <tl-navbar title="订单管理" right-icon="⊕" />

    <!-- 状态页签 -->
    <view class="tabs">
      <view
        class="tabs__item"
        v-for="(t, i) in tabs"
        :key="i"
        :class="{ active: current === i }"
        @click="onTab(i)"
      >{{ t }}</view>
    </view>

    <!-- 订单列表 -->
    <view class="card order" v-for="(o, i) in orders" :key="i">
      <view class="flex">
        <tl-avatar :name="o.student" :size="96" />
        <view class="flex-1" style="margin-left:20rpx;">
          <view class="flex-between">
            <text class="t-title" style="font-size:29rpx;">{{ o.student }}</text>
            <text class="order__status" :style="{ color: o.color }">{{ o.status }}</text>
          </view>
          <view class="t-sub" style="margin-top:8rpx;">{{ o.course }}</view>
          <view class="flex-between" style="margin-top:8rpx;">
            <text class="t-sub">{{ o.time }}</text>
            <text class="t-price" v-if="o.amount">¥{{ o.amount }}</text>
          </view>
        </view>
      </view>
      <view class="order__actions">
        <view
          class="order__btn"
          v-for="(a, j) in o.actions"
          :key="j"
          :class="{ 'order__btn--primary': a.primary }"
          @click="onAction(o, a)"
        >{{ a.text }}</view>
      </view>
    </view>

    <tl-tabbar role="teacher" :current="2" />
  </view>
</template>

<script>
import { fetchTeacherOrders, confirmTeacherOrder, rejectTeacherOrder } from '@/api/teacher.js'

export default {
  data() {
    return {
      current: 0,
      tabs: ['全部', '待确认', '进行中', '已完成', '已取消'],
      orders: []
    }
  },
  onShow() {
    this.loadData()
  },
  methods: {
    async loadData() {
      try {
        this.orders = await fetchTeacherOrders(this.tabs[this.current]) || []
      } catch (e) {
        // 请求层已统一提示
      }
    },
    onTab(i) {
      this.current = i
      this.loadData()
    },
    async onAction(o, a) {
      try {
        if (a.text === '确认') {
          await confirmTeacherOrder(o.id)
          uni.showToast({ title: '已确认', icon: 'success' })
          this.loadData()
        } else if (a.text === '拒绝') {
          await rejectTeacherOrder(o.id)
          uni.showToast({ title: '已拒绝', icon: 'none' })
          this.loadData()
        } else {
          uni.showToast({ title: '功能演示', icon: 'none' })
        }
      } catch (e) {
        // 请求层已统一提示
      }
    }
  }
}
</script>

<style scoped>
.tabs {
  display: flex;
  background: #ffffff;
  padding: 24rpx 32rpx 18rpx;
}
.tabs__item {
  font-size: 26rpx;
  color: #8A94A6;
  margin-right: 48rpx;
  padding-bottom: 12rpx;
  position: relative;
}
.tabs__item.active {
  color: #122A54;
  font-weight: 600;
}
.tabs__item.active::after {
  content: '';
  position: absolute;
  left: 50%;
  transform: translateX(-50%);
  bottom: 0;
  width: 40rpx;
  height: 6rpx;
  border-radius: 3rpx;
  background: #122A54;
}

.order {
  margin-top: 24rpx;
}
.order__status {
  font-size: 24rpx;
  font-weight: 600;
}
.order__actions {
  display: flex;
  justify-content: flex-end;
  margin-top: 20rpx;
}
.order__btn {
  border: 2rpx solid #C9D3E6;
  color: #122A54;
  border-radius: 28rpx;
  font-size: 24rpx;
  padding: 8rpx 30rpx;
  margin-left: 16rpx;
}
.order__btn--primary {
  background: #122A54;
  border-color: #122A54;
  color: #ffffff;
}
</style>
