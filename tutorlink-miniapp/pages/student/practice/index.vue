<template>
  <view class="page-no-tab">
    <tl-navbar :title="navTitle" />

    <!-- ========== 首页：选科目 / 错题重练 / 最近练习 ========== -->
    <block v-if="stage === 'home'">
      <view class="card" style="margin-top:24rpx;">
        <view class="t-title">选择科目</view>
        <view class="subjects">
          <view class="subjects__item" v-for="(s, i) in subjects" :key="i" @click="startQuiz(s.label)">
            <view class="subjects__icon" :style="{ background: '#EAF0FF' }">
              <tl-icon :name="iconOf(s.label)" :size="40" color="#2B4ACB" />
            </view>
            <text class="subjects__label">{{ s.label }}</text>
            <text class="subjects__count">{{ s.count }}题</text>
          </view>
        </view>
      </view>

      <!-- 错题重练 -->
      <view class="card">
        <view class="rec">
          <view class="rec__icon" style="background:#FFF1EC;">
            <tl-icon name="flame" :size="38" color="#E8590C" />
          </view>
          <view class="flex-1" style="margin-left:20rpx;">
            <view class="rec__name">错题重练</view>
            <view class="t-sub" style="margin-top:6rpx;">{{ mistakeCount > 0 ? '错题本共 ' + mistakeCount + ' 题，答对自动移出' : '暂无错题，保持好状态' }}</view>
          </view>
          <view class="rec__btn" @click="startMistake">开始重练</view>
        </view>
        <view class="rec">
          <view class="rec__icon" style="background:#EAF0FF;">
            <tl-icon name="book" :size="38" color="#2B4ACB" />
          </view>
          <view class="flex-1" style="margin-left:20rpx;">
            <view class="rec__name">错题本</view>
            <view class="t-sub" style="margin-top:6rpx;">查看全部错题与解析</view>
          </view>
          <view class="rec__btn rec__btn--light" @click="go('/pages/student/mistakes/index')">去查看</view>
        </view>
      </view>

      <!-- 最近练习 -->
      <view class="card" v-if="records.length">
        <view class="flex-between">
          <view class="t-title">最近练习</view>
          <text class="log__more" @click="go('/pages/student/practice-records/index')">查看全部 ›</text>
        </view>
        <view class="log" v-for="(r, i) in records" :key="i">
          <view class="flex-1">
            <view class="log__name">{{ r.name }}</view>
            <view class="t-sub" style="margin-top:6rpx;">{{ r.subject }} · {{ r.practiceTime }}</view>
          </view>
          <text class="log__score">{{ r.correctCount }}/{{ r.questionCount }}</text>
        </view>
      </view>
    </block>

    <!-- ========== 答题 ========== -->
    <block v-if="stage === 'quiz'">
      <view class="card" style="margin-top:24rpx;">
        <view class="quiz__top">
          <text class="quiz__tag">{{ current.subject }} · {{ current.topic }}</text>
          <text class="quiz__progress">{{ index + 1 }} / {{ questions.length }}</text>
        </view>
        <view class="quiz__stem">{{ current.stem }}</view>
        <view
          class="quiz__opt"
          :class="{ 'quiz__opt--on': answers[index] === o.key }"
          v-for="(o, i) in current.options"
          :key="i"
          @click="choose(o.key)"
        >
          <text class="quiz__opt-key">{{ o.key }}</text>
          <text class="quiz__opt-text">{{ o.text }}</text>
        </view>
      </view>

      <view class="quiz__bar">
        <view class="quiz__nav" :class="{ 'quiz__nav--off': index === 0 }" @click="prev">上一题</view>
        <view v-if="index < questions.length - 1" class="quiz__nav quiz__nav--main" @click="next">下一题</view>
        <view v-else class="quiz__nav quiz__nav--main" @click="submit">交卷</view>
      </view>
    </block>

    <!-- ========== 结果 ========== -->
    <block v-if="stage === 'result'">
      <view class="card res__head" style="margin-top:24rpx;">
        <view class="res__score">{{ result.correct }}<text class="res__total">/{{ result.total }}</text></view>
        <view class="t-sub">答对题数 · 用时 {{ usedTime }}</view>
      </view>

      <view class="card" v-for="(r, i) in result.results" :key="i">
        <view class="quiz__top">
          <text class="res__flag" :class="r.correct ? 'res__flag--ok' : 'res__flag--no'">{{ r.correct ? '答对' : '答错' }}</text>
          <text class="quiz__progress">第 {{ i + 1 }} 题</text>
        </view>
        <view class="quiz__stem" style="margin-top:16rpx;">{{ r.stem }}</view>
        <view class="res__row">
          <text class="t-sub">我的答案：{{ r.choice || '未作答' }}</text>
          <text class="t-sub">正确答案：{{ r.answer }}</text>
        </view>
        <view class="res__analysis" v-if="r.analysis">解析：{{ r.analysis }}</view>
      </view>

      <view class="quiz__bar">
        <view class="quiz__nav" @click="backHome">返回首页</view>
        <view class="quiz__nav quiz__nav--main" @click="again">再练一组</view>
      </view>
    </block>
  </view>
