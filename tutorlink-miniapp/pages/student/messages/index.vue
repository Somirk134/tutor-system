<template>
  <view class="page">
    <tl-navbar title="消息中心" right-icon="⊕" />

    <!-- 消息分类入口 -->
    <view class="cats card" style="margin-top:24rpx;">
      <view class="cats__item" v-for="(c, i) in cats" :key="i">
        <view class="cats__icon-wrap">
          <view class="cats__icon" :style="{ background: c.bg }">
            <tl-icon :name="c.icon" :size="42" :color="c.color" />
          </view>
          <view class="badge-dot cats__badge" v-if="c.count">{{ c.count }}</view>
        </view>
        <text class="cats__label">{{ c.label }}</text>
      </view>
    </view>

    <!-- 消息列表 -->
    <view class="card msg" v-for="(m, i) in messages" :key="i">
      <view class="msg__icon" :style="{ background: m.bg }">
        <tl-icon :name="m.icon" :size="36" :color="m.color" />
      </view>
      <view class="flex-1" style="margin-left:20rpx;">
        <view class="flex-between">
          <text class="msg__title">{{ m.title }}</text>
          <text class="t-sub">{{ m.time }}</text>
        </view>
        <view class="t-sub" style="margin-top:8rpx;">{{ m.desc }}</view>
      </view>
    </view>

    <view class="more">查看全部消息 ›</view>

    <tl-tabbar role="student" :current="3" />
  </view>
</template>

<script>
export default {
  data() {
    return {
      cats: [
        { icon: 'horn', color: '#3E6AE1', label: '系统消息', bg: '#EAF0FF', count: 2 },
        { icon: 'book', color: '#1DB380', label: '课程消息', bg: '#E6F7EF', count: 3 },
        { icon: 'chat', color: '#F2622B', label: '互动消息', bg: '#FFF1E8', count: 1 },
        { icon: 'bell', color: '#122A54', label: '通知消息', bg: '#E8ECF5', count: 0 }
      ],
      messages: [
        { icon: 'book', color: '#1DB380', bg: '#E6F7EF', title: '课程提醒', desc: '您的数学课将于今天14:00开始', time: '13:30' },
        { icon: 'edit', color: '#3E6AE1', bg: '#EAF0FF', title: '作业提醒', desc: '王老师布置了新的课后作业', time: '昨天' },
        { icon: 'horn', color: '#122A54', bg: '#E8ECF5', title: '系统通知', desc: '您的课程预约已确认', time: '05-20' },
        { icon: 'chat', color: '#F2622B', bg: '#FFF1E8', title: '互动消息', desc: '王老师回复了您的提问', time: '05-18' },
        { icon: 'gift', color: '#E5484D', bg: '#FDEBEC', title: '优惠活动', desc: '暑期课程限时优惠开始啦', time: '05-16' }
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
  width: 92rpx;
  height: 92rpx;
  border-radius: 24rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}
.cats__badge {
  position: absolute;
  top: -10rpx;
  right: -10rpx;
}
.cats__label {
  font-size: 22rpx;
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
  flex-shrink: 0;
}
.msg__title {
  font-size: 29rpx;
  font-weight: 600;
  color: #1F2A44;
}

.more {
  text-align: center;
  font-size: 26rpx;
  color: #3E6AE1;
  padding: 20rpx 0 40rpx;
}
</style>
