<template>
  <view class="page-no-tab">
    <tl-navbar title="练习记录" />

    <!-- 汇总统计 -->
    <view class="card stats" style="margin-top:24rpx;">
      <view class="stats__item">
        <text class="stats__num">{{ summary.count }}</text>
        <text class="stats__label">练习次数</text>
      </view>
      <view class="stats__item">
        <text class="stats__num">{{ summary.questionCount }}</text>
        <text class="stats__label">累计题目</text>
      </view>
      <view class="stats__item">
        <text class="stats__num">{{ summary.accuracy }}%</text>
        <text class="stats__label">正确率</text>
      </view>
    </view>

    <!-- 记录列表 -->
    <view class="card" v-if="records.length">
      <view class="t-title">全部记录</view>
      <view class="log" v-for="(r, i) in records" :key="i">
        <view class="flex-1">
          <view class="log__name">{{ r.name }}</view>
          <view class="t-sub" style="margin-top:6rpx;">{{ r.subject }} · {{ r.practiceTime }} · 用时{{ r.duration }}</view>
        </view>
        <text class="log__score" :class="{ 'log__score--low': isLow(r) }">{{ r.correctCount }}/{{ r.questionCount }}</text>
      </view>
    </view>

    <!-- 空态 -->
    <view class="card empty" v-else>
      <tl-icon name="file-text" :size="72" color="#A8B2C4" />
      <text class="empty__text">还没有练习记录，去做一组题吧</text>
      <view class="empty__btn" @click="goPractice">去练习</view>
    </view>
  </view>
</template>

<script>
import { fetchPracticeRecords } from '@/api/student.js'

export default {
  data() {
    return {
      records: [],
      summary: { count: 0, questionCount: 0, correctCount: 0, accuracy: 0 }
    }
  },
  onShow() {
    this.loadData()
  },
  methods: {
    loadData() {
      fetchPracticeRecords({ page: 1, pageSize: 50 }).then(data => {
        this.records = data.records || []
        this.summary = data.summary || this.summary
      })
    },
    // 正确率低于 60% 标红提示
    isLow(r) {
      return r.questionCount > 0 && r.correctCount / r.questionCount < 0.6
    },
    goPractice() {
      uni.navigateBack()
    }
  }
}
</script>

<style scoped>
.stats {
  display: flex;
}
.stats__item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
}
.stats__num {
  font-size: 40rpx;
  font-weight: 700;
  color: #1F2A44;
}
.stats__label {
  font-size: 24rpx;
  color: #8A94A6;
  margin-top: 8rpx;
}
.log {
  display: flex;
  align-items: center;
  padding: 22rpx 0;
  border-bottom: 2rpx solid #F0F2F7;
}
.log:last-child {
  border-bottom: none;
  padding-bottom: 0;
}
.log__name {
  font-size: 28rpx;
  font-weight: 600;
  color: #1F2A44;
}
.log__score {
  font-size: 30rpx;
  font-weight: 700;
  color: #2B4ACB;
}
.log__score--low {
  color: #E5484D;
}
.empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 80rpx 32rpx;
}
.empty__text {
  font-size: 26rpx;
  color: #8A94A6;
  margin-top: 24rpx;
}
.empty__btn {
  margin-top: 32rpx;
  padding: 16rpx 64rpx;
  background: #2B4ACB;
  border-radius: 40rpx;
  font-size: 28rpx;
  color: #ffffff;
}
</style>
