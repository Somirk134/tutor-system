<template>
  <view class="page-no-tab">
    <tl-navbar title="老师详情" right-icon="⇪" />

    <!-- 头部：老师基础信息 -->
    <view class="head">
      <view class="head__main">
        <tl-avatar :name="t.name || '老师'" :size="130" />
        <view class="flex-1 head__info">
          <view class="flex-between">
            <text class="head__name">{{ t.name }}</text>
            <text class="t-star" style="font-size:26rpx;">★ {{ t.rate }}</text>
          </view>
          <view class="head__line">{{ t.school }} · {{ t.subject }}</view>
          <view class="head__line">{{ t.exp }}年教龄 | 学生 {{ t.students }}</view>
        </view>
      </view>
      <view class="flex-between head__price-row">
        <text class="head__price">¥{{ t.price }}<text class="head__unit">/小时</text></text>
        <view class="head__follow">收藏</view>
      </view>
    </view>

    <!-- 数据统计条 -->
    <view class="card stats">
      <view class="stats__item">
        <text class="stats__num">{{ t.students }}</text>
        <text class="stats__label">学生数</text>
      </view>
      <view class="stats__item">
        <text class="stats__num">{{ t.goodRate }}</text>
        <text class="stats__label">好评率</text>
      </view>
      <view class="stats__item">
        <text class="stats__num">{{ t.exp }}年</text>
        <text class="stats__label">授课经验</text>
      </view>
    </view>

    <!-- 老师简介 -->
    <view class="card">
      <view class="t-title">老师简介</view>
      <view class="intro">{{ t.intro }}</view>
    </view>

    <!-- 教学科目 -->
    <view class="card">
      <view class="t-title">教学科目</view>
      <view class="flex" style="margin-top:20rpx;flex-wrap:wrap;">
        <text class="tag tag-blue" style="margin-bottom:12rpx;" v-for="(s, i) in t.subjects" :key="'s' + i">{{ s }}</text>
        <text class="tag tag-orange" style="margin-bottom:12rpx;" v-for="(tag, i) in t.tags" :key="'t' + i">{{ tag }}</text>
      </view>
    </view>

    <!-- 学生评价 -->
    <view class="card">
      <view class="flex-between">
        <text class="t-title">学生评价 ({{ reviews.length }})</text>
        <text class="t-sub">查看全部 ›</text>
      </view>
      <view class="flex" style="margin-top:20rpx;">
        <text class="review__score">{{ t.rate2 }}</text>
        <tl-stars :value="5" :size="28" />
      </view>
      <view class="review__item" v-for="(r, i) in reviews" :key="i">
        <view class="flex-between">
          <view class="flex">
            <tl-avatar :name="r.user" :size="60" />
            <text class="review__name">{{ r.user }}</text>
          </view>
          <text class="t-sub">★ {{ r.rating }}</text>
        </view>
        <view class="review__content">{{ r.content }}</view>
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
import { fetchStudentTeacherDetail } from '@/api/student.js'

export default {
  data() {
    return {
      t: {},
      reviews: [],
      courses: []
    }
  },
  onLoad(options) {
    this.loadData(options && options.id)
  },
  methods: {
    async loadData(id) {
      if (!id) return
      try {
        const data = await fetchStudentTeacherDetail(id)
        this.t = data
        this.reviews = data.reviews || []
        this.courses = data.courses || []
      } catch (e) {
        // 未登录等异常由请求层统一处理
      }
    },
    book() {
      if (this.courses.length) {
        this.go('/pages/student/course-detail/index?id=' + this.courses[0].id)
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
.review__item {
  margin-top: 24rpx;
  background: #F5F7FB;
  border-radius: 16rpx;
  padding: 22rpx;
}
.review__name {
  font-size: 26rpx;
  font-weight: 600;
  margin-left: 14rpx;
}
.review__content {
  margin-top: 14rpx;
  font-size: 25rpx;
  color: #4A5568;
  line-height: 1.7;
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
