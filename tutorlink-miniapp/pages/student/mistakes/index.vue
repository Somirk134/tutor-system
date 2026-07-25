<template>
  <view class="page-no-tab">
    <tl-navbar title="错题本" right-icon="⊕" />

    <!-- 科目页签 -->
    <view class="tabs">
      <view
        class="tabs__item"
        v-for="(t, i) in tabs"
        :key="i"
        :class="{ active: current === i }"
        @click="current = i"
      >{{ t }}</view>
    </view>

    <!-- 错题列表 -->
    <view class="card mistake" v-for="(m, i) in mistakes" :key="i">
      <view class="flex-between">
        <text class="tag tag-blue">{{ m.subject }}</text>
        <text class="tag tag-red">错误</text>
      </view>
      <view class="mistake__question">{{ m.question }}</view>
      <view class="mistake__options">
        <view
          class="mistake__opt"
          v-for="(o, j) in m.options"
          :key="j"
          :class="{ right: o.right, wrong: o.wrong }"
        >
          <text class="mistake__opt-key">{{ o.key }}</text>
          <text class="mistake__opt-text">{{ o.text }}</text>
          <text class="mistake__opt-mark" v-if="o.right">✓ 正确答案</text>
          <text class="mistake__opt-mark wrong" v-else-if="o.wrong">✗ 我的答案</text>
        </view>
      </view>
      <view class="flex-between mistake__foot">
        <text class="t-sub">{{ m.subject }} · {{ m.date }}</text>
        <text class="mistake__analysis">查看解析 ›</text>
      </view>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      tabs: ['全部', '数学', '英语', '物理', '化学'],
      current: 0,
      mistakes: [
        {
          subject: '数学',
          date: '2024.05.20',
          question: '已知函数 f(x) = x² - 2x + 3，则 f(x) 的最小值为（ ）',
          options: [
            { key: 'A', text: '1', wrong: true },
            { key: 'B', text: '2', right: true },
            { key: 'C', text: '3' },
            { key: 'D', text: '4' }
          ]
        },
        {
          subject: '物理',
          date: '2024.05.18',
          question: '一物体做匀加速直线运动，初速度为 2m/s，加速度为 1m/s²，3s 末的速度为（ ）',
          options: [
            { key: 'A', text: '3m/s' },
            { key: 'B', text: '4m/s', wrong: true },
            { key: 'C', text: '5m/s', right: true },
            { key: 'D', text: '6m/s' }
          ]
        }
      ]
    }
  }
}
</script>

<style scoped>
.tabs {
  display: flex;
  background: #ffffff;
  padding: 0 12rpx;
}
.tabs__item {
  flex: 1;
  text-align: center;
  font-size: 27rpx;
  color: #8A94A6;
  padding: 24rpx 0;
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
  bottom: 8rpx;
  width: 44rpx;
  height: 6rpx;
  background: #122A54;
  border-radius: 4rpx;
}

.mistake__question {
  margin-top: 22rpx;
  font-size: 28rpx;
  color: #1F2A44;
  line-height: 1.7;
  font-weight: 600;
}
.mistake__options {
  margin-top: 18rpx;
}
.mistake__opt {
  display: flex;
  align-items: center;
  background: #F5F7FB;
  border-radius: 14rpx;
  padding: 16rpx 20rpx;
  margin-bottom: 14rpx;
}
.mistake__opt.right {
  background: #E6F7EF;
}
.mistake__opt.wrong {
  background: #FDEBEC;
}
.mistake__opt-key {
  width: 44rpx;
  height: 44rpx;
  background: #ffffff;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24rpx;
  color: #4A5568;
  margin-right: 18rpx;
  flex-shrink: 0;
}
.mistake__opt-text {
  flex: 1;
  font-size: 26rpx;
  color: #1F2A44;
}
.mistake__opt-mark {
  font-size: 22rpx;
  color: #1DB380;
}
.mistake__opt-mark.wrong {
  color: #E5484D;
}
.mistake__foot {
  margin-top: 8rpx;
  padding-top: 18rpx;
  border-top: 2rpx solid #F5F7FB;
}
.mistake__analysis {
  font-size: 25rpx;
  color: #2B4ACB;
}
</style>
