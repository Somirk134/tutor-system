<template>
  <view class="page-no-tab">
    <tl-navbar title="本次课程" />

    <!-- ============ 课前 / 进行中态 ============ -->
    <template v-if="state !== 'finished'">
      <!-- 课程信息 -->
      <view class="card" style="margin-top:24rpx;">
        <view class="flex">
          <view class="ls__course-icon">
            <tl-icon name="book" :size="44" color="#2B4ACB" />
          </view>
          <view class="flex-1" style="margin-left:22rpx;">
            <view class="t-title" style="font-size:32rpx;">{{ info.course }}</view>
            <view class="t-sub" style="margin-top:8rpx;">{{ info.teacher }} · {{ info.classTime }}</view>
          </view>
        </view>
        <view class="divider"></view>
        <view class="ls__row">
          <text class="ls__label">课程状态</text>
          <text class="tag tag-green">{{ state === 'ongoing' ? '进行中' : '即将开始' }}</text>
        </view>
        <view class="ls__row">
          <text class="ls__label">距离开始</text>
          <text class="ls__count">{{ countdown }}</text>
        </view>
      </view>

      <!-- 授课方式 -->
      <view class="card">
        <view class="flex">
          <view class="ls__meet-icon">
            <tl-icon name="video" :size="36" color="#2B4ACB" />
          </view>
          <view style="margin-left:20rpx;">
            <view class="t-title" style="font-size:30rpx;">{{ info.method }}</view>
            <view class="t-sub" style="margin-top:6rpx;">授课方式 · 线上1对1</view>
          </view>
        </view>
        <view class="ls__meet-info">
          <view class="ls__row">
            <text class="ls__label">会议号</text>
            <text class="ls__value">{{ info.meetingId }}</text>
          </view>
          <view class="ls__row">
            <text class="ls__label">密码</text>
            <text class="ls__value">{{ info.password }}</text>
          </view>
        </view>
        <view class="ls__meet-btns">
          <view class="ls__btn-ghost" @click="copyMeeting">
            <tl-icon name="copy" :size="28" color="#2B4ACB" />
            <text class="ls__btn-ghost-text">复制会议号</text>
          </view>
          <view class="ls__btn-solid" @click="openMeeting">
            <tl-icon name="video" :size="28" color="#ffffff" />
            <text class="ls__btn-solid-text">打开腾讯会议</text>
          </view>
        </view>
      </view>

      <!-- 课程资料 -->
      <view class="card">
        <view class="flex-between">
          <text class="t-title">课程资料</text>
          <text class="t-sub">共{{ files.length }}份</text>
        </view>
        <view class="ls__file" v-for="(f, i) in files" :key="i" @click="previewFile(f)">
          <view class="ls__file-icon">
            <tl-icon name="file-text" :size="34" color="#2B4ACB" />
          </view>
          <view class="flex-1" style="margin-left:20rpx;">
            <view class="ls__file-name">{{ f.name }}</view>
            <view class="t-sub" style="margin-top:4rpx;">{{ f.size }}</view>
          </view>
          <text class="ls__arrow">›</text>
        </view>
      </view>

      <!-- 课前准备 -->
      <view class="card">
        <view class="t-title">课前准备</view>
        <view class="ls__check" v-for="(c, i) in checklist" :key="i">
          <tl-icon name="check-circle" :size="30" color="#22A06B" />
          <text class="ls__check-text">{{ c }}</text>
        </view>
      </view>

      <!-- 课程说明 -->
      <view class="card" style="margin-bottom:40rpx;">
        <view class="t-title">课程说明</view>
        <view class="ls__desc">本节课程：一次函数。请提前预习教材 P20~P23，课堂将结合例题讲解函数图像与实际应用。</view>
      </view>
    </template>

    <!-- ============ 课后态 ============ -->
    <template v-else>
      <!-- 完成状态 -->
      <view class="card ls__done" style="margin-top:24rpx;">
        <view class="ls__done-circle">
          <tl-icon name="check" :size="56" color="#ffffff" />
        </view>
        <view class="ls__done-title">课程已完成</view>
        <view class="t-sub" style="margin-top:10rpx;">{{ info.course }} · {{ info.classTime }}</view>
      </view>

      <!-- 课堂记录 -->
      <view class="card">
        <view class="t-title">课堂记录</view>
        <view class="ls__row">
          <text class="ls__label">老师</text>
          <text class="ls__value">{{ info.teacher }}</text>
        </view>
        <view class="ls__row">
          <text class="ls__label">授课时长</text>
          <text class="ls__value">90分钟</text>
        </view>
        <view class="ls__row" v-if="record.content">
          <text class="ls__label">本节内容</text>
          <text class="ls__value">{{ record.content }}</text>
        </view>
      </view>

      <!-- 老师点评 -->
      <view class="card" v-if="review.mastered || review.weak">
        <view class="t-title">老师点评</view>
        <view class="ls__review">
          <view class="ls__review-row" v-if="review.mastered">
            <tl-icon name="check-circle" :size="30" color="#22A06B" />
            <text class="ls__review-text">今天掌握了：{{ review.mastered }}</text>
          </view>
          <view class="ls__review-row" v-if="review.weak">
            <tl-icon name="info" :size="30" color="#F2622B" />
            <text class="ls__review-text">需要加强：{{ review.weak }}</text>
          </view>
        </view>
      </view>

      <!-- 课后入口 -->
      <view class="card">
        <view class="ls__entry" v-for="(e, i) in entries" :key="i" @click="onEntry(e)">
          <view class="ls__entry-icon">
            <tl-icon :name="e.icon" :size="34" color="#2B4ACB" />
          </view>
          <text class="ls__entry-name">{{ e.name }}</text>
          <text class="t-sub">查看</text>
          <text class="ls__arrow" style="margin-left:12rpx;">›</text>
        </view>
      </view>

      <!-- 评价老师 -->
      <view class="card" style="margin-bottom:40rpx;">
        <view class="t-title">评价老师</view>
        <view class="ls__stars">
          <view v-for="n in 5" :key="n" class="ls__star" @click="rating = n">
            <tl-icon :name="n <= rating ? 'star-fill' : 'star'" :size="52" :color="n <= rating ? '#F7A400' : '#C9D3E6'" />
          </view>
        </view>
        <view class="btn-blue" style="margin-top:32rpx;" @click="submitRate">提交评价</view>
      </view>
    </template>
  </view>
