<template>
  <view class="page-no-tab">
    <tl-navbar title="发布课程" right-icon="⊕" />

    <!-- 基础信息 -->
    <view class="card" style="margin-top:24rpx;">
      <view class="t-title">基础信息</view>
      <view class="form-item">
        <text class="form-item__label">课程名称</text>
        <input class="form-item__input" placeholder="请输入课程标题（不超过20字）" placeholder-class="ph" />
      </view>
      <view class="form-item">
        <text class="form-item__label">学科分类</text>
        <view class="form-item__select">
          <text class="ph">选择学科</text>
          <text class="form-item__arrow">›</text>
        </view>
      </view>
      <view class="form-item">
        <text class="form-item__label">年级阶段</text>
        <view class="form-item__select">
          <text class="ph">选择年级</text>
          <text class="form-item__arrow">›</text>
        </view>
      </view>
      <view class="form-item">
        <text class="form-item__label">授课方式</text>
        <view class="opts">
          <view class="opts__item active">线上授课</view>
          <view class="opts__item">线下授课</view>
        </view>
      </view>
      <view class="form-item">
        <text class="form-item__label">授课形式</text>
        <view class="opts">
          <view class="opts__item active">一对一</view>
          <view class="opts__item">小班课(2-5人)</view>
        </view>
      </view>
      <view class="form-item">
        <text class="form-item__label">课时价格</text>
        <view class="price-row">
          <input class="form-item__input" placeholder="输入课时价格" placeholder-class="ph" type="digit" />
          <text class="price-row__unit">元/小时</text>
        </view>
      </view>
    </view>

    <!-- 课程详情 -->
    <view class="card">
      <view class="t-title">课程详情</view>
      <view class="form-item">
        <text class="form-item__label">课程简介</text>
        <textarea class="form-item__textarea" placeholder="请输入课程简介（不超过200字）" placeholder-class="ph" />
      </view>
      <view class="form-item">
        <text class="form-item__label">教学内容</text>
        <textarea class="form-item__textarea" placeholder="请输入教学内容" placeholder-class="ph" />
      </view>
    </view>

    <!-- 底部操作 -->
    <view class="footer">
      <view class="footer__draft">保存草稿</view>
      <view class="footer__submit">提交审核</view>
      <view class="safe-bottom"></view>
    </view>
    <view style="height:140rpx;"></view>
  </view>
</template>

<script>
export default {}
</script>

<style scoped>
.form-item {
  margin-top: 28rpx;
}
.form-item__label {
  font-size: 26rpx;
  color: #4A5568;
  display: block;
  margin-bottom: 14rpx;
}
.form-item__input {
  background: #F5F7FB;
  border-radius: 14rpx;
  height: 80rpx;
  padding: 0 24rpx;
  font-size: 26rpx;
  flex: 1;
}
.form-item__select {
  background: #F5F7FB;
  border-radius: 14rpx;
  height: 80rpx;
  padding: 0 24rpx;
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.form-item__arrow {
  color: #C9D3E6;
  font-size: 32rpx;
}
.form-item__textarea {
  background: #F5F7FB;
  border-radius: 14rpx;
  width: 100%;
  height: 160rpx;
  padding: 20rpx 24rpx;
  font-size: 26rpx;
}
.ph {
  color: #A8B2C4;
  font-size: 26rpx;
}

.opts {
  display: flex;
}
.opts__item {
  border: 2rpx solid #E3E8F2;
  color: #4A5568;
  border-radius: 14rpx;
  font-size: 26rpx;
  padding: 14rpx 32rpx;
  margin-right: 20rpx;
}
.opts__item.active {
  background: #EAF0FF;
  border-color: #3E6AE1;
  color: #2B4ACB;
  font-weight: 600;
}

.price-row {
  display: flex;
  align-items: center;
}
.price-row__unit {
  font-size: 26rpx;
  color: #8A94A6;
  margin-left: 20rpx;
  flex-shrink: 0;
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
.footer__draft {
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
.footer__submit {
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
