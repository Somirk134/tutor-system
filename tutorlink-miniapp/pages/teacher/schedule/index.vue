<template>
  <view class="page">
    <tl-navbar title="课表管理" right-icon="⊕" />

    <!-- 月份 + 周历 -->
    <view class="card" style="margin-top:24rpx;">
      <view class="flex-between">
        <text class="cal__arrow">‹</text>
        <text class="cal__month">2024年5月</text>
        <text class="cal__arrow">›</text>
      </view>
      <view class="cal__week">
        <text class="cal__wd" v-for="(w, i) in weekDays" :key="i">{{ w }}</text>
      </view>
      <view class="cal__days">
        <view class="cal__day" v-for="(d, i) in days" :key="i" :class="{ active: d.active }">
          <text>{{ d.n }}</text>
        </view>
      </view>
    </view>

    <!-- 当天课程 -->
    <view class="day-title">当天课程（5月23日）</view>
    <view class="card lesson" v-for="(l, i) in lessons" :key="i">
      <view class="flex-between">
        <view class="flex-1">
          <view class="lesson__time">{{ l.time }} {{ l.name }}</view>
          <view class="t-sub" style="margin-top:8rpx;">学生：{{ l.student }}</view>
        </view>
        <text class="tag" :class="l.cls" style="margin-right:0;">{{ l.status }}</text>
      </view>
      <view class="lesson__actions" v-if="l.actions.length">
        <view
          class="lesson__btn"
          v-for="(a, j) in l.actions"
          :key="j"
          :class="{ 'lesson__btn--primary': a.primary }"
          @click="a.url && go(a.url)"
        >{{ a.text }}</view>
      </view>
    </view>

    <!-- 添加课程 -->
    <view style="padding: 8rpx 24rpx 24rpx;">
      <view class="btn-primary">＋ 添加课程</view>
    </view>

    <tl-tabbar role="teacher" :current="1" />
  </view>
</template>

<script>
export default {
  data() {
    return {
      weekDays: ['一', '二', '三', '四', '五', '六', '日'],
      days: [
        { n: 20 }, { n: 21 }, { n: 22 }, { n: 23, active: true }, { n: 24 }, { n: 25 }, { n: 26 }
      ],
      lessons: [
        {
          time: '10:00-11:30',
          name: '高一数学一对一辅导',
          student: '张同学',
          status: '待上课',
          cls: 'tag-blue',
          actions: [{ text: '调课' }, { text: '开始授课', primary: true, url: '/pages/teacher/lesson-prepare/index' }]
        },
        {
          time: '14:00-15:30',
          name: '初中数学同步提高班',
          student: '李同学',
          status: '待上课',
          cls: 'tag-blue',
          actions: [{ text: '开始授课', primary: true, url: '/pages/teacher/lesson-prepare/index' }]
        },
        {
          time: '16:00-17:30',
          name: '初中奥数培优',
          student: '陈同学',
          status: '待上课',
          cls: 'tag-blue',
          actions: []
        },
        {
          time: '19:00-20:30',
          name: '高考数学冲刺班',
          student: '袁同学',
          status: '待上课',
          cls: 'tag-blue',
          actions: []
        },
        {
          time: '19:00-20:30',
          name: '高一数学同步培优',
          student: '王同学',
          status: '已上课',
          cls: 'tag-gray',
          actions: [{ text: '课堂记录', url: '/pages/teacher/lesson-record/index' }]
        },
        {
          time: '21:00-22:00',
          name: '高一数学同步提高班',
          student: '刘同学',
          status: '已上课',
          cls: 'tag-gray',
          actions: [{ text: '课堂记录', url: '/pages/teacher/lesson-record/index' }]
        }
      ]
    }
  },
  methods: {
    go(url) {
      if (url) uni.navigateTo({ url })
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
  align-items: center;
  justify-content: center;
  font-size: 28rpx;
  color: #1F2A44;
}
.cal__day.active {
  background: #122A54;
  color: #ffffff;
  border-radius: 18rpx;
  font-weight: 600;
}

.day-title {
  font-size: 28rpx;
  font-weight: 600;
  color: #1F2A44;
  padding: 8rpx 32rpx 16rpx;
}
.lesson__time {
  font-size: 28rpx;
  font-weight: 600;
  color: #1F2A44;
}
.lesson__actions {
  display: flex;
  justify-content: flex-end;
  margin-top: 18rpx;
}
.lesson__btn {
  border: 2rpx solid #C9D3E6;
  color: #122A54;
  border-radius: 26rpx;
  font-size: 24rpx;
  padding: 6rpx 28rpx;
  margin-left: 16rpx;
}
.lesson__btn--primary {
  background: #122A54;
  border-color: #122A54;
  color: #ffffff;
}
</style>
