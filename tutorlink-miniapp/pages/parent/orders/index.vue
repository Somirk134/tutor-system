<template>
  <view class="page-no-tab">
    <tl-navbar title="我的订单" right-icon="⊕" />

    <!-- 状态页签 -->
    <view class="tabs">
      <view
        class="tabs__item"
        v-for="(t, i) in tabs"
        :key="i"
        :class="{ active: current === i }"
        @click="current = i"
      >{{ t }}</view>
    </view>

    <!-- 订单列表 -->
    <view class="card order" v-for="(o, i) in orders" :key="i">
      <view class="flex">
        <tl-avatar :name="o.teacher" :size="96" />
        <view class="flex-1" style="margin-left:20rpx;">
          <view class="flex-between">
            <text class="t-title" style="font-size:29rpx;">{{ o.name }}</text>
            <text class="order__status" :style="{ color: o.color }">{{ o.status }}</text>
          </view>
          <view class="t-sub" style="margin-top:8rpx;">{{ o.teacher }}</view>
          <view class="flex-between" style="margin-top:8rpx;">
            <text class="t-sub">{{ o.time }} {{ o.lessons }}</text>
            <text class="t-price">¥{{ o.amount }}</text>
          </view>
        </view>
      </view>
      <view class="order__actions">
        <view class="order__btn">{{ o.action }}</view>
      </view>
    </view>

    <view class="empty-tip">没有更多了</view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      current: 0,
      tabs: ['全部', '待支付', '待上课', '进行中', '已完成', '已取消'],
      orders: [
        {
          name: '初中数学一对一辅导',
          teacher: '李老师',
          time: '2024-05-24 19:00',
          lessons: '2课时',
          amount: 300,
          status: '进行中',
          color: '#22A06B',
          action: '查看详情'
        },
        {
          name: '高中物理一对一辅导',
          teacher: '王老师',
          time: '2024-05-20 19:00',
          lessons: '2课时',
          amount: 320,
          status: '已完成',
          color: '#8A94A6',
          action: '评价老师'
        },
        {
          name: '英语口语提升课',
          teacher: '张老师',
          time: '2024-05-18 10:00',
          lessons: '1课时',
          amount: 150,
          status: '已完成',
          color: '#8A94A6',
          action: '评价老师'
        }
      ]
    }
  }
}
</script>

<style scoped>
.tabs {
  display: flex;
  background: #ffffff;
  padding: 24rpx 24rpx 20rpx;
  justify-content: space-between;
}
.tabs__item {
  font-size: 26rpx;
  color: #8A94A6;
  position: relative;
  padding-bottom: 12rpx;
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
  border-radius: 30rpx;
  font-size: 24rpx;
  padding: 8rpx 28rpx;
}

.empty-tip {
  text-align: center;
  color: #A8B2C4;
  font-size: 24rpx;
  padding: 40rpx 0;
}
</style>
