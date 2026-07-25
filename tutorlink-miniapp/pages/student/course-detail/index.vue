<template>
  <view class="page-no-tab">
    <tl-navbar title="课程详情" right-icon="⊕" />

    <!-- 课程信息 -->
    <view class="card" style="margin-top:24rpx;">
      <view class="t-title" style="font-size:36rpx;">高中数学一对一辅导</view>
      <view class="flex" style="margin-top:20rpx;">
        <text class="tag tag-navy">一对一</text>
        <text class="tag tag-blue">定制教学</text>
        <text class="tag tag-orange">随时可约</text>
      </view>
      <view class="flex-between" style="margin-top:24rpx;">
        <text class="t-price" style="font-size:44rpx;">¥150<text class="price-unit">/小时</text></text>
        <text class="t-sub">已售 298 课时</text>
      </view>
    </view>

    <!-- 课程要素 -->
    <view class="card">
      <view class="item-row">
        <view class="flex">
          <tl-icon name="target" :size="32" color="#2B4ACB" class="item-row__icon" />
          <text class="item-row__label">适合年级</text>
        </view>
        <text class="item-row__value">高一 - 高三 ›</text>
      </view>
      <view class="divider"></view>
      <view class="item-row">
        <view class="flex">
          <tl-icon name="monitor" :size="32" color="#2B4ACB" class="item-row__icon" />
          <text class="item-row__label">授课方式</text>
        </view>
        <text class="item-row__value">线上 / 线下均可 ›</text>
      </view>
      <view class="divider"></view>
      <view class="item-row" style="align-items:flex-start;">
        <view class="flex">
          <tl-icon name="file-text" :size="32" color="#2B4ACB" class="item-row__icon" />
          <text class="item-row__label">课程简介</text>
        </view>
      </view>
      <view class="intro">
        针对高中数学知识点，个性化定制学习方案，快速提升成绩。
      </view>
    </view>

    <!-- 课程大纲 -->
    <view class="card">
      <view class="flex-between">
        <text class="t-title">课程大纲</text>
        <text class="t-sub">共10课时</text>
      </view>
      <view class="outline">
        <view class="outline__row" v-for="(o, i) in outline" :key="i">
          <text class="outline__num">{{ i + 1 }}</text>
          <text class="outline__name">{{ o }}</text>
        </view>
      </view>
    </view>

    <!-- 底部操作 -->
    <view class="footer">
      <view class="footer__consult">咨询课程</view>
      <view class="footer__book" @click="go('/pages/student/booking/index')">立即预约</view>
      <view class="safe-bottom"></view>
    </view>
    <view style="height:140rpx;"></view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      outline: ['集合与常用逻辑', '函数与导数', '三角函数', '数列']
    }
  },
  methods: {
    go(url) {
      uni.navigateTo({ url })
    }
  }
}
</script>

<style scoped>
.price-unit {
  font-size: 24rpx;
  color: #8A94A6;
  font-weight: 400;
}
.item-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.item-row__icon {
  font-size: 30rpx;
  margin-right: 16rpx;
}
.item-row__label {
  font-size: 28rpx;
  color: #1F2A44;
}
.item-row__value {
  font-size: 26rpx;
  color: #8A94A6;
}
.intro {
  margin-top: 16rpx;
  font-size: 26rpx;
  color: #4A5568;
  line-height: 1.8;
  padding-left: 46rpx;
}

.outline {
  margin-top: 20rpx;
}
.outline__row {
  display: flex;
  align-items: center;
  padding: 20rpx 0;
  border-bottom: 2rpx solid #F5F7FB;
}
.outline__row:last-child {
  border-bottom: none;
}
.outline__num {
  width: 44rpx;
  height: 44rpx;
  background: #EAF0FF;
  color: #2B4ACB;
  border-radius: 12rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24rpx;
  margin-right: 20rpx;
  flex-shrink: 0;
}
.outline__name {
  font-size: 28rpx;
  color: #1F2A44;
}

.footer {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  background: #ffffff;
  border-top: 2rpx solid #F0F2F7;
  display: flex;
  flex-wrap: wrap;
  padding: 16rpx 32rpx;
  z-index: 99;
}
.footer__consult {
  flex: 1;
  height: 84rpx;
  border: 2rpx solid #122A54;
  color: #122A54;
  border-radius: 44rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 30rpx;
  margin-right: 24rpx;
}
.footer__book {
  flex: 1.4;
  height: 84rpx;
  background: #122A54;
  color: #ffffff;
  border-radius: 44rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 30rpx;
  font-weight: 600;
}
.safe-bottom {
  width: 100%;
}
</style>
