<template>
  <view class="page-no-tab">
    <tl-navbar title="订单支付" right-icon="⊕" />

    <!-- 下单 / 支付结果 -->
    <view class="success">
      <view class="success__circle" :class="{ 'success__circle--wait': !paid }">
        <tl-icon :name="paid ? 'check' : 'clock'" :size="52" color="#ffffff" />
      </view>
      <view class="success__title">{{ paid ? '下单成功！' : '订单待支付' }}</view>
      <view class="success__no">订单号：{{ order.orderNo }}</view>
      <view class="success__tip">{{ paid ? '请耐心等待老师确认上课安排' : '请完成微信支付以锁定课程名额' }}</view>
    </view>

    <!-- 课程信息 -->
    <view class="card">
      <view class="t-title">课程信息</view>
      <view class="info">
        <view class="info__row">
          <text class="info__label">课程</text>
          <text class="info__value info__value--strong">{{ order.course }}</text>
        </view>
        <view class="info__row">
          <text class="info__label">老师</text>
          <text class="info__value">{{ order.teacher }}</text>
        </view>
        <view class="info__row">
          <text class="info__label">上课时间</text>
          <text class="info__value">{{ order.classTime }}</text>
        </view>
        <view class="info__row">
          <text class="info__label">课时</text>
          <text class="info__value">{{ order.hours }}课时</text>
        </view>
        <view class="info__row">
          <text class="info__label">单价</text>
          <text class="info__value">{{ order.unitPrice }}</text>
        </view>
        <view class="divider"></view>
        <view class="info__row">
          <text class="info__label">支付金额</text>
          <text class="t-price" style="font-size:36rpx;">¥{{ order.amount }}</text>
        </view>
      </view>
    </view>

    <!-- 操作 -->
    <view class="actions" v-if="paid">
      <view class="actions__btn actions__btn--outline" @click="go('/pages/parent/orders/index')">查看订单</view>
      <view class="actions__btn actions__btn--primary" @click="go('/pages/parent/home/index')">去逛逛</view>
    </view>
    <view class="actions" v-else>
      <view class="actions__btn actions__btn--outline" @click="go('/pages/parent/orders/index')">查看订单</view>
      <view class="actions__btn actions__btn--primary" @click="startPay">立即支付</view>
    </view>
    <view class="tip">您可以在"我的订单"中查看订单进度</view>
  </view>
</template>

<script>
import { createOrder, payOrder, confirmPayOrder } from '@/api/parent.js'

export default {
  data() {
    return {
      order: {},
      paid: false
    }
  },
  onLoad(options) {
    const courseId = options && options.courseId ? options.courseId : 1
    // 创建订单后发起支付：后端未配商户凭证时为 mock 直接成功，已配时拉起微信收银台
    createOrder({ courseId, hours: 2 })
      .then((order) => {
        this.order = order || {}
        this.startPay()
      })
  },
  methods: {
    startPay() {
      if (!this.order.id) {
        return
      }
      payOrder(this.order.id).then((res) => {
        if (res && res.payType === 'wxpay') {
          this.order = res.order || this.order
          this.requestWxPayment(res.payParams || {})
        } else {
          // mock 支付：后端已直接置为待确认
          this.order = (res && res.order) || res || this.order
          this.paid = true
        }
      })
    },
    requestWxPayment(params) {
      uni.requestPayment({
        provider: 'wxpay',
        timeStamp: params.timeStamp,
        nonceStr: params.nonceStr,
        package: params.package,
        signType: params.signType,
        paySign: params.paySign,
        success: () => {
          // 支付完成后主动查单确认（本地无公网回调时的兜底）
          confirmPayOrder(this.order.id).then((order) => {
            this.order = order || this.order
            this.paid = true
          })
        },
        fail: () => {
          uni.showToast({ title: '支付未完成，可点击立即支付重试', icon: 'none' })
        }
      })
    },
    go(url) {
      uni.navigateTo({ url })
    }
  }
}
</script>

<style scoped>
.success {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 70rpx 0 50rpx;
}
.success__circle {
  width: 140rpx;
  height: 140rpx;
  border-radius: 50%;
  background: #122A54;
  color: #ffffff;
  font-size: 72rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}
.success__circle--wait {
  background: #F7A400;
}
.success__title {
  font-size: 40rpx;
  font-weight: 700;
  color: #1F2A44;
  margin-top: 32rpx;
}
.success__no {
  font-size: 26rpx;
  color: #8A94A6;
  margin-top: 16rpx;
}
.success__tip {
  font-size: 24rpx;
  color: #A8B2C4;
  margin-top: 8rpx;
}

.info {
  margin-top: 8rpx;
}
.info__row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 26rpx;
}
.info__label {
  font-size: 26rpx;
  color: #8A94A6;
}
.info__value {
  font-size: 26rpx;
  color: #1F2A44;
}
.info__value--strong {
  font-weight: 600;
  font-size: 28rpx;
}

.actions {
  display: flex;
  padding: 30rpx 40rpx 0;
}
.actions__btn {
  flex: 1;
  height: 84rpx;
  border-radius: 44rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 30rpx;
}
.actions__btn--outline {
  border: 2rpx solid #C9D3E6;
  color: #122A54;
  background: #ffffff;
  margin-right: 28rpx;
}
.actions__btn--primary {
  background: #2B4ACB;
  color: #ffffff;
  font-weight: 600;
}
.tip {
  text-align: center;
  font-size: 24rpx;
  color: #A8B2C4;
  margin-top: 32rpx;
}
</style>
