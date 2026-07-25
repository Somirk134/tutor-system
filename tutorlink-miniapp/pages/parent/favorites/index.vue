<template>
  <view class="page-no-tab">
    <tl-navbar title="我的收藏" right-icon="⊕" />

    <!-- 标题 + 分类页签 -->
    <view class="head">
      <view class="t-title" style="font-size:34rpx;">我的收藏</view>
      <view class="tabs">
        <view
          class="tabs__item"
          v-for="(t, i) in tabs"
          :key="i"
          :class="{ active: current === i }"
          @click="current = i"
        >{{ t }}</view>
      </view>
    </view>

    <!-- 收藏老师列表 -->
    <view class="card fav" v-for="(t, i) in teachers" :key="i" @click="go('/pages/parent/teacher-detail/index')">
      <tl-avatar :name="t.name" :size="104" />
      <view class="flex-1" style="margin-left:22rpx;">
        <view class="flex-between">
          <text class="t-title" style="font-size:30rpx;">{{ t.name }}</text>
          <view class="flex-col" style="align-items:flex-end;">
            <text class="t-star" style="font-size:24rpx;">★ {{ t.rate }}</text>
            <text class="fav__rate2">🔵 {{ t.rate2 }}</text>
          </view>
        </view>
        <view class="t-sub" style="margin-top:8rpx;">{{ t.school }} · {{ t.subject }}</view>
        <view class="flex-between" style="margin-top:8rpx;">
          <text class="t-sub">{{ t.exp }}年教龄 | 学生 {{ t.students }}</text>
          <text class="t-price">¥{{ t.price }}/小时</text>
        </view>
      </view>
    </view>

    <view class="empty-tip">没有更多了</view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      current: 0,
      tabs: ['老师', '课程', '资料'],
      teachers: [
        { name: '李老师', rate: 4.9, rate2: 4.9, school: '清华大学', subject: '数学', exp: 5, students: 156, price: 150 },
        { name: '王老师', rate: 5.0, rate2: 4.0, school: '北京大学', subject: '物理', exp: 6, students: 208, price: 160 },
        { name: '张老师', rate: 4.8, rate2: 4.9, school: '北京师范大学', subject: '英语', exp: 4, students: 122, price: 140 }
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
.head {
  background: #ffffff;
  padding: 28rpx 32rpx 0;
  margin-bottom: 24rpx;
}
.tabs {
  display: flex;
  margin-top: 24rpx;
}
.tabs__item {
  font-size: 28rpx;
  color: #8A94A6;
  margin-right: 56rpx;
  padding-bottom: 18rpx;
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
  bottom: 0;
  width: 44rpx;
  height: 6rpx;
  border-radius: 3rpx;
  background: #122A54;
}

.fav {
  display: flex;
}
.fav__rate2 {
  font-size: 22rpx;
  color: #3E6AE1;
  margin-top: 4rpx;
}
.empty-tip {
  text-align: center;
  color: #A8B2C4;
  font-size: 24rpx;
  padding: 40rpx 0;
}
</style>
