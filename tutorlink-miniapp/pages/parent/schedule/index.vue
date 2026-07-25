<template>
  <view class="page">
    <tl-navbar title="我的课程表" right-icon="⊕" />

    <!-- 月份切换 + 周历 -->
    <view class="cal card" style="margin-top:24rpx;">
      <view class="flex-between">
        <text class="cal__arrow">‹</text>
        <text class="cal__month">2024年5月</text>
        <text class="cal__arrow">›</text>
      </view>
      <view class="cal__week">
        <text class="cal__wd" v-for="(w, i) in weekDays" :key="i">{{ w }}</text>
      </view>
      <view class="cal__days">
        <view
          class="cal__day"
          v-for="(d, i) in days"
          :key="i"
          :class="{ active: d.active, marked: d.marked }"
        >
          <text>{{ d.n }}</text>
          <view class="cal__dot" v-if="d.marked && !d.active"></view>
        </view>
      </view>
    </view>

    <!-- 日程列表 -->
    <view v-for="(day, di) in scheduleDays" :key="di">
      <view class="day-title">
        <text class="t-title" style="font-size:28rpx;">{{ day.date }}</text>
        <text class="t-sub" style="margin-left:12rpx;">{{ day.label }}</text>
      </view>
      <view class="card lesson" v-for="(l, li) in day.lessons" :key="li" @click="go('/pages/parent/course-learning/index')">
        <view class="flex-between">
          <text class="lesson__time">{{ l.time }}</text>
          <text class="tag" :class="l.statusClass">{{ l.status }}</text>
        </view>
        <view class="lesson__name">{{ l.name }}</view>
        <view class="t-sub" style="margin-top:8rpx;">{{ l.teacher }}</view>
      </view>
    </view>

    <view class="my-course-btn">
      <view class="btn-primary" style="margin:0 24rpx;">我的课程</view>
    </view>

    <tl-tabbar role="parent" :current="2" />
  </view>
</template>

<script>
export default {
  data() {
    return {
      weekDays: ['日', '一', '二', '三', '四', '五', '六'],
      days: [
        { n: 19 }, { n: 20 }, { n: 21 }, { n: 22 },
        { n: 23, active: true, marked: true },
        { n: 24, marked: true },
        { n: 25, marked: true }
      ],
      scheduleDays: [
        {
          date: '05月23日',
          label: '今天',
          lessons: [
            {
              time: '19:00-20:30',
              status: '即将开始',
              statusClass: 'tag-green',
              name: '初中数学一对一辅导',
              teacher: '李老师'
            }
          ]
        },
        {
          date: '05月24日',
          label: '明天',
          lessons: [
            {
              time: '19:00-20:30',
              status: '待上课',
              statusClass: 'tag-blue',
              name: '高中物理一对一辅导',
              teacher: '王老师'
            }
          ]
        },
        {
          date: '05月25日',
          label: '星期六',
          lessons: [
            {
              time: '10:00-11:30',
              status: '待上课',
              statusClass: 'tag-blue',
              name: '英语口语提升课',
              teacher: '张老师'
            }
          ]
        }
      ]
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
.cal__days {
  display: flex;
  margin-top: 20rpx;
}
.cal__day {
  flex: 1;
  height: 72rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  font-size: 28rpx;
  color: #1F2A44;
  position: relative;
}
.cal__day.active {
  background: #122A54;
  color: #ffffff;
  border-radius: 18rpx;
  font-weight: 600;
}
.cal__dot {
  width: 8rpx;
  height: 8rpx;
  border-radius: 50%;
  background: #2B4ACB;
  margin-top: 4rpx;
}

.day-title {
  display: flex;
  align-items: baseline;
  padding: 8rpx 32rpx 16rpx;
}
.lesson__time {
  font-size: 26rpx;
  color: #4A5568;
  font-weight: 600;
}
.lesson__name {
  font-size: 30rpx;
  font-weight: 600;
  color: #1F2A44;
  margin-top: 14rpx;
}
.my-course-btn {
  margin-top: 12rpx;
}
</style>
