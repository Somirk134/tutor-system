<template>
  <view class="page-no-tab">
    <tl-navbar title="课堂监督" />

    <!-- ============ 上课中态 ============ -->
    <template v-if="state !== 'finished'">
      <!-- 上课状态 -->
      <view class="card lm__live" style="margin-top:24rpx;">
        <view class="lm__live-dot"></view>
        <view class="flex-1" style="margin-left:20rpx;">
          <view class="lm__live-title">孩子正在上课</view>
          <view class="t-sub" style="margin-top:6rpx;">{{ info.student }} · {{ info.course }}</view>
        </view>
        <text class="tag tag-green">进行中</text>
      </view>

      <!-- 课程信息 -->
      <view class="card">
        <view class="flex">
          <tl-avatar :name="info.teacher" :size="80" />
          <view class="flex-1" style="margin-left:20rpx;">
            <view class="t-title" style="font-size:30rpx;">{{ info.course }}</view>
            <view class="t-sub" style="margin-top:6rpx;">{{ info.teacher }} · {{ info.method }}授课</view>
          </view>
        </view>
        <view class="divider"></view>
        <view class="lm__row">
          <text class="lm__label">开始时间</text>
          <text class="lm__value">{{ startTime }}</text>
        </view>
        <view class="lm__row">
          <text class="lm__label">预计结束</text>
          <text class="lm__value">{{ endTime }}</text>
        </view>
        <view class="lm__row">
          <text class="lm__label">课堂状态</text>
          <text class="lm__value" style="color:#22A06B;">进行中 · 已上课 {{ elapsed }}</text>
        </view>
      </view>

      <!-- 提示 -->
      <view class="card lm__tip-card" style="margin-bottom:40rpx;">
        <view class="lm__tip-icon">
          <tl-icon name="chart" :size="34" color="#2B4ACB" />
        </view>
        <view class="flex-1" style="margin-left:20rpx;">
          <view class="lm__tip-title">课程结束后将自动生成学习报告</view>
          <view class="t-sub" style="margin-top:6rpx;">包含课堂记录、老师点评与课后作业</view>
        </view>
      </view>
    </template>

    <!-- ============ 已结束态 ============ -->
    <template v-else>
      <!-- 完成状态 -->
      <view class="card lm__done" style="margin-top:24rpx;">
        <view class="lm__done-circle">
          <tl-icon name="check" :size="52" color="#ffffff" />
        </view>
        <view class="lm__done-title">本次课程已完成</view>
        <view class="t-sub" style="margin-top:8rpx;">{{ info.course }} · {{ info.teacher }} · {{ startTime }}~{{ endTime }}</view>
      </view>

      <!-- 学习报告入口 -->
      <view class="card">
        <view class="t-title">学习报告</view>
        <view class="lm__entry" v-for="(e, i) in entries" :key="i" @click="onEntry(e)">
          <view class="lm__entry-icon">
            <tl-icon :name="e.icon" :size="34" color="#2B4ACB" />
          </view>
          <text class="lm__entry-name">{{ e.name }}</text>
          <text class="t-sub">查看</text>
          <text class="lm__arrow">›</text>
        </view>
      </view>

      <!-- 评价老师 -->
      <view class="card" style="margin-bottom:40rpx;">
        <view class="t-title">评价老师</view>
        <view class="lm__stars">
          <view v-for="n in 5" :key="n" class="lm__star" @click="rating = n">
            <tl-icon :name="n <= rating ? 'star-fill' : 'star'" :size="52" :color="n <= rating ? '#F7A400' : '#C9D3E6'" />
          </view>
        </view>
        <view class="btn-blue" style="margin-top:32rpx;" @click="submitRate">提交评价</view>
      </view>
    </template>
  </view>
</template>

<script>
import { fetchLessonMonitor, rateLesson } from '@/api/parent.js'

export default {
  data() {
    return {
      state: 'ongoing',
      elapsed: '',
      rating: 5,
      info: {},
      entries: [
        { icon: 'file-text', name: '课堂记录' },
        { icon: 'chat', name: '老师点评' },
        { icon: 'list', name: '课后作业' },
        { icon: 'chart', name: '学习报告', url: '/pages/parent/study-report/index' }
      ]
    }
  },
  computed: {
    startTime() {
      const t = (this.info.classTime || '').split(' ')[1] || ''
      return t.split('-')[0] || ''
    },
    endTime() {
      const t = (this.info.classTime || '').split(' ')[1] || ''
      return t.split('-')[1] || ''
    }
  },
  onLoad(options) {
    fetchLessonMonitor(options && options.lessonNo).then(data => {
      this.info = data
      this.state = data.state
      this.elapsed = data.elapsed
      if (data.record && data.record.parentRating) {
        this.rating = data.record.parentRating
      }
    })
  },
  methods: {
    onEntry(e) {
      if (e.url) {
        uni.navigateTo({ url: e.url })
      } else {
        uni.showToast({ title: '查看' + e.name, icon: 'none' })
      }
    },
    submitRate() {
      rateLesson(this.info.lessonNo, { rating: this.rating }).then(() => {
        uni.showToast({ title: '评价已提交', icon: 'success' })
      })
    }
  }
}
</script>

<style scoped>
.lm__live {
  display: flex;
  align-items: center;
}
.lm__live-dot {
  width: 20rpx;
  height: 20rpx;
  border-radius: 50%;
  background: #22A06B;
  box-shadow: 0 0 0 8rpx rgba(34, 160, 107, 0.15);
}
.lm__live-title {
  font-size: 32rpx;
  font-weight: 700;
  color: #1F2A44;
}

.lm__row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 22rpx;
}
.lm__label {
  font-size: 26rpx;
  color: #8A94A6;
}
.lm__value {
  font-size: 28rpx;
  color: #1F2A44;
  font-weight: 600;
}

.lm__tip-card {
  display: flex;
  align-items: center;
  background: #EAF0FF;
}
.lm__tip-icon {
  width: 72rpx;
  height: 72rpx;
  background: #ffffff;
  border-radius: 20rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}
.lm__tip-title {
  font-size: 28rpx;
  font-weight: 600;
  color: #1F2A44;
}

.lm__done {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding-top: 48rpx;
  padding-bottom: 48rpx;
}
.lm__done-circle {
  width: 132rpx;
  height: 132rpx;
  border-radius: 50%;
  background: #22A06B;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 12rpx 32rpx rgba(34, 160, 107, 0.25);
}
.lm__done-title {
  font-size: 36rpx;
  font-weight: 700;
  color: #1F2A44;
  margin-top: 28rpx;
}

.lm__entry {
  display: flex;
  align-items: center;
  padding: 26rpx 0;
  border-bottom: 2rpx solid #F5F7FB;
}
.lm__entry:last-child {
  border-bottom: none;
}
.lm__entry-icon {
  width: 68rpx;
  height: 68rpx;
  background: #EAF0FF;
  border-radius: 18rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 20rpx;
}
.lm__entry-name {
  flex: 1;
  font-size: 28rpx;
  color: #1F2A44;
  font-weight: 600;
}
.lm__arrow {
  font-size: 36rpx;
  color: #C9D3E6;
  margin-left: 12rpx;
}

.lm__stars {
  display: flex;
  justify-content: center;
  margin-top: 28rpx;
}
.lm__star {
  padding: 0 12rpx;
}
</style>
