<template>
  <view class="page-no-tab">
    <tl-navbar title="学生评价" right-icon="⊕" />

    <!-- 评价概览 -->
    <view class="card" style="margin-top:24rpx;">
      <view class="flex-between">
        <view class="flex">
          <text class="t-sub">好评率</text>
          <text class="overview__rate">{{ goodRate }}</text>
        </view>
        <text class="t-sub">全部评价({{ total }}) ›</text>
      </view>
      <view class="t-sub" style="margin-top:16rpx;">全部评价 ({{ total }})</view>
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
        <text class="review__reply-btn" @click="reply(r)">回复</text>
      </view>
    </view>
  </view>
</template>

<script>
import { fetchTeacherReviews, replyTeacherReview } from '@/api/teacher.js'

export default {
  data() {
    return {
      goodRate: '',
      total: 0,
      reviews: []
    }
  },
  onShow() {
    this.loadData()
  },
  methods: {
    async loadData() {
      try {
        const data = await fetchTeacherReviews()
        this.goodRate = data.goodRate
        this.total = data.total
        this.reviews = data.list || []
      } catch (e) {
        // 请求层已统一提示
      }
    },
    reply(r) {
      uni.showModal({
        title: '回复评价',
        editable: true,
        placeholderText: '请输入回复内容',
        success: async (res) => {
          if (res.confirm && res.content) {
            try {
              await replyTeacherReview(r.id, res.content)
              uni.showToast({ title: '已回复', icon: 'success' })
              this.loadData()
            } catch (e) {
              // 请求层已统一提示
            }
          }
        }
      })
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
