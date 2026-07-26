<template>
  <view class="page-no-tab">
    <tl-navbar title="老师详情" right-icon="⇪" />

    <!-- 头部：老师基础信息 -->
    <view class="head">
      <view class="head__main">
        <tl-avatar :name="teacher.name" :size="130" />
        <view class="flex-1 head__info">
          <view class="flex-between">
            <view class="flex">
              <text class="head__name">{{ teacher.name }}</text>
              <text class="head__subject">{{ teacher.subject }}</text>
            </view>
            <text class="t-star" style="font-size:26rpx;">★ {{ teacher.rate }}</text>
          </view>
          <view class="head__line">{{ teacher.school }} · {{ teacher.subject }}</view>
          <view class="head__line">{{ teacher.exp }}年教龄 | 学生 {{ teacher.students }}</view>
        </view>
      </view>
      <view class="flex-between head__price-row">
        <text class="head__price">¥{{ teacher.price }}<text class="head__unit">/小时</text></text>
        <view class="head__follow" @click="toggleFavorite">{{ teacher.favored ? '已关注' : '关注' }}</view>
      </view>
    </view>

    <!-- 数据统计条 -->
    <view class="card stats">
      <view class="stats__item">
        <text class="stats__num">{{ teacher.students }}</text>
        <text class="stats__label">学生数</text>
      </view>
      <view class="stats__item">
        <text class="stats__num">{{ teacher.goodRate }}</text>
        <text class="stats__label">好评率</text>
      </view>
      <view class="stats__item">
        <text class="stats__num">{{ teacher.exp }}年</text>
        <text class="stats__label">教龄</text>
      </view>
    </view>

    <!-- 老师介绍 -->
    <view class="card">
      <view class="t-title">老师介绍</view>
      <view class="intro">
        {{ teacher.intro }}
      </view>
    </view>

    <!-- 教学科目 -->
    <view class="card">
      <view class="t-title">教学科目</view>
      <view class="flex" style="margin-top:20rpx;flex-wrap:wrap;">
        <text
          :class="['tag', i === subjects.length - 1 && subjects.length > 1 ? 'tag-orange' : 'tag-blue']"
          style="margin-bottom:12rpx;"
          v-for="(s, i) in subjects"
          :key="i"
        >{{ s }}</text>
      </view>
    </view>

    <!-- 学生评价 -->
    <view class="card">
      <view class="flex-between">
        <text class="t-title">学生评价 ({{ teacher.students }})</text>
        <text class="t-sub">查看全部 ›</text>
      </view>
      <view class="flex" style="margin-top:20rpx;">
        <text class="review__score">{{ teacher.rate }}</text>
        <tl-stars :value="Number(teacher.rate) || 0" :size="28" />
        <text class="t-sub" style="margin-left:16rpx;">好评率 {{ teacher.goodRate }}</text>
      </view>
      <view class="review__bars">
        <view class="review__bar-row" v-for="(r, i) in rateBars" :key="i">
          <text class="review__bar-label">{{ r.label }}</text>
          <view class="review__bar">
            <view class="review__bar-inner" :style="{ width: r.percent + '%' }"></view>
          </view>
          <text class="review__bar-percent">{{ r.percent }}%</text>
        </view>
      </view>
    </view>

    <!-- 推荐课程 -->
    <view class="card">
      <view class="flex-between">
        <text class="t-title">推荐课程</text>
        <text class="t-sub">更多课程 ›</text>
      </view>
      <view class="course" v-for="(c, i) in courses" :key="i" @click="go('/pages/parent/course-detail/index?id=' + c.id)">
        <view class="course__icon">
          <tl-icon name="book" :size="44" color="#2B4ACB" />
        </view>
        <view class="flex-1" style="margin-left:20rpx;">
          <view class="t-title" style="font-size:28rpx;">{{ c.name }}</view>
          <view class="t-sub" style="margin-top:8rpx;">共{{ c.hours }}课时 · 已售{{ c.students }}课时</view>
        </view>
        <text class="t-price">¥{{ c.price }}/时</text>
      </view>
    </view>

    <!-- 底部操作 -->
    <view class="footer">
      <view class="footer__consult">咨询老师</view>
      <view class="footer__book" @click="book">立即预约</view>
      <view class="safe-bottom"></view>
    </view>
    <view style="height:140rpx;"></view>
  </view>
</template>

<script>
import { fetchTeacherDetail, addFavorite, removeFavorite } from '@/api/parent.js'

