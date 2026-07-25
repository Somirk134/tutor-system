<template>
  <view class="page-no-tab">
    <tl-navbar title="课程学习" right-icon="⊕" />

    <!-- 当前课程 -->
    <view class="card" style="margin-top:24rpx;">
      <view class="t-sub">当前课程</view>
      <view class="flex" style="margin-top:20rpx;">
        <tl-avatar name="李老师" :size="88" />
        <view style="margin-left:20rpx;">
          <view class="t-title" style="font-size:30rpx;">初中数学一对一辅导</view>
          <view class="t-sub" style="margin-top:6rpx;">李老师</view>
        </view>
      </view>
      <view class="divider"></view>
      <view class="row">
        <text class="row__label">上课时间</text>
        <text class="row__value">19:00-20:30</text>
      </view>
      <view class="row">
        <text class="row__label">课堂状态</text>
        <view class="flex">
          <text class="tag tag-green">进行中</text>
          <text class="row__value" style="color:#2B4ACB;font-weight:600;">00:35:28</text>
        </view>
      </view>
    </view>

    <!-- 课堂功能入口 -->
    <view class="card">
      <view class="tools">
        <view class="tools__item" v-for="(t, i) in tools" :key="i">
          <view class="tools__icon">
            <tl-icon :name="t.icon" :size="40" color="#3E6AE1" />
          </view>
          <text class="tools__label">{{ t.label }}</text>
        </view>
      </view>
    </view>

    <!-- 课程大纲 -->
    <view class="card">
      <view class="flex-between">
        <text class="t-title">课程大纲</text>
        <text class="t-sub">共12课时</text>
      </view>
      <view class="outline">
        <view class="outline__row" v-for="(o, i) in outline" :key="i">
          <view class="flex">
            <text class="outline__no">第{{ i + 1 }}节</text>
            <text class="outline__name">{{ o.name }}</text>
          </view>
          <text class="tag" :class="o.cls">{{ o.status }}</text>
        </view>
      </view>
    </view>

    <!-- 进入教室 -->
    <view class="enter">
      <view class="enter__btn">进入教室</view>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      tools: [
        { icon: 'file-text', label: '课堂资料' },
        { icon: 'edit', label: '课堂笔记' },
        { icon: 'list', label: '课后作业' },
        { icon: 'chat', label: '课程反馈' }
      ],
      outline: [
        { name: '一次函数与方程', status: '已完成', cls: 'tag-green' },
        { name: '三角形的性质', status: '已完成', cls: 'tag-green' },
        { name: '二次函数', status: '进行中', cls: 'tag-orange' },
        { name: '统计与概率', status: '未开始', cls: 'tag-gray' }
      ]
    }
  }
}
</script>

<style scoped>
.row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 22rpx;
}
.row__label {
  font-size: 26rpx;
  color: #8A94A6;
}
.row__value {
  font-size: 26rpx;
  color: #1F2A44;
}

.tools {
  display: flex;
  justify-content: space-between;
  padding: 8rpx 12rpx;
}
.tools__item {
  display: flex;
  flex-direction: column;
  align-items: center;
}
.tools__icon {
  width: 88rpx;
  height: 88rpx;
  background: #EAF0FF;
  border-radius: 24rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 40rpx;
}
.tools__label {
  font-size: 22rpx;
  color: #4A5568;
  margin-top: 12rpx;
}

.outline {
  margin-top: 12rpx;
}
.outline__row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 24rpx 0;
  border-bottom: 2rpx solid #F5F7FB;
}
.outline__row:last-child {
  border-bottom: none;
}
.outline__no {
  font-size: 24rpx;
  color: #8A94A6;
  margin-right: 20rpx;
}
.outline__name {
  font-size: 28rpx;
  color: #1F2A44;
}

.enter {
  display: flex;
  justify-content: center;
  margin-top: 20rpx;
}
.enter__btn {
  background: #122A54;
  color: #ffffff;
  border-radius: 44rpx;
  padding: 22rpx 90rpx;
  font-size: 30rpx;
  font-weight: 600;
}
</style>
