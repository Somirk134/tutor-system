<template>
  <view class="page-no-tab">
    <tl-navbar title="约课上课" />

    <!-- 课程信息 -->
    <view class="card" style="margin-top:24rpx;" v-if="course.name">
      <view class="flex-between">
        <text class="t-title">{{ course.name }}</text>
        <text class="slots__price">¥{{ course.price }}/课时</text>
      </view>
      <view class="t-sub" style="margin-top:8rpx;">授课老师：{{ course.teacher }}</view>
    </view>

    <!-- 选择上课时间（月历） -->
    <view class="card">
      <view class="flex-between">
        <text class="cal__arrow" @click="changeMonth(-1)">‹</text>
        <text class="cal__month">{{ year }}年{{ month }}月</text>
        <text class="cal__arrow" @click="changeMonth(1)">›</text>
      </view>
      <view class="cal__week">
        <text class="cal__wd" v-for="(w, i) in weekDays" :key="i">{{ w }}</text>
      </view>
      <view class="cal__grid">
        <view
          class="cal__day"
          v-for="(d, i) in days"
          :key="i"
          :class="{ active: d && d.date === selectedDate, empty: !d, past: d && d.past }"
          @click="d && !d.past && selectDate(d.date)"
        >{{ d ? d.day : '' }}</view>
      </view>
    </view>

    <!-- 选择时间段 -->
    <view class="card">
      <view class="t-title">选择时间段</view>
      <view class="slots" v-if="slots.length">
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
      <view class="t-sub" style="margin-top:16rpx;" v-else>{{ loading ? '加载中...' : '请先选择日期' }}</view>
    </view>

    <!-- 所选时间 -->
    <view class="card">
      <view class="flex-between">
        <text class="t-sub">所选时间</text>
        <text class="t-title" style="font-size:28rpx;">{{ chosenText }}</text>
      </view>
    </view>

    <!-- 确认预约 -->
    <view style="padding: 8rpx 24rpx 40rpx;">
      <view class="btn-primary" @click="confirm">确认预约</view>
    </view>
  </view>
</template>

<script>
import { fetchBookingSlots, createBooking } from '@/api/student.js'

export default {
  data() {
    return {
      courseId: null,
      course: {},
      weekDays: ['日', '一', '二', '三', '四', '五', '六'],
      year: 0,
      month: 0,
      days: [],
      selectedDate: '',
      slots: [],
      selected: -1,
      loading: false,
      submitting: false
    }
  },
  computed: {
    chosenText() {
      if (!this.selectedDate || this.selected < 0 || !this.slots[this.selected]) {
        return '请选择日期和时段'
      }
      const [y, m, d] = this.selectedDate.split('-').map(Number)
      const week = '日一二三四五六'[new Date(y, m - 1, d).getDay()]
      return m + '月' + d + '日（周' + week + '）' + this.slots[this.selected].time
    }
  },
  onLoad(options) {
    this.courseId = options && options.courseId
    const now = new Date()
    this.year = now.getFullYear()
    this.month = now.getMonth() + 1
    this.buildCalendar()
    // 默认选中今天
    this.selectDate(this.fmt(now))
  },
  methods: {
    fmt(d) {
      const p = n => (n < 10 ? '0' + n : '' + n)
      return d.getFullYear() + '-' + p(d.getMonth() + 1) + '-' + p(d.getDate())
    },
    buildCalendar() {
      const first = new Date(this.year, this.month - 1, 1)
      const total = new Date(this.year, this.month, 0).getDate()
      const today = this.fmt(new Date())
      const days = []
      for (let i = 0; i < first.getDay(); i++) days.push(null)
      for (let d = 1; d <= total; d++) {
        const date = this.fmt(new Date(this.year, this.month - 1, d))
        days.push({ day: d, date, past: date < today })
      }
      this.days = days
    },
    changeMonth(step) {
      const now = new Date()
      const target = new Date(this.year, this.month - 1 + step, 1)
      // 不允许翻到当前月之前
      if (target < new Date(now.getFullYear(), now.getMonth(), 1)) return
      this.year = target.getFullYear()
      this.month = target.getMonth() + 1
      this.buildCalendar()
    },
    async selectDate(date) {
      this.selectedDate = date
      this.selected = -1
      if (!this.courseId) {
        uni.showToast({ title: '缺少课程参数', icon: 'none' })
        return
      }
      this.loading = true
      try {
        const data = await fetchBookingSlots(this.courseId, date)
        this.course = data.course || {}
        this.slots = data.slots || []
        // 默认选中第一个可约时段
        this.selected = this.slots.findIndex(s => !s.disabled)
      } catch (e) {
        this.slots = []
      } finally {
        this.loading = false
      }
    },
    async confirm() {
      if (this.selected < 0 || !this.slots[this.selected]) {
        uni.showToast({ title: '请选择可约时段', icon: 'none' })
        return
      }
      if (this.submitting) return
      this.submitting = true
      try {
        const res = await createBooking({
          courseId: this.courseId,
          date: this.selectedDate,
          time: this.slots[this.selected].time
        })
        uni.showModal({
          title: '预约成功',
          content: res.parentNotified
            ? '订单已生成，已通知家长完成支付'
            : '订单已生成（待支付），可在家长端订单中支付',
          showCancel: false,
          success: () => uni.navigateBack()
        })
      } catch (e) {
        // 时段被抓先预约等：刷新时段重选
        this.selectDate(this.selectedDate)
      } finally {
        this.submitting = false
      }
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
.cal__day.past {
  color: #C0C8D6;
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
