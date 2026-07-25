<template>
  <view class="page">
    <!-- 顶部：城市 + 品牌 + 搜索 -->
    <view class="home-top">
      <view :style="{ height: statusBarHeight + 'px' }"></view>
      <view class="home-top__bar">
        <view class="flex">
          <tl-icon name="location" :size="28" color="#ffffff" />
          <text class="home-top__loc">北京市</text>
        </view>
        <view class="home-top__brand">
          <tl-icon name="book" :size="34" color="#ffffff" />
          <text class="home-top__name">TutorLink</text>
        </view>
        <view class="home-top__caps">···</view>
      </view>
      <view class="home-top__search">
        <tl-icon name="search" :size="30" color="#8A94A6" />
        <text class="home-top__search-ph">搜索老师 / 科目 / 学校</text>
      </view>
    </view>

    <!-- Banner -->
    <view class="banner">
      <view class="banner__text">
        <view class="banner__title">为孩子找到\n合适的好老师</view>
        <view class="banner__btn">立即找老师</view>
      </view>
      <view class="banner__figure">
        <tl-icon name="blackboard" :size="88" color="rgba(255,255,255,0.85)" />
      </view>
    </view>

    <!-- 分类入口 -->
    <view class="cats">
      <view class="cats__item" v-for="(c, i) in cats" :key="i" @click="go('/pages/parent/find-teacher/index')">
        <view class="cats__icon" :style="{ background: c.bg }">
          <tl-icon :name="c.icon" :size="44" :color="c.color" />
        </view>
        <text class="cats__label">{{ c.label }}</text>
      </view>
    </view>

    <!-- 热门科目 -->
    <view class="card">
      <view class="flex-between">
        <text class="t-title">热门科目</text>
        <text class="t-sub">更多 ›</text>
      </view>
      <view class="subjects">
        <view class="subjects__item" v-for="(s, i) in subjects" :key="i">{{ s }}</view>
      </view>
    </view>

    <!-- 精选老师 -->
    <view class="card">
      <view class="flex-between">
        <text class="t-title">精选老师</text>
        <text class="t-sub">换一批</text>
      </view>
      <view class="teacher" @click="go('/pages/parent/teacher-detail/index')">
        <tl-avatar name="张老师" :size="110" />
        <view class="flex-1 teacher__info">
          <view class="flex-between">
            <view class="flex">
              <text class="teacher__name">张老师</text>
              <text class="t-star teacher__rate">★ 4.9</text>
            </view>
            <text class="t-star" style="font-size:24rpx;">5.0</text>
          </view>
          <view class="t-sub teacher__line">北京大学 · 数学</view>
          <view class="t-sub teacher__line">5年教龄 | 学生 128</view>
          <view class="flex-between teacher__bottom">
            <text class="t-price">¥150<text class="teacher__unit">/小时</text></text>
            <view class="teacher__btn">立即咨询</view>
          </view>
        </view>
      </view>
    </view>

    <tl-tabbar role="parent" :current="0" />
  </view>
</template>

<script>
export default {
  data() {
    return {
      statusBarHeight: 20,
      cats: [
        { icon: 'font', label: '小学辅导', bg: '#EAF0FF', color: '#3E6AE1' },
        { icon: 'edit', label: '初中辅导', bg: '#FFF1E8', color: '#F2622B' },
        { icon: 'book', label: '高中辅导', bg: '#FFEDEF', color: '#E5484D' },
        { icon: 'star', label: '艺术素养', bg: '#E8ECF5', color: '#122A54' },
        { icon: 'flame', label: '火爆推荐', bg: '#E6F7EF', color: '#1DB380' }
      ],
      subjects: ['语文', '数学', '英语', '物理', '化学', '生物', '政治', '更多']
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
.home-top {
  background: #122A54;
  padding-bottom: 32rpx;
  border-radius: 0 0 0 0;
}
.home-top__bar {
  height: 88rpx;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 28rpx;
}
.home-top__loc {
  color: #ffffff;
  font-size: 26rpx;
}
.home-top__brand {
  display: flex;
  align-items: center;
  position: absolute;
  left: 50%;
  transform: translateX(-50%);
}
.home-top__logo {
  font-size: 34rpx;
  margin-right: 8rpx;
}
.home-top__name {
  color: #ffffff;
  font-size: 32rpx;
  font-weight: 700;
}
.home-top__caps {
  color: rgba(255, 255, 255, 0.8);
  font-size: 30rpx;
}
.home-top__search {
  margin: 12rpx 28rpx 0;
  background: #ffffff;
  border-radius: 40rpx;
  height: 76rpx;
  display: flex;
  align-items: center;
  padding: 0 28rpx;
}
.home-top__search-icon {
  font-size: 28rpx;
  margin-right: 12rpx;
}
.home-top__search-ph {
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
  overflow: hidden;
}
.banner__title {
  color: #ffffff;
  font-size: 38rpx;
  font-weight: 700;
  line-height: 1.4;
  white-space: pre-line;
}
.banner__btn {
  margin-top: 24rpx;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  background: #F7A400;
  color: #122A54;
  font-size: 24rpx;
  font-weight: 600;
  border-radius: 32rpx;
  padding: 10rpx 28rpx;
  width: fit-content;
}
.banner__figure {
  font-size: 120rpx;
  line-height: 1;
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
  width: calc(25% - 18rpx);
  margin: 12rpx 24rpx 12rpx 0;
  height: 68rpx;
  background: #F5F7FB;
  border-radius: 14rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 26rpx;
  color: #1F2A44;
}
.subjects__item:nth-child(4n) {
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
.teacher__rate {
  font-size: 24rpx;
  margin-left: 12rpx;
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
