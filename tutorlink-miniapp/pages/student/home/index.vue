<template>
  <view class="page">
    <!-- 顶部：城市 + 品牌 + 搜索 -->
    <view class="top">
      <view :style="{ height: statusBarHeight + 'px' }"></view>
      <view class="top__bar">
        <text class="top__loc">◎ 北京市</text>
        <view class="top__brand">
          <text style="font-size:32rpx;margin-right:8rpx;">📘</text>
          <text class="top__name">TutorLink</text>
        </view>
        <text class="top__caps">···⊕</text>
      </view>
      <view class="top__search">
        <text style="font-size:28rpx;margin-right:12rpx;">🔍</text>
        <text class="top__search-ph">搜索老师 / 课程 / 科目</text>
      </view>
    </view>

    <!-- Banner -->
    <view class="banner">
      <view>
        <view class="banner__title">名师一对一辅导</view>
        <view class="banner__sub">个性化教学 快速提分</view>
        <view class="banner__btn">去预约</view>
      </view>
      <view class="banner__figure">👨‍🎓</view>
    </view>

    <!-- 功能入口 -->
    <view class="cats">
      <view class="cats__item" v-for="(c, i) in cats" :key="i" @click="c.url && go(c.url)">
        <view class="cats__icon" :style="{ background: c.bg }">{{ c.icon }}</view>
        <text class="cats__label">{{ c.label }}</text>
      </view>
    </view>

    <!-- 热门科目 -->
    <view class="card">
      <view class="flex-between">
        <text class="t-title">热门科目</text>
        <text class="t-sub">全部 ›</text>
      </view>
      <view class="subjects">
        <view class="subjects__item" v-for="(s, i) in subjects" :key="i">{{ s }}</view>
      </view>
    </view>

    <!-- 推荐老师 -->
    <view class="card">
      <view class="flex-between">
        <text class="t-title">推荐老师</text>
        <text class="t-sub" @click="go('/pages/student/find-teacher/index')">更多 ›</text>
      </view>
      <view class="teacher" @click="go('/pages/student/teacher-detail/index')">
        <tl-avatar name="张老师" :size="110" />
        <view class="flex-1 teacher__info">
          <view class="flex-between">
            <text class="teacher__name">张老师</text>
            <text class="t-star" style="font-size:24rpx;">★ 4.9</text>
          </view>
          <view class="t-sub teacher__line">北京大学 · 数学</view>
          <view class="t-sub teacher__line">5年教龄 | 学生 128</view>
          <view class="flex-between teacher__bottom">
            <text class="t-price">¥150<text class="teacher__unit">/小时</text></text>
            <view class="teacher__btn">去预约</view>
          </view>
        </view>
      </view>
    </view>

    <tl-tabbar role="student" :current="0" />
  </view>
</template>

<script>
export default {
  data() {
    return {
      statusBarHeight: 20,
      cats: [
        { icon: '👥', label: '找老师', bg: '#EAF0FF', url: '/pages/student/find-teacher/index' },
        { icon: '📖', label: '选课程', bg: '#E8ECF5', url: '/pages/student/courses/index' },
        { icon: '📅', label: '约上课', bg: '#FFF1E8', url: '/pages/student/booking/index' },
        { icon: '📝', label: '错题库', bg: '#E6F7EF', url: '/pages/student/mistakes/index' },
        { icon: '💡', label: '提问答疑', bg: '#FDEBEC', url: '/pages/student/practice/index' }
      ],
      subjects: ['语文', '数学', '英语', '物理', '化学', '生物', '政治', '历史', '地理', '编程', '更多']
    }
  },
  created() {
    this.statusBarHeight = uni.getSystemInfoSync().statusBarHeight || 20
  },
  methods: {
    go(url) {
      uni.navigateTo({ url })
    }
  }
}
</script>

<style scoped>
.top {
  background: #122A54;
  padding-bottom: 32rpx;
}
.top__bar {
  height: 88rpx;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 28rpx;
  position: relative;
}
.top__loc {
  color: #ffffff;
  font-size: 26rpx;
}
.top__brand {
  display: flex;
  align-items: center;
  position: absolute;
  left: 50%;
  transform: translateX(-50%);
}
.top__name {
  color: #ffffff;
  font-size: 32rpx;
  font-weight: 700;
}
.top__caps {
  color: rgba(255, 255, 255, 0.85);
  font-size: 26rpx;
}
.top__search {
  margin: 12rpx 28rpx 0;
  background: #ffffff;
  border-radius: 40rpx;
  height: 76rpx;
  display: flex;
  align-items: center;
  padding: 0 28rpx;
}
.top__search-ph {
  color: #A8B2C4;
  font-size: 26rpx;
}

.banner {
  margin: 24rpx;
  background: linear-gradient(120deg, #16345F 0%, #2B4ACB 100%);
  border-radius: 24rpx;
  padding: 36rpx 32rpx;
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.banner__title {
  color: #ffffff;
  font-size: 40rpx;
  font-weight: 700;
}
.banner__sub {
  color: rgba(255, 255, 255, 0.8);
  font-size: 26rpx;
  margin-top: 12rpx;
}
.banner__btn {
  margin-top: 22rpx;
  display: inline-flex;
  background: #F7A400;
  color: #122A54;
  font-size: 22rpx;
  font-weight: 600;
  border-radius: 26rpx;
  padding: 8rpx 24rpx;
  width: fit-content;
}
.banner__figure {
  font-size: 120rpx;
}

.cats {
  display: flex;
  justify-content: space-between;
  padding: 8rpx 32rpx 28rpx;
}
.cats__item {
  display: flex;
  flex-direction: column;
  align-items: center;
}
.cats__icon {
  width: 92rpx;
  height: 92rpx;
  border-radius: 28rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 44rpx;
}
.cats__label {
  font-size: 22rpx;
  color: #4A5568;
  margin-top: 12rpx;
}

.subjects {
  display: flex;
  flex-wrap: wrap;
  margin-top: 20rpx;
}
.subjects__item {
  width: calc(20% - 16rpx);
  margin: 12rpx 20rpx 12rpx 0;
  height: 64rpx;
  background: #F5F7FB;
  border-radius: 14rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24rpx;
  color: #1F2A44;
}
.subjects__item:nth-child(5n) {
  margin-right: 0;
}

.teacher {
  display: flex;
  margin-top: 24rpx;
}
.teacher__info {
  margin-left: 24rpx;
}
.teacher__name {
  font-size: 32rpx;
  font-weight: 600;
}
.teacher__line {
  margin-top: 8rpx;
}
.teacher__bottom {
  margin-top: 12rpx;
}
.teacher__unit {
  font-size: 22rpx;
  color: #8A94A6;
  font-weight: 400;
}
.teacher__btn {
  background: #2B4ACB;
  color: #ffffff;
  font-size: 24rpx;
  border-radius: 30rpx;
  padding: 10rpx 28rpx;
}
</style>
