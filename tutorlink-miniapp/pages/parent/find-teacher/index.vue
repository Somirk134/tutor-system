<template>
  <view class="page">
    <tl-navbar title="找老师" right-icon="⊕" />

    <!-- 搜索框 -->
    <view class="search-wrap">
      <view class="search">
        <tl-icon name="search" :size="30" color="#8A94A6" />
        <text class="search__ph">搜索老师 / 科目 / 学校</text>
      </view>
    </view>

    <!-- 筛选条 -->
    <view class="filters">
      <view class="filters__item active">科目 ▾</view>
      <view class="filters__item">年级 ▾</view>
      <view class="filters__item">价格 ▾</view>
      <view class="filters__item">筛选 ⇅</view>
    </view>

    <!-- 老师列表 -->
    <view
      class="card t-card"
      v-for="(t, i) in teachers"
      :key="i"
      @click="go('/pages/parent/teacher-detail/index')"
    >
      <tl-avatar :name="t.name" :size="110" />
      <view class="flex-1 t-card__info">
        <view class="flex-between">
          <text class="t-card__name">{{ t.name }}</text>
          <view class="flex-col" style="align-items:flex-end;">
            <text class="t-star" style="font-size:24rpx;">★ {{ t.rate }}</text>
            <text class="t-card__rate2" v-if="t.rate2">{{ t.rate2 }}</text>
          </view>
        </view>
        <view class="t-sub t-card__line">{{ t.school }} · {{ t.subject }}</view>
        <view class="t-sub t-card__line">{{ t.exp }}年教龄 | 学生 {{ t.students }}</view>
        <view class="flex-between t-card__bottom">
          <view class="flex">
            <text class="tag tag-blue" v-for="(tag, j) in t.tags" :key="j">{{ tag }}</text>
          </view>
          <text class="t-price">¥{{ t.price }}<text class="t-card__unit">/小时</text></text>
        </view>
      </view>
    </view>

    <tl-tabbar role="parent" :current="1" />
  </view>
</template>

<script>
export default {
  data() {
    return {
      teachers: [
        { name: '李老师', rate: 4.9, rate2: 4.9, school: '清华大学', subject: '数学', exp: 5, students: 156, price: 150, tags: ['经验丰富', '耐心细致'] },
        { name: '王老师', rate: 5.0, rate2: 4.0, school: '北京大学', subject: '物理', exp: 6, students: 208, price: 160, tags: ['名校毕业', '重点提升'] },
        { name: '刘老师', rate: 4.9, rate2: 4.9, school: '北京师范大学', subject: '英语', exp: 4, students: 122, price: 140, tags: ['口语流利', '提分明显'] },
        { name: '陈老师', rate: 4.9, rate2: 4.9, school: '复旦大学', subject: '化学', exp: 5, students: 96, price: 150, tags: ['思路清晰', '认真负责'] }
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
.search__icon {
  font-size: 28rpx;
  margin-right: 12rpx;
}
.search__ph {
  color: #A8B2C4;
  font-size: 26rpx;
}

.filters {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 24rpx 40rpx;
}
.filters__item {
  font-size: 26rpx;
  color: #4A5568;
}
.filters__item.active {
  color: #122A54;
  font-weight: 600;
}

.t-card {
  display: flex;
}
.t-card__info {
  margin-left: 24rpx;
}
.t-card__name {
  font-size: 32rpx;
  font-weight: 600;
}
.t-card__rate2 {
  font-size: 22rpx;
  color: #2B4ACB;
  margin-top: 4rpx;
}
.t-card__line {
  margin-top: 8rpx;
}
.t-card__bottom {
  margin-top: 14rpx;
}
.t-card__unit {
  font-size: 22rpx;
  color: #8A94A6;
  font-weight: 400;
}
</style>
