<template>
  <view class="page">
    <tl-navbar title="学生管理" right-icon="⊕" />

    <!-- 搜索 -->
    <view class="search-wrap">
      <view class="search">
        <tl-icon name="search" :size="30" color="#8A94A6" style="margin-right:12rpx;" />
        <text class="search__ph">搜索学生姓名</text>
      </view>
    </view>

    <!-- 统计 -->
    <view class="card stat">
      <view class="stat__item">
        <text class="t-sub">学生总数</text>
        <text class="stat__num">128</text>
      </view>
      <view class="stat__item">
        <text class="t-sub">本月新增</text>
        <text class="stat__num" style="color:#E5484D;">12</text>
      </view>
    </view>

    <!-- 页签 -->
    <view class="tabs">
      <view
        class="tabs__item"
        v-for="(t, i) in tabs"
        :key="i"
        :class="{ active: current === i }"
        @click="current = i"
      >{{ t }}</view>
    </view>

    <!-- 学生列表 -->
    <view class="card stu" v-for="(s, i) in students" :key="i">
      <tl-avatar :name="s.name" :size="96" />
      <view class="flex-1" style="margin-left:20rpx;">
        <view class="flex-between">
          <text class="t-title" style="font-size:29rpx;">{{ s.name }}</text>
          <text class="tag" :class="s.cls" style="margin-right:0;">{{ s.status }}</text>
        </view>
        <view class="t-sub" style="margin-top:8rpx;">{{ s.grade }} · {{ s.subject }}</view>
        <view class="t-sub" style="margin-top:8rpx;">最近上课：{{ s.last }}</view>
      </view>
    </view>

    <!-- 批量管理 -->
    <view style="padding: 8rpx 24rpx 24rpx;">
      <view class="btn-primary">＋ 批量管理</view>
    </view>

    <tl-tabbar role="teacher" :current="3" />
  </view>
</template>

<script>
export default {
  data() {
    return {
      current: 1,
      tabs: ['全部学生', '正在辅导', '已完成'],
      students: [
        { name: '张同学', grade: '高一', subject: '数学', last: '05-23', status: '辅导中', cls: 'tag-green' },
        { name: '李同学', grade: '初二', subject: '数学', last: '05-23', status: '辅导中', cls: 'tag-green' },
        { name: '王同学', grade: '高三', subject: '数学', last: '05-22', status: '辅导中', cls: 'tag-green' },
        { name: '陈同学', grade: '初三', subject: '数学', last: '05-21', status: '辅导中', cls: 'tag-green' },
        { name: '陈同学', grade: '高二', subject: '数学', last: '05-21', status: '辅导中', cls: 'tag-green' },
        { name: '刘同学', grade: '高一', subject: '数学', last: '05-21', status: '已完成', cls: 'tag-gray' }
      ]
    }
  }
}
</script>

<style scoped>
.search-wrap {
  background: #122A54;
  padding: 8rpx 28rpx 28rpx;
}
.search {
  background: #ffffff;
  border-radius: 40rpx;
  height: 76rpx;
  display: flex;
  align-items: center;
  padding: 0 28rpx;
}
.search__ph {
  color: #A8B2C4;
  font-size: 26rpx;
}

.stat {
  display: flex;
  margin-top: 24rpx;
}
.stat__item {
  flex: 1;
  display: flex;
  flex-direction: column;
}
.stat__num {
  font-size: 48rpx;
  font-weight: 700;
  color: #122A54;
  margin-top: 10rpx;
}

.tabs {
  display: flex;
  padding: 0 32rpx 16rpx;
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

.stu {
  display: flex;
  align-items: center;
}
</style>
