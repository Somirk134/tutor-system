<template>
  <view class="tl-tabbar">
    <view
      v-for="(item, i) in items"
      :key="i"
      class="tl-tabbar__item"
      :class="{ active: current === i }"
      @click="onTap(item, i)"
    >
      <tl-icon :name="item.icon" :size="44" :color="current === i ? '#122A54' : '#8A94A6'" />
      <text class="tl-tabbar__label">{{ item.label }}</text>
    </view>
    <view class="safe-bottom"></view>
  </view>
</template>

<script>
// 三端底部导航配置
const TABS = {
  parent: [
    { icon: 'home', label: '首页', url: '/pages/parent/home/index' },
    { icon: 'users', label: '找老师', url: '/pages/parent/find-teacher/index' },
    { icon: 'calendar', label: '课程', url: '/pages/parent/schedule/index' },
    { icon: 'bell', label: '消息', url: '/pages/parent/messages/index' },
    { icon: 'user', label: '我的', url: '/pages/parent/profile/index' }
  ],
  teacher: [
    { icon: 'home', label: '首页', url: '/pages/teacher/home/index' },
    { icon: 'book-open', label: '课程', url: '/pages/teacher/courses/index' },
    { icon: 'bell', label: '消息', url: '/pages/teacher/messages/index' },
    { icon: 'user', label: '我的', url: '/pages/teacher/profile/index' }
  ],
  student: [
    { icon: 'home', label: '首页', url: '/pages/student/home/index' },
    { icon: 'book-open', label: '学习', url: '/pages/student/study-center/index' },
    { icon: 'calendar', label: '课程', url: '/pages/student/courses/index' },
    { icon: 'bell', label: '消息', url: '/pages/student/messages/index' },
    { icon: 'user', label: '我的', url: '/pages/student/profile/index' }
  ]
}

export default {
  name: 'tl-tabbar',
  props: {
    role: { type: String, default: 'parent' },
    current: { type: Number, default: 0 }
  },
  computed: {
    items() {
      return TABS[this.role] || TABS.parent
    }
  },
  methods: {
    onTap(item, i) {
      if (i === this.current) return
      uni.redirectTo({ url: item.url })
    }
  }
}
</script>

<style scoped>
.tl-tabbar {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  background: #ffffff;
  border-top: 2rpx solid #F0F2F7;
  display: flex;
  flex-wrap: wrap;
  z-index: 99;
}
.tl-tabbar__item {
  flex: 1;
  height: 108rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #8A94A6;
}
.tl-tabbar__item.active {
  color: #122A54;
  font-weight: 600;
}
.tl-tabbar__label {
  font-size: 20rpx;
  margin-top: 4rpx;
}
.safe-bottom {
  width: 100%;
}
</style>
