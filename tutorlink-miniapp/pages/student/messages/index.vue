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
import { fetchStudentMessages } from '@/api/student.js'

export default {
  data() {
    return {
      cats: [],
      messages: []
    }
  },
  onShow() {
    this.loadData()
  },
  methods: {
    async loadData() {
      try {
        const data = await fetchStudentMessages()
        this.cats = (data.cats || []).map(c => ({ ...c, bg: '#EAF0FF', color: '#2B4ACB' }))
        this.messages = (data.messages || []).map(m => ({ ...m, bg: '#EAF0FF', color: '#2B4ACB' }))
      } catch (e) {
        // 未登录等异常由请求层统一处理
      }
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
  color: #2B4ACB;
  padding: 20rpx 0 40rpx;
}
</style>
