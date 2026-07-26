<template>
  <view class="page">
    <tl-navbar title="我的课程" right-icon="⊕" />

    <!-- 状态页签 -->
    <view class="tabs">
      <view
        class="tabs__item"
        v-for="(t, i) in tabs"
        :key="i"
        :class="{ active: current === i }"
        @click="current = i"
      >{{ t }}</view>
    </view>

    <!-- 课程列表 -->
    <view class="card course" v-for="(c, i) in courses" :key="i">
      <view class="flex-between">
        <text class="t-title" style="font-size:30rpx;">{{ c.name }}</text>
        <text class="course__status" :style="{ color: c.statusColor }">{{ c.status }}</text>
      </view>
      <view class="flex" style="margin-top:20rpx;">
        <tl-avatar :name="c.teacher" :size="72" />
        <view class="flex-1" style="margin-left:18rpx;">
          <view class="course__teacher">{{ c.teacher }} · {{ c.subject }}</view>
          <view class="t-sub flex" style="margin-top:6rpx;">
            <tl-icon name="clock" :size="24" color="#8A94A6" style="margin-right:8rpx;" />
            <text>{{ c.time }}</text>
          </view>
        </view>
      </view>
      <view class="flex-between course__foot">
        <text class="t-sub">{{ c.place }}</text>
        <view class="course__btn" :class="{ gray: c.done }" @click="go(c.url)">{{ c.action }}</view>
      </view>
    </view>

    <tl-tabbar role="student" :current="2" />
  </view>
</template>

<script>
export default {
  data() {
    return {
      tabs: ['全部', '待上课', '上课中', '已完成', '已取消'],
      current: 0,
      courses: [
        {
          name: '高中数学一对一辅导',
          teacher: '王老师',
          subject: '数学',
          time: '今天 14:00-15:00',
          place: '线上授课',
          status: '待上课',
          statusColor: '#2B4ACB',
          action: '进入课程',
          url: '/pages/student/lesson-space/index'
        },
        {
          name: '初中英语一对一辅导',
          teacher: '李老师',
          subject: '英语',
          time: '5月24日 16:00-17:00',
          place: '线上授课',
          status: '上课中',
          statusColor: '#1DB380',
          action: '继续上课',
          url: '/pages/student/lesson-space/index'
        },
        {
          name: '高考物理冲刺班',
          teacher: '张老师',
          subject: '物理',
          time: '5月18日 10:00-11:00',
          place: '线下 · 海淀校区',
          status: '已完成',
          statusColor: '#8A94A6',
          action: '查看记录',
          url: '/pages/student/lesson-space/index?state=finished',
          done: true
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
.tabs {
  display: flex;
  background: #ffffff;
  padding: 0 12rpx;
}
.tabs__item {
  flex: 1;
  text-align: center;
  font-size: 27rpx;
  color: #8A94A6;
  padding: 24rpx 0;
  position: relative;
}
.tabs__item.active {
  color: #122A54;
  font-weight: 600;
}
.tabs__item.active::after {
  content: '';
  position: absolute;
  left: 50%;
  transform: translateX(-50%);
  bottom: 8rpx;
  width: 44rpx;
  height: 6rpx;
  background: #122A54;
  border-radius: 4rpx;
}

.course__status {
  font-size: 25rpx;
  font-weight: 600;
}
.course__teacher {
  font-size: 27rpx;
  font-weight: 600;
  color: #1F2A44;
}
.course__foot {
  margin-top: 22rpx;
  padding-top: 20rpx;
  border-top: 2rpx solid #F5F7FB;
}
.course__btn {
  background: #122A54;
  color: #ffffff;
  font-size: 24rpx;
  border-radius: 30rpx;
  padding: 10rpx 32rpx;
}
.course__btn.gray {
  background: #F0F2F7;
  color: #4A5568;
}
</style>