</template>

<script>
import { fetchLessonSpace, rateLessonSpace } from '@/api/student.js'

export default {
  data() {
    return {
      state: 'upcoming',
      countdown: '00:18:35',
      rating: 5,
      timer: null,
      remain: 18 * 60 + 35,
      info: {},
      record: {},
      review: {},
      files: [],
      checklist: ['带草稿纸', '打开摄像头', '网络正常'],
      entries: [
        { icon: 'file-text', name: '课堂资料' },
        { icon: 'list', name: '课后作业', url: '/pages/student/homework/index' },
        { icon: 'chart', name: '学习报告', url: '/pages/parent/study-report/index' }
      ]
    }
  },
  onLoad(options) {
    this.loadData(options && options.lessonNo)
  },
  onUnload() {
    if (this.timer) clearInterval(this.timer)
  },
  methods: {
    async loadData(lessonNo) {
      try {
        const data = await fetchLessonSpace(lessonNo)
        this.info = data
        this.state = data.state
        this.record = data.record || {}
        this.review = data.review || {}
        this.files = data.files || []
        if (this.state !== 'finished' && !this.timer) {
          this.timer = setInterval(() => {
            if (this.remain > 0) {
              this.remain--
              const m = Math.floor(this.remain / 60)
              const s = this.remain % 60
              this.countdown = '00:' + String(m).padStart(2, '0') + ':' + String(s).padStart(2, '0')
            }
          }, 1000)
        }
      } catch (e) {
        // 未登录等异常由请求层统一处理
      }
    },
    copyMeeting() {
      uni.setClipboardData({
        data: String(this.info.meetingId || '').replace(/\s/g, ''),
        success() {
          uni.showToast({ title: '会议号已复制', icon: 'none' })
        }
      })
    },
    openMeeting() {
      uni.showToast({ title: '正在拉起腾讯会议', icon: 'none' })
    },
    previewFile(f) {
      uni.showToast({ title: '预览 ' + f.name, icon: 'none' })
    },
    onEntry(e) {
      if (e.url) {
        let url = e.url
        if (url.indexOf('homework') > -1 && this.info.lessonNo) {
          url += '?lessonNo=' + this.info.lessonNo
        }
        uni.navigateTo({ url })
      } else {
        uni.showToast({ title: '查看课堂资料', icon: 'none' })
      }
    },
    async submitRate() {
      try {
        await rateLessonSpace(this.info.lessonNo, { rating: this.rating })
        uni.showToast({ title: '评价已提交', icon: 'success' })
      } catch (e) {
        // 异常由请求层统一提示
      }
    }
  }
}
</script>