</template>

<script>
import { fetchPracticeHome, fetchPracticeQuestions, submitPractice } from '@/api/student.js'

const ICONS = { 数学: 'divide', 英语: 'font', 物理: 'atom', 化学: 'flask' }

export default {
  data() {
    return {
      stage: 'home', // home | quiz | result
      subjects: [],
      mistakeCount: 0,
      records: [],
      // 答题态
      quizParams: null,
      questions: [],
      answers: [],
      index: 0,
      startAt: 0,
      submitting: false,
      // 结果态
      result: { total: 0, correct: 0, results: [] },
      usedTime: '—'
    }
  },
  computed: {
    navTitle() {
      if (this.stage === 'quiz') return '答题中'
      if (this.stage === 'result') return '练习结果'
      return '题库练习'
    },
    current() {
      return this.questions[this.index] || { options: [] }
    }
  },
  onShow() {
    if (this.stage === 'home') {
      this.loadHome()
    }
  },
  methods: {
    iconOf(label) {
      return ICONS[label] || 'dots'
    },
    go(url) {
      uni.navigateTo({ url })
    },
    loadHome() {
      fetchPracticeHome().then(data => {
        this.subjects = data.subjects || []
        this.mistakeCount = data.mistakeCount || 0
        this.records = data.records || []
      })
    },
    startQuiz(subject) {
      this.loadQuestions({ subject, count: 5 }, subject + '练习')
    },
    startMistake() {
      if (!this.mistakeCount) {
        uni.showToast({ title: '错题本是空的', icon: 'none' })
        return
      }
      this.loadQuestions({ mode: 'mistake', count: 5 }, '错题重练')
    },
    loadQuestions(params, name) {
      fetchPracticeQuestions(params).then(list => {
        if (!list || !list.length) {
          uni.showToast({ title: '暂无题目', icon: 'none' })
          return
        }
        this.quizParams = { ...params, name }
        this.questions = list
        this.answers = new Array(list.length).fill('')
        this.index = 0
        this.startAt = Date.now()
        this.stage = 'quiz'
      })
    },
    choose(key) {
      this.answers[this.index] = key
    },
    prev() {
      if (this.index > 0) this.index--
    },
    next() {
      if (this.index < this.questions.length - 1) this.index++
    },
    submit() {
      if (this.submitting) return
      const blank = this.answers.filter(a => !a).length
      const doSubmit = () => {
        this.submitting = true
        const secs = Math.max(1, Math.round((Date.now() - this.startAt) / 1000))
        const duration = secs >= 60 ? Math.round(secs / 60) + '分钟' : secs + '秒'
        const answers = this.questions.map((q, i) => {
          const a = { choice: this.answers[i] }
          if (q.questionId) a.questionId = q.questionId
          if (q.mistakeId) a.mistakeId = q.mistakeId
          return a
        })
        submitPractice({
          subject: this.quizParams.subject || '综合',
          name: this.quizParams.name,
          duration,
          answers
        }).then(data => {
          this.result = data
          this.usedTime = duration
          this.stage = 'result'
        }).finally(() => {
          this.submitting = false
        })
      }
      if (blank > 0) {
        uni.showModal({
          title: '还有 ' + blank + ' 题未作答',
          content: '确定要交卷吗？',
          success: res => {
            if (res.confirm) doSubmit()
          }
        })
      } else {
        doSubmit()
      }
    },
    backHome() {
      this.stage = 'home'
      this.loadHome()
    },
    again() {
      this.loadQuestions(this.quizParams, this.quizParams.name)
    }
  }
}
</script>

