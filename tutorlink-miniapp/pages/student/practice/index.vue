<template>
  <view class="page-no-tab">
    <tl-navbar title="题库练习" right-icon="⊕" />

    <!-- 选择科目 -->
    <view class="card" style="margin-top:24rpx;">
      <view class="t-title">选择科目</view>
      <view class="subjects">
        <view class="subjects__item" v-for="(s, i) in subjects" :key="i">
          <view class="subjects__icon" :style="{ background: s.bg }">
            <tl-icon :name="s.icon" :size="40" :color="s.color" />
          </view>
          <text class="subjects__label">{{ s.label }}</text>
        </view>
      </view>
    </view>

    <!-- 推荐练习 -->
    <view class="card">
      <view class="t-title">推荐练习</view>
      <view class="rec" v-for="(r, i) in recommends" :key="i">
        <view class="rec__icon" :style="{ background: r.bg }">
          <tl-icon :name="r.icon" :size="38" :color="r.color" />
        </view>
        <view class="flex-1" style="margin-left:20rpx;">
          <view class="rec__name">{{ r.name }}</view>
          <view class="t-sub" style="margin-top:6rpx;">{{ r.desc }}</view>
        </view>
        <view class="rec__btn">开始练习</view>
      </view>
    </view>

    <!-- 我的练习 -->
    <view class="card menu">
      <view class="t-title" style="padding:20rpx 0 8rpx;">我的练习</view>
      <view class="menu__row" v-for="(m, i) in mine" :key="i" @click="m.url && go(m.url)">
        <view class="flex">
          <view class="menu__icon"><tl-icon :name="m.icon" :size="32" color="#3E6AE1" /></view>
          <text class="menu__label">{{ m.label }}</text>
        </view>
        <text class="menu__arrow">›</text>
      </view>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      subjects: [
        { icon: 'divide', color: '#3E6AE1', label: '数学', bg: '#EAF0FF' },
        { icon: 'font', color: '#1DB380', label: '英语', bg: '#E6F7EF' },
        { icon: 'atom', color: '#F2622B', label: '物理', bg: '#FFF1E8' },
        { icon: 'flask', color: '#E5484D', label: '化学', bg: '#FDEBEC' },
        { icon: 'dots', color: '#122A54', label: '更多', bg: '#E8ECF5' }
      ],
      recommends: [
        { icon: 'calendar', color: '#3E6AE1', name: '每日一练', desc: '数学 · 10题 · 约15分钟', bg: '#EAF0FF' },
        { icon: 'flame', color: '#F2622B', name: '高频考点专练', desc: '函数与导数 · 20题', bg: '#FFF1E8' },
        { icon: 'trophy', color: '#1DB380', name: '高考真题模拟', desc: '2023全国卷 · 限时120分钟', bg: '#E6F7EF' }
      ],
      mine: [
        { icon: 'list', label: '练习记录', url: '' },
        { icon: 'star', label: '收藏题目', url: '' },
        { icon: 'book', label: '错题本', url: '/pages/student/mistakes/index' },
        { icon: 'file-text', label: '我的试卷', url: '' }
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
.subjects {
  display: flex;
  justify-content: space-between;
  margin-top: 28rpx;
  padding: 0 8rpx;
}
.subjects__item {
  display: flex;
  flex-direction: column;
  align-items: center;
}
.subjects__icon {
  width: 88rpx;
  height: 88rpx;
  border-radius: 24rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}
.subjects__label {
  font-size: 24rpx;
  color: #4A5568;
  margin-top: 12rpx;
}

.rec {
  display: flex;
  align-items: center;
  margin-top: 26rpx;
}
.rec__icon {
  width: 84rpx;
  height: 84rpx;
  border-radius: 20rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.rec__name {
  font-size: 28rpx;
  font-weight: 600;
  color: #1F2A44;
}
.rec__btn {
  background: #122A54;
  color: #ffffff;
  font-size: 22rpx;
  border-radius: 28rpx;
  padding: 10rpx 26rpx;
  flex-shrink: 0;
}

.menu {
  padding: 8rpx 28rpx 8rpx;
}
.menu__row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 26rpx 0;
  border-bottom: 2rpx solid #F5F7FB;
}
.menu__row:last-child {
  border-bottom: none;
}
.menu__icon {
  width: 64rpx;
  height: 64rpx;
  background: #EAF0FF;
  border-radius: 16rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 20rpx;
}
.menu__label {
  font-size: 28rpx;
  color: #1F2A44;
}
.menu__arrow {
  font-size: 36rpx;
  color: #C9D3E6;
}
</style>
