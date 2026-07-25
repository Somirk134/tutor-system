<template>
  <view class="page-no-tab">
    <tl-navbar title="约课上课" right-icon="⊕" />

    <!-- 选择上课时间（月历） -->
    <view class="card" style="margin-top:24rpx;">
      <view class="flex-between">
        <text class="cal__arrow">‹</text>
        <text class="cal__month">选择上课时间</text>
        <text class="cal__arrow">›</text>
      </view>
      <view class="cal__week">
        <text class="cal__wd" v-for="(w, i) in weekDays" :key="i">{{ w }}</text>
      </view>
      <view class="cal__grid">
        <view
          class="cal__day"
          v-for="(d, i) in days"
          :key="i"
          :class="{ active: d === 23, empty: !d }"
        >{{ d || '' }}</view>
      </view>
    </view>

    <!-- 选择时间段 -->
    <view class="card">
      <view class="t-title">选择时间段</view>
      <view class="slots">
        <view
          class="slots__item"
          v-for="(s, i) in slots"
          :key="i"
          :class="{ active: selected === i, disabled: s.disabled }"
          @click="!s.disabled && (selected = i)"
        >
          <text class="slots__time">{{ s.time }}</text>
          <text class="slots__price">{{ s.disabled ? '已约满' : '¥' + s.price }}</text>
        </view>
      </view>
    </view>

    <!-- 所选时间 -->
    <view class="card">
      <view class="flex-between">
        <text class="t-sub">所选时间</text>
        <text class="t-title" style="font-size:28rpx;">5月23日（周四）14:00-15:00</text>
      </view>
    </view>

    <!-- 确认预约 -->
    <view style="padding: 8rpx 24rpx 40rpx;">
      <view class="btn-primary" @click="confirm">确认预约</view>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      weekDays: ['日', '一', '二', '三', '四', '五', '六'],
      // 2024年5月：5月1日为周三
      days: [
        '', '', '', 1, 2, 3, 4,
        5, 6, 7, 8, 9, 10, 11,
        12, 13, 14, 15, 16, 17, 18,
        19, 20, 21, 22, 23, 24, 25,
        26, 27, 28, 29, 30, 31, ''
      ],
      selected: 2,
      slots: [
        { time: '09:00-10:00', price: 150 },
        { time: '10:00-11:00', price: 150, disabled: true },
        { time: '14:00-15:00', price: 150 },
        { time: '15:00-16:00', price: 150 },
        { time: '16:00-16:50', price: 150 },
        { time: '19:00-20:00', price: 150 }
      ]
    }
  },
  methods: {
    confirm() {
      uni.showToast({ title: '预约成功', icon: 'success' })
    }
  }
}
</script>

<style scoped>
.cal__arrow {
  font-size: 40rpx;
  color: #8A94A6;
  padding: 0 16rpx;
}
.cal__month {
  font-size: 30rpx;
  font-weight: 600;
  color: #1F2A44;
}
.cal__week {
  display: flex;
  margin-top: 28rpx;
}
.cal__wd {
  flex: 1;
  text-align: center;
  font-size: 24rpx;
  color: #8A94A6;
}
.cal__grid {
  display: flex;
  flex-wrap: wrap;
  margin-top: 12rpx;
}
.cal__day {
  width: 14.28%;
  height: 72rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 26rpx;
  color: #1F2A44;
}
.cal__day.active {
  background: #122A54;
  color: #ffffff;
  border-radius: 18rpx;
  font-weight: 600;
}
.cal__day.empty {
  visibility: hidden;
}

.slots {
  display: flex;
  flex-wrap: wrap;
  margin-top: 20rpx;
}
.slots__item {
  width: calc(50% - 12rpx);
  border: 2rpx solid #E3E8F2;
  border-radius: 16rpx;
  padding: 18rpx 24rpx;
  margin: 0 24rpx 20rpx 0;
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.slots__item:nth-child(2n) {
  margin-right: 0;
}
.slots__item.active {
  border-color: #122A54;
  background: #EAF0FF;
}
.slots__item.active .slots__time {
  color: #122A54;
  font-weight: 600;
}
.slots__item.disabled {
  background: #F5F7FB;
  border-color: #F0F2F7;
}
.slots__item.disabled .slots__time,
.slots__item.disabled .slots__price {
  color: #C0C8D6;
}
.slots__time {
  font-size: 26rpx;
  color: #1F2A44;
}
.slots__price {
  font-size: 24rpx;
  color: #F2622B;
  font-weight: 600;
}
</style>
