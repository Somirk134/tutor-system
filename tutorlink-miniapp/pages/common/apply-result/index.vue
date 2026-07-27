<template>
  <view class="result">
    <view :style="{ height: statusBarHeight + 'px' }"></view>
    <view class="result__nav">
      <text class="result__nav-title">申请结果</text>
    </view>

    <view class="result__body">
      <view class="result__icon">
        <tl-icon :name="ui.icon" :size="90" color="#ffffff" />
      </view>
      <view class="result__title">{{ ui.title }}</view>
      <view class="result__sub" v-for="(s, i) in ui.subs" :key="i">{{ s }}</view>
      <view class="result__remark" v-if="remark">
        <text class="result__remark-label">审核意见</text>
        <text class="result__remark-text">{{ remark }}</text>
      </view>
    </view>

    <view class="result__foot">
      <view class="result__btn" v-if="ui.action" @click="onAction">{{ ui.action }}</view>
      <view class="result__btn result__btn--ghost" @click="done">我知道了</view>
    </view>
  </view>
</template>

<script>
import { getStatusBarHeight } from '@/utils/system.js'
import { fetchTeacherApplyProgress } from '@/api/common.js'

// 各审核状态对应的展示文案与操作
const STATUS_UI = {
  待审核: {
    icon: 'clock',
    title: '申请审核中',
    subs: ['我们将于 1-3 个工作日内审核您的资料', '审核结果将通过消息通知您，请留意查收'],
    action: ''
  },
  待补充: {
    icon: 'file-text',
    title: '需补充资料',
    subs: ['您的申请资料不完整，请按审核意见补充后重新提交'],
    action: '去补充资料'
  },
  已拒绝: {
    icon: 'close',
    title: '申请未通过',
    subs: ['很抱歉，您的入驻申请未通过审核', '您可以完善资料后重新申请'],
    action: '重新申请'
  },
  已通过: {
    icon: 'check',
    title: '认证已通过',
    subs: ['恭喜您成为 TutorLink 认证教师', '可在身份管理中切换到教师身份开始授课'],
    action: '去切换身份'
  }
}

export default {
  data() {
    return {
      statusBarHeight: 20,
      status: '待审核',
      remark: '',
      submitTime: ''
    }
  },
  computed: {
    ui() {
      return STATUS_UI[this.status] || STATUS_UI['待审核']
    }
  },
  created() {
    this.statusBarHeight = getStatusBarHeight()
  },
  onShow() {
    this.loadProgress()
  },
  methods: {
    loadProgress() {
      fetchTeacherApplyProgress()
        .then((data) => {
          if (data.status && data.status !== '未提交') {
            this.status = data.status
            this.remark = data.remark || ''
            this.submitTime = data.submitTime || ''
          }
        })
        .catch(() => {
          // 请求层已统一提示，保持默认待审核展示
        })
    },
    onAction() {
      if (this.status === '已通过') {
        uni.navigateTo({ url: '/pages/common/identity-manage/index' })
      } else {
        // 待补充/已拒绝：回到申请表单重新提交
        uni.navigateTo({ url: '/pages/common/teacher-apply/index' })
      }
    },
    done() {
      uni.reLaunch({ url: '/pages/parent/profile/index' })
    }
  }
}
</script>

<style scoped>
.result {
  min-height: 100vh;
  background: linear-gradient(180deg, #0E1E3E 0%, #122A54 55%, #1B3868 100%);
  display: flex;
  flex-direction: column;
}
.result__nav {
  height: 88rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}
.result__nav-title {
  font-size: 34rpx;
  font-weight: 600;
  color: #ffffff;
}
.result__body {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 0 56rpx;
}
.result__icon {
  width: 200rpx;
  height: 200rpx;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.12);
  border: 2rpx solid rgba(255, 255, 255, 0.18);
  display: flex;
  align-items: center;
  justify-content: center;
}
.result__title {
  font-size: 44rpx;
  font-weight: 700;
  color: #ffffff;
  margin-top: 56rpx;
}
.result__sub {
  font-size: 26rpx;
  color: rgba(255, 255, 255, 0.6);
  margin-top: 16rpx;
}
.result__remark {
  margin-top: 40rpx;
  padding: 24rpx 32rpx;
  background: rgba(255, 255, 255, 0.08);
  border: 2rpx solid rgba(255, 255, 255, 0.14);
  border-radius: 20rpx;
  display: flex;
  flex-direction: column;
}
.result__remark-label {
  font-size: 24rpx;
  color: rgba(255, 255, 255, 0.5);
}
.result__remark-text {
  font-size: 26rpx;
  color: rgba(255, 255, 255, 0.85);
  margin-top: 10rpx;
  line-height: 1.6;
}
.result__foot {
  padding: 0 56rpx 100rpx;
}
.result__btn {
  height: 96rpx;
  background: #ffffff;
  border-radius: 48rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 32rpx;
  font-weight: 600;
  color: #122A54;
  box-shadow: 0 12rpx 32rpx rgba(0, 0, 0, 0.2);
}
.result__btn--ghost {
  margin-top: 24rpx;
  background: transparent;
  border: 2rpx solid rgba(255, 255, 255, 0.4);
  color: #ffffff;
  box-shadow: none;
}
</style>