<style scoped>
.ls__course-icon {
  width: 88rpx;
  height: 88rpx;
  background: #EAF0FF;
  border-radius: 24rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}
.ls__row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 22rpx;
}
.ls__label {
  font-size: 26rpx;
  color: #8A94A6;
}
.ls__value {
  font-size: 28rpx;
  color: #1F2A44;
  font-weight: 600;
}
.ls__count {
  font-size: 32rpx;
  color: #2B4ACB;
  font-weight: 700;
}

.ls__meet-icon {
  width: 76rpx;
  height: 76rpx;
  background: #EAF0FF;
  border-radius: 20rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}
.ls__meet-info {
  background: #F5F7FB;
  border-radius: 20rpx;
  padding: 8rpx 28rpx 28rpx;
  margin-top: 26rpx;
}
.ls__meet-btns {
  display: flex;
  margin-top: 28rpx;
}
.ls__btn-ghost {
  flex: 1;
  height: 84rpx;
  border: 2rpx solid #2B4ACB;
  border-radius: 42rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}
.ls__btn-ghost-text {
  font-size: 28rpx;
  color: #2B4ACB;
  font-weight: 600;
  margin-left: 10rpx;
}
.ls__btn-solid {
  flex: 1;
  height: 84rpx;
  background: #2B4ACB;
  border-radius: 42rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-left: 20rpx;
}
.ls__btn-solid-text {
  font-size: 28rpx;
  color: #ffffff;
  font-weight: 600;
  margin-left: 10rpx;
}

.ls__file {
  display: flex;
  align-items: center;
  padding: 24rpx 0;
  border-bottom: 2rpx solid #F5F7FB;
}
.ls__file:last-child {
  border-bottom: none;
  padding-bottom: 8rpx;
}
.ls__file-icon {
  width: 68rpx;
  height: 68rpx;
  background: #EAF0FF;
  border-radius: 18rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}
.ls__file-name {
  font-size: 28rpx;
  color: #1F2A44;
  font-weight: 600;
}
.ls__arrow {
  font-size: 36rpx;
  color: #C9D3E6;
}

.ls__check {
  display: flex;
  align-items: center;
  margin-top: 24rpx;
}
.ls__check-text {
  font-size: 28rpx;
  color: #1F2A44;
  margin-left: 14rpx;
}
.ls__desc {
  font-size: 26rpx;
  color: #4A5568;
  line-height: 1.7;
  margin-top: 18rpx;
}

.ls__done {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding-top: 48rpx;
  padding-bottom: 48rpx;
}
.ls__done-circle {
  width: 140rpx;
  height: 140rpx;
  border-radius: 50%;
  background: #22A06B;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 12rpx 32rpx rgba(34, 160, 107, 0.25);
}
.ls__done-title {
  font-size: 36rpx;
  font-weight: 700;
  color: #1F2A44;
  margin-top: 28rpx;
}

.ls__review {
  margin-top: 8rpx;
}
.ls__review-row {
  display: flex;
  align-items: center;
  margin-top: 22rpx;
}
.ls__review-text {
  font-size: 28rpx;
  color: #1F2A44;
  margin-left: 14rpx;
}

.ls__entry {
  display: flex;
  align-items: center;
  padding: 26rpx 0;
  border-bottom: 2rpx solid #F5F7FB;
}
.ls__entry:last-child {
  border-bottom: none;
}
.ls__entry-icon {
  width: 68rpx;
  height: 68rpx;
  background: #EAF0FF;
  border-radius: 18rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 20rpx;
}
.ls__entry-name {
  flex: 1;
  font-size: 28rpx;
  color: #1F2A44;
  font-weight: 600;
}

.ls__stars {
  display: flex;
  justify-content: center;
  margin-top: 28rpx;
}
.ls__star {
  padding: 0 12rpx;
}
</style>
