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
        @click="onTab(i)"
      >{{ t }}</view>
    </view>

    <!-- 课程列表 -->
    <view class="card course" v-for="(c, i) in courses" :key="i">
      <view class="flex">
        <image v-if="c.cover" class="course__cover" :src="c.cover" mode="aspectFill" />
        <tl-avatar v-else :name="c.name" :size="100" :round="false" />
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
        <view class="course__btn" v-for="(a, j) in c.actions" :key="j" @click="onAction(c, a)">{{ a }}</view>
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
import { fetchTeacherCourses, changeTeacherCourseStatus } from '@/api/teacher.js'

export default {
  data() {
    return {
      current: 0,
      statusList: ['全部', '上架中', '已下架', '审核中'],
      tabs: ['全部(0)', '上架中(0)', '已下架(0)', '审核中(0)'],
      courses: []
    }
  },
  onShow() {
    this.loadData()
  },
  methods: {
    async loadData() {
      try {
        const data = await fetchTeacherCourses(this.statusList[this.current])
        this.tabs = data.tabs || this.tabs
        this.courses = data.list || []
      } catch (e) {
        // 请求层已统一提示
      }
    },
    onTab(i) {
      this.current = i
      this.loadData()
    },
    async onAction(c, a) {
      if (a === '上架' || a === '下架') {
        try {
          await changeTeacherCourseStatus(c.id, a)
          uni.showToast({ title: '已' + a, icon: 'success' })
          this.loadData()
        } catch (e) {
          // 请求层已统一提示
        }
      } else if (a === '数据') {
        this.go('/pages/teacher/course-data/index')
      } else {
        uni.showToast({ title: '功能演示', icon: 'none' })
      }
    },
    go(url) {
      uni.navigateTo({ url })
    }
  }
}
</script>

<style scoped>
.course__cover {
  width: 100rpx;
  height: 100rpx;
  border-radius: 24rpx;
  flex-shrink: 0;
}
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
