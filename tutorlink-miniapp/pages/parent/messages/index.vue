<template>
  <view class="page">
    <tl-navbar title="消息中心" :show-back="false" />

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

    <!-- 未读统计 + 全部已读 -->
    <view class="msg-bar" v-if="unread > 0">
      <text class="t-sub">{{ unread }} 条未读</text>
      <text class="msg-bar__btn" @click="readAll">全部已读</text>
    </view>

    <!-- 消息列表 -->
    <view class="card msg" v-for="(m, i) in messages" :key="i" @click="onRead(m)">
      <view class="msg__icon" :style="{ background: m.bg }">
        <tl-icon :name="m.icon" :size="38" :color="m.color" />
      </view>
      <view class="flex-1" style="margin-left:20rpx;">
        <view class="flex-between">
          <view class="msg__title-wrap">
            <view class="msg__dot" v-if="m.unread"></view>
            <text class="msg__title">{{ m.title }}</text>
          </view>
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
import { fetchParentMessages, readParentMessages } from '@/api/parent.js'

export default {
  data() {
    return {
      cats: [],
      messages: [],
      unread: 0
    }
  },
  onShow() {
    this.loadData()
  },
  methods: {
    async loadData() {
      try {
        const data = await fetchParentMessages()
        // 后端不返回颜色，前端补齐固定的图标底色
        this.cats = (data.cats || []).map(c => ({ ...c, bg: '#EAF0FF', color: '#2B4ACB' }))
        this.messages = (data.messages || []).map(m => ({ ...m, bg: '#EAF0FF', color: '#2B4ACB' }))
        this.unread = Number(data.unread || 0)
      } catch (e) {
        // 请求层已统一提示
      }
    },
    // 点击未读消息标记已读
    async onRead(m) {
      if (!m.unread) return
      try {
        await readParentMessages(m.id)
        this.loadData()
      } catch (e) {}
    },
    // 全部标记已读
    async readAll() {
      try {
        await readParentMessages()
        this.loadData()
      } catch (e) {}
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
.msg-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20rpx 32rpx 0;
}
.msg-bar__btn {
  font-size: 24rpx;
  color: #2B4ACB;
}
.msg__title-wrap {
  display: flex;
  align-items: center;
}
.msg__dot {
  width: 14rpx;
  height: 14rpx;
  border-radius: 50%;
  background: #E5484D;
  margin-right: 10rpx;
  flex-shrink: 0;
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
  color: #2B4ACB;
  padding: 20rpx 0 40rpx;
}
</style>
