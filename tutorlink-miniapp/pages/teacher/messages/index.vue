<template>
  <view class="page">
    <tl-navbar title="消息中心" right-icon="⊕" />

    <!-- 消息分类入口 -->
    <view class="cats card" style="margin-top:24rpx;">
      <view class="cats__item" v-for="(c, i) in cats" :key="i">
        <view class="cats__icon-wrap">
          <view class="cats__icon" :style="{ background: c.bg }">{{ c.icon }}</view>
          <view class="badge-dot cats__badge" v-if="c.count">{{ c.count }}</view>
        </view>
        <text class="cats__label">{{ c.label }}</text>
      </view>
    </view>

    <!-- 消息列表 -->
    <view class="card msg" v-for="(m, i) in messages" :key="i">
      <view class="msg__icon" :style="{ background: m.bg }">{{ m.icon }}</view>
      <view class="flex-1" style="margin-left:20rpx;">
        <view class="flex-between">
          <text class="msg__title">{{ m.title }}</text>
          <text class="t-sub">{{ m.time }}</text>
        </view>
        <view class="t-sub" style="margin-top:8rpx;">{{ m.desc }}</view>
      </view>
    </view>

    <tl-tabbar role="teacher" :current="2" />
  </view>
</template>

<script>
export default {
  data() {
    return {
      cats: [
        { icon: '📢', label: '系统消息', bg: '#EAF0FF', count: 1 },
        { icon: '📋', label: '订单消息', bg: '#FFF1E8', count: 2 },
        { icon: '📗', label: '课程消息', bg: '#E6F7EF', count: 3 },
        { icon: '💬', label: '互动消息', bg: '#E8ECF5', count: 2 },
        { icon: '👥', label: '学生消息', bg: '#FDEBEC', count: 1 }
      ],
      messages: [
        { icon: '📋', bg: '#EAF0FF', title: '订单通知', desc: '有新的课程预约，请及时处理', time: '10:30' },
        { icon: '📗', bg: '#E6F7EF', title: '课程预约', desc: '张同学预约了您的课程', time: '昨天' },
        { icon: '⭐', bg: '#FFF1E8', title: '学生评价', desc: '王同学对您的课程进行了评价', time: '05-22' },
        { icon: '📢', bg: '#E8ECF5', title: '系统通知', desc: '平台规则更新提醒', time: '05-20' },
        { icon: '🎉', bg: '#FDEBEC', title: '活动通知', desc: '教师节活动即将开始', time: '05-18' }
      ]
    }
  }
}
</script>

<style scoped>
.cats {
  display: flex;
  justify-content: space-around;
}
.cats__item {
  display: flex;
  flex-direction: column;
  align-items: center;
}
.cats__icon-wrap {
  position: relative;
}
.cats__icon {
  width: 84rpx;
  height: 84rpx;
  border-radius: 22rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 38rpx;
}
.cats__badge {
  position: absolute;
  top: -10rpx;
  right: -10rpx;
}
.cats__label {
  font-size: 20rpx;
  color: #4A5568;
  margin-top: 12rpx;
}

.msg {
  display: flex;
  align-items: center;
}
.msg__icon {
  width: 80rpx;
  height: 80rpx;
  border-radius: 20rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 36rpx;
  flex-shrink: 0;
}
.msg__title {
  font-size: 29rpx;
  font-weight: 600;
  color: #1F2A44;
}
</style>
