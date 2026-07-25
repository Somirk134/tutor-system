<template>
  <view class="page">
    <tl-navbar title="消息中心" right-icon="⊕" />

    <!-- 消息分类入口 -->
    <view class="cats card" style="margin-top:24rpx;">
      <view class="cats__item" v-for="(c, i) in cats" :key="i">
        <view class="cats__icon-wrap">
          <view class="cats__icon" :style="{ background: c.bg }">
            <tl-icon :name="c.icon" :size="44" :color="c.color" />
          </view>
          <view class="badge-dot cats__badge" v-if="c.count">{{ c.count }}</view>
        </view>
        <text class="cats__label">{{ c.label }}</text>
      </view>
    </view>

    <!-- 消息列表 -->
    <view class="card msg" v-for="(m, i) in messages" :key="i">
      <view class="msg__icon" :style="{ background: m.bg }">
        <tl-icon :name="m.icon" :size="38" :color="m.color" />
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

    <tl-tabbar role="parent" :current="3" />
  </view>
</template>

<script>
export default {
  data() {
    return {
      cats: [
        { icon: 'horn', label: '系统消息', bg: '#EAF0FF', color: '#3E6AE1', count: 2 },
        { icon: 'list', label: '订单消息', bg: '#FFF1E8', color: '#F2622B', count: 1 },
        { icon: 'book', label: '课程消息', bg: '#E6F7EF', color: '#1DB380', count: 3 },
        { icon: 'chat', label: '互动消息', bg: '#E8ECF5', color: '#122A54', count: 1 }
      ],
      messages: [
        { icon: 'book', bg: '#E6F7EF', color: '#1DB380', title: '课程提醒', desc: '您有一节课程即将开始', time: '18:30' },
        { icon: 'list', bg: '#EAF0FF', color: '#3E6AE1', title: '作业提醒', desc: '李老师布置了新的作业', time: '昨天' },
        { icon: 'horn', bg: '#E8ECF5', color: '#122A54', title: '系统通知', desc: '您的订单已支付成功', time: '05-20' },
        { icon: 'chat', bg: '#FFF1E8', color: '#F2622B', title: '互动消息', desc: '李老师回复了您的问题', time: '05-18' },
        { icon: 'gift', bg: '#FDEBEC', color: '#E5484D', title: '优惠活动', desc: '限时优惠活动开始啦', time: '05-16' }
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
  font-size: 42rpx;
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
  font-size: 36rpx;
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
