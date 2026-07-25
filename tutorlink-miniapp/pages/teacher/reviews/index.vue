<template>
  <view class="page-no-tab">
    <tl-navbar title="学生评价" right-icon="⊕" />

    <!-- 评价概览 -->
    <view class="card" style="margin-top:24rpx;">
      <view class="flex-between">
        <view class="flex">
          <text class="t-sub">好评率</text>
          <text class="overview__rate">98%</text>
        </view>
        <text class="t-sub">全部评价(156) ›</text>
      </view>
      <view class="t-sub" style="margin-top:16rpx;">全部评价 (156)</view>
    </view>

    <!-- 评价列表 -->
    <view class="card review" v-for="(r, i) in reviews" :key="i">
      <view class="flex">
        <tl-avatar :name="r.name" :size="88" />
        <view class="flex-1" style="margin-left:20rpx;">
          <view class="flex-between">
            <text class="t-title" style="font-size:28rpx;">{{ r.name }}</text>
            <text class="t-sub">{{ r.time }}</text>
          </view>
          <view class="flex" style="margin-top:6rpx;">
            <text class="t-sub" style="margin-right:16rpx;">{{ r.grade }}</text>
            <tl-stars :value="r.stars" :size="24" />
          </view>
        </view>
      </view>
      <view class="review__content">{{ r.content }}</view>
      <view class="review__reply" v-if="!r.replied">
        <text class="review__reply-btn">回复</text>
      </view>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      reviews: [
        { name: '张同学', grade: '高一', stars: 5, time: '05-23', content: '讲得非常清晰，方法很实用，收获很大！' },
        { name: '李同学', grade: '初二', stars: 5, time: '05-22', content: '很有耐心，遇到不懂的题都会细心讲解，赞！' },
        { name: '王同学', grade: '高三', stars: 4, time: '05-21', content: '提分明显，解题思路清晰，感谢老师！' },
        { name: '陈同学', grade: '初三', stars: 4, time: '05-20', content: '课程不错，节奏把握很好，继续加油！' }
      ]
    }
  }
}
</script>

<style scoped>
.overview__rate {
  font-size: 44rpx;
  font-weight: 700;
  color: #122A54;
  margin-left: 16rpx;
}
.review__content {
  margin-top: 18rpx;
  font-size: 26rpx;
  color: #4A5568;
  line-height: 1.7;
}
.review__reply {
  display: flex;
  justify-content: flex-end;
  margin-top: 16rpx;
}
.review__reply-btn {
  border: 2rpx solid #C9D3E6;
  color: #122A54;
  border-radius: 26rpx;
  font-size: 24rpx;
  padding: 6rpx 28rpx;
}
</style>
