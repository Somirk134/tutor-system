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
      <view class="flex">
        <tl-avatar :name="c.name" :size="100" :round="false" />
        <view class="flex-1" style="margin-left:20rpx;">
          <view class="flex-between">
            <text class="t-title" style="font-size:29rpx;">{{ c.name }}</text>
            <text class="tag" :class="c.statusCls" style="margin-right:0;">{{ c.status }}</text>
          </view>
          <view class="t-price" style="margin-top:8rpx;font-size:28rpx;">¥{{ c.price }}/小时</view>
          <view class="t-sub" style="margin-top:8rpx;">浏览：{{ c.views }} 报名：{{ c.count }}</view>
        </view>
      </view>
      <view class="course__actions">
        <view class="course__btn" v-for="(a, j) in c.actions" :key="j">{{ a }}</view>
      </view>
    </view>

    <!-- 发布新课程 -->
    <view style="padding: 8rpx 24rpx 24rpx;">
      <view class="btn-primary" @click="go('/pages/teacher/course-publish/index')">＋ 发布新课程</view>
    </view>

    <tl-tabbar role="teacher" :current="1" />
  </view>
</template>

<script>
export default {
  data() {
    return {
      current: 0,
      tabs: ['全部(5)', '上架中(4)', '已下架(1)', '审核中(0)'],
      courses: [
        { name: '高一数学一对一辅导', price: 150, views: 256, count: 32, status: '已上架', statusCls: 'tag-green', actions: ['编辑', '下架', '数据'] },
        { name: '初中数学同步提高班', price: 120, views: 180, count: 21, status: '已上架', statusCls: 'tag-green', actions: ['编辑', '下架', '数据'] },
        { name: '高考数学冲刺班', price: 200, views: 321, count: 45, status: '已上架', statusCls: 'tag-green', actions: ['编辑', '下架', '数据'] },
        { name: '初中奥数培优', price: 160, views: 126, count: 12, status: '已下架', statusCls: 'tag-gray', actions: ['编辑', '上架', '删除'] }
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
.tabs {
  display: flex;
  background: #ffffff;
  padding: 24rpx 32rpx 18rpx;
}
.tabs__item {
  font-size: 26rpx;
  color: #8A94A6;
  margin-right: 44rpx;
  padding-bottom: 12rpx;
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
  width: 40rpx;
  height: 6rpx;
  border-radius: 3rpx;
  background: #122A54;
}

.course {
  margin-top: 24rpx;
}
.course:first-of-type {
  margin-top: 24rpx;
}
.course__actions {
  display: flex;
  justify-content: flex-end;
  margin-top: 20rpx;
}
.course__btn {
  border: 2rpx solid #C9D3E6;
  color: #122A54;
  border-radius: 28rpx;
  font-size: 24rpx;
  padding: 8rpx 26rpx;
  margin-left: 16rpx;
}
</style>