<style scoped>
.subjects {
  display: flex;
  justify-content: space-around;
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
.subjects__count {
  font-size: 20rpx;
  color: #8A94A6;
  margin-top: 4rpx;
}

.rec {
  display: flex;
  align-items: center;
  margin-top: 26rpx;
}
.rec:first-child {
  margin-top: 6rpx;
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
.rec__btn--light {
  background: #EAF0FF;
  color: #2B4ACB;
}

.log {
  display: flex;
  align-items: center;
  margin-top: 26rpx;
}
.log__more {
  font-size: 24rpx;
  color: #2B4ACB;
}
.log__name {
  font-size: 28rpx;
  font-weight: 600;
  color: #1F2A44;
}
.log__score {
  font-size: 30rpx;
  font-weight: 600;
  color: #2B4ACB;
}

/* 答题 */
.quiz__top {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.quiz__tag {
  font-size: 22rpx;
  color: #2B4ACB;
  background: #EAF0FF;
  border-radius: 8rpx;
  padding: 4rpx 14rpx;
}
.quiz__progress {
  font-size: 24rpx;
  color: #8A94A6;
}
.quiz__stem {
  font-size: 30rpx;
  font-weight: 600;
  color: #1F2A44;
  line-height: 1.6;
  margin-top: 24rpx;
}
.quiz__opt {
  display: flex;
  align-items: center;
  border: 2rpx solid #E6EBF5;
  border-radius: 16rpx;
  padding: 22rpx 24rpx;
  margin-top: 20rpx;
}
.quiz__opt--on {
  border-color: #2B4ACB;
  background: #EAF0FF;
}
.quiz__opt-key {
  width: 48rpx;
  height: 48rpx;
  border-radius: 50%;
  background: #F5F7FB;
  color: #4A5568;
  font-size: 24rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.quiz__opt--on .quiz__opt-key {
  background: #2B4ACB;
  color: #ffffff;
}
.quiz__opt-text {
  font-size: 28rpx;
  color: #1F2A44;
  margin-left: 20rpx;
  line-height: 1.5;
}
.quiz__bar {
  display: flex;
  gap: 24rpx;
  padding: 32rpx 32rpx 48rpx;
}
.quiz__nav {
  flex: 1;
  text-align: center;
  font-size: 28rpx;
  color: #2B4ACB;
  background: #EAF0FF;
  border-radius: 44rpx;
  padding: 22rpx 0;
}
.quiz__nav--main {
  background: #122A54;
  color: #ffffff;
}
.quiz__nav--off {
  opacity: 0.4;
}

/* 结果 */
.res__head {
  text-align: center;
  padding: 48rpx 0;
}
.res__score {
  font-size: 72rpx;
  font-weight: 700;
  color: #2B4ACB;
}
.res__total {
  font-size: 32rpx;
  color: #8A94A6;
  font-weight: 400;
}
.res__flag {
  font-size: 22rpx;
  border-radius: 8rpx;
  padding: 4rpx 14rpx;
}
.res__flag--ok {
  color: #0CA678;
  background: #E6FCF5;
}
.res__flag--no {
  color: #E8590C;
  background: #FFF1EC;
}
.res__row {
  display: flex;
  justify-content: space-between;
  margin-top: 18rpx;
}
.res__analysis {
  font-size: 24rpx;
  color: #4A5568;
  background: #F5F7FB;
  border-radius: 12rpx;
  padding: 18rpx 20rpx;
  margin-top: 18rpx;
  line-height: 1.6;
}
</style>
