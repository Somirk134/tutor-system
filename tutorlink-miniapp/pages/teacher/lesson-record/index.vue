<template>
  <view class="page-no-tab">
    <tl-navbar title="填写课堂记录" />

    <!-- 完成状态 -->
    <view class="card lr__done" style="margin-top:24rpx;">
      <view class="lr__done-circle">
        <tl-icon name="check" :size="44" color="#ffffff" />
      </view>
      <view class="flex-1" style="margin-left:22rpx;">
        <view class="lr__done-title">课程已完成</view>
        <view class="t-sub" style="margin-top:6rpx;">初中数学一对一 · 张三 · 90分钟</view>
      </view>
    </view>

    <!-- 本节内容 -->
    <view class="card">
      <view class="t-title">本节内容</view>
      <input class="lr__input" v-model="content" placeholder="如：一次函数" placeholder-class="lr__ph" />
    </view>

    <!-- 课堂表现 -->
    <view class="card">
      <view class="flex-between">
        <text class="t-title">课堂表现</text>
        <text class="t-sub">{{ ratingText }}</text>
      </view>
      <view class="lr__stars">
        <view v-for="n in 5" :key="n" class="lr__star" @click="rating = n">
          <tl-icon :name="n <= rating ? 'star-fill' : 'star'" :size="52" :color="n <= rating ? '#F7A400' : '#C9D3E6'" />
        </view>
      </view>
    </view>

    <!-- 老师点评 -->
    <view class="card">
      <view class="t-title">老师点评</view>
      <textarea class="lr__textarea" v-model="comment" placeholder="记录学生本节课掌握情况与需要加强的部分" placeholder-class="lr__ph" />
    </view>

    <!-- 课后作业 -->
    <view class="card">
      <view class="t-title">课后作业</view>
      <textarea class="lr__textarea" style="height:120rpx;" v-model="homework" placeholder="如：完成P23 第1~10题" placeholder-class="lr__ph" />
    </view>

    <!-- 推荐课程 -->
    <view class="card">
      <view class="t-title">推荐课程</view>
      <picker :range="courses" @change="onPick">
        <view class="lr__picker">
          <text :class="picked ? 'lr__picker-value' : 'lr__picker-empty'">{{ picked || '选择推荐给学生的后续课程（可选）' }}</text>
          <text class="lr__picker-arrow">›</text>
        </view>
      </picker>
    </view>

    <!-- 提交 -->
    <view class="lr__foot">
      <view class="btn-primary" @click="submit">提交</view>
      <view class="lr__tip">提交后学生将立即收到课堂记录、作业与学习报告</view>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      content: '一次函数',
      rating: 5,
      comment: '',
      homework: '完成P23 第1~10题',
      courses: ['初中数学专项突破', '中考数学冲刺班', '数学思维训练营'],
      picked: ''
    }
  },
  computed: {
    ratingText() {
      return ['较差', '一般', '良好', '优秀', '非常优秀'][this.rating - 1]
    }
  },
  methods: {
    onPick(e) {
      this.picked = this.courses[e.detail.value]
    },
    submit() {
      if (!this.content) {
        uni.showToast({ title: '请填写本节内容', icon: 'none' })
        return
      }
      uni.showToast({ title: '已提交，学生将立即收到', icon: 'success' })
      setTimeout(() => {
        uni.navigateBack()
      }, 1200)
    }
  }
}
</script>

<style scoped>
.lr__done {
  display: flex;
  align-items: center;
}
.lr__done-circle {
  width: 96rpx;
  height: 96rpx;
  border-radius: 50%;
  background: #22A06B;
  display: flex;
  align-items: center;
  justify-content: center;
}
.lr__done-title {
  font-size: 32rpx;
  font-weight: 700;
  color: #1F2A44;
}

.lr__input {
  height: 88rpx;
  background: #F5F7FB;
  border-radius: 18rpx;
  padding: 0 26rpx;
  font-size: 28rpx;
  color: #1F2A44;
  margin-top: 22rpx;
}
.lr__textarea {
  width: 100%;
  height: 180rpx;
  background: #F5F7FB;
  border-radius: 18rpx;
  padding: 22rpx 26rpx;
  font-size: 28rpx;
  color: #1F2A44;
  margin-top: 22rpx;
  box-sizing: border-box;
}
.lr__ph {
  color: #A8B2C4;
}

.lr__stars {
  display: flex;
  justify-content: center;
  margin-top: 26rpx;
}
.lr__star {
  padding: 0 12rpx;
}

.lr__picker {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 88rpx;
  background: #F5F7FB;
  border-radius: 18rpx;
  padding: 0 26rpx;
  margin-top: 22rpx;
}
.lr__picker-value {
  font-size: 28rpx;
  color: #1F2A44;
}
.lr__picker-empty {
  font-size: 28rpx;
  color: #A8B2C4;
}
.lr__picker-arrow {
  font-size: 34rpx;
  color: #C9D3E6;
}

.lr__foot {
  padding: 16rpx 32rpx 60rpx;
}
.lr__tip {
  font-size: 24rpx;
  color: #A8B2C4;
  text-align: center;
  margin-top: 22rpx;
}
</style>