export default {
  data() {
    return {
      teacherId: null,
      teacher: {},
      subjects: [],
      courses: [],
      rateBars: []
    }
  },
  onLoad(options) {
    this.teacherId = options && options.id ? options.id : 1
    this.loadDetail()
  },
  methods: {
    loadDetail() {
      fetchTeacherDetail(this.teacherId).then((data) => {
        this.teacher = data || {}
        this.subjects = data.subjects || []
        this.courses = data.courses || []
        this.rateBars = data.rateBars || []
      })
    },
    toggleFavorite() {
      const action = this.teacher.favored ? removeFavorite(this.teacherId) : addFavorite(this.teacherId)
      action.then(() => {
        this.teacher.favored = !this.teacher.favored
        uni.showToast({ title: this.teacher.favored ? '已关注' : '已取消关注', icon: 'none' })
      })
    },
    book() {
      if (this.courses.length) {
        this.go('/pages/parent/course-detail/index?id=' + this.courses[0].id)
      } else {
        uni.showToast({ title: '该老师暂无在售课程', icon: 'none' })
      }
    },
    go(url) {
      uni.navigateTo({ url })
    }
  }
}
</script>

<style scoped>
.head {
  background: #122A54;
  padding: 20rpx 32rpx 36rpx;
  border-radius: 0 0 32rpx 32rpx;
}
.head__main {
  display: flex;
  align-items: center;
}
.head__info {
  margin-left: 28rpx;
}
.head__name {
  color: #ffffff;
  font-size: 38rpx;
  font-weight: 700;
}
.head__subject {
  color: rgba(255, 255, 255, 0.75);
  font-size: 26rpx;
  margin-left: 16rpx;
}
.head__line {
  color: rgba(255, 255, 255, 0.65);
  font-size: 24rpx;
  margin-top: 10rpx;
}
.head__price-row {
  margin-top: 28rpx;
}
.head__price {
  color: #FF9F43;
  font-size: 44rpx;
  font-weight: 700;
}
.head__unit {
  font-size: 24rpx;
  color: rgba(255, 255, 255, 0.6);
  font-weight: 400;
}
.head__follow {
  background: #ffffff;
  color: #122A54;
  font-size: 24rpx;
  font-weight: 600;
  border-radius: 30rpx;
  padding: 10rpx 36rpx;
}

.stats {
  display: flex;
  margin-top: 24rpx;
}
.stats__item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
}
.stats__num {
  font-size: 36rpx;
  font-weight: 700;
  color: #122A54;
}
.stats__label {
  font-size: 22rpx;
  color: #8A94A6;
  margin-top: 8rpx;
}

.intro {
  margin-top: 20rpx;
  font-size: 26rpx;
  color: #4A5568;
  line-height: 1.8;
}

.review__score {
  font-size: 48rpx;
  font-weight: 700;
  color: #1F2A44;
  margin-right: 16rpx;
}
.review__bars {
  margin-top: 24rpx;
}
.review__bar-row {
  display: flex;
  align-items: center;
  margin-bottom: 16rpx;
}
.review__bar-label {
  width: 70rpx;
  font-size: 22rpx;
  color: #8A94A6;
}
.review__bar {
  flex: 1;
  height: 12rpx;
  background: #F0F2F7;
  border-radius: 6rpx;
  margin: 0 20rpx;
  overflow: hidden;
}
.review__bar-inner {
  height: 100%;
  background: #F7A400;
  border-radius: 6rpx;
}
.review__bar-percent {
  width: 70rpx;
  font-size: 22rpx;
  color: #8A94A6;
  text-align: right;
}

.course {
  display: flex;
  align-items: center;
  margin-top: 20rpx;
  background: #F5F7FB;
  border-radius: 16rpx;
  padding: 20rpx;
}
.course__icon {
  width: 80rpx;
  height: 80rpx;
  background: #EAF0FF;
  border-radius: 16rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 40rpx;
}

.footer {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  background: #ffffff;
  border-top: 2rpx solid #F0F2F7;
  display: flex;
  flex-wrap: wrap;
  padding: 16rpx 32rpx;
  z-index: 99;
}
.footer__consult {
  flex: 1;
  height: 84rpx;
  border: 2rpx solid #122A54;
  color: #122A54;
  border-radius: 44rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 30rpx;
  margin-right: 24rpx;
}
.footer__book {
  flex: 1.4;
  height: 84rpx;
  background: #122A54;
  color: #ffffff;
  border-radius: 44rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 30rpx;
  font-weight: 600;
}
.safe-bottom {
  width: 100%;
}
</style>
