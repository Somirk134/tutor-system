<template>
  <view class="page-no-tab">
    <tl-navbar title="授课准备" />

    <!-- 课程信息 -->
    <view class="card" style="margin-top:24rpx;">
      <view class="flex">
        <view class="lp__icon">
          <tl-icon name="blackboard" :size="42" color="#2B4ACB" />
        </view>
        <view class="flex-1" style="margin-left:22rpx;">
          <view class="t-title" style="font-size:32rpx;">{{ info.course }}</view>
          <view class="t-sub" style="margin-top:8rpx;">{{ info.time }}</view>
        </view>
        <text class="tag tag-blue">{{ info.status }}</text>
      </view>
      <view class="divider"></view>
      <view class="lp__student">
        <tl-avatar :name="info.student.name" :size="72" />
        <view class="flex-1" style="margin-left:20rpx;">
          <view class="lp__student-name">{{ info.student.name }}</view>
          <view class="t-sub" style="margin-top:4rpx;">{{ info.student.grade }} · {{ info.student.topic }}</view>
        </view>
        <view class="lp__chat" @click="contact">
          <tl-icon name="chat" :size="30" color="#2B4ACB" />
        </view>
      </view>
    </view>

    <!-- 授课方式 -->
    <view class="card">
      <view class="flex">
        <view class="lp__meet-icon">
          <tl-icon name="video" :size="36" color="#2B4ACB" />
        </view>
        <view style="margin-left:20rpx;">
          <view class="t-title" style="font-size:30rpx;">腾讯会议</view>
          <view class="t-sub" style="margin-top:6rpx;">授课方式 · 请提前5分钟入会</view>
        </view>
      </view>
      <view class="lp__meet-info">
        <view class="lp__row">
          <text class="lp__label">会议号</text>
          <view class="flex">
            <text class="lp__value">{{ info.meetingId }}</text>
            <view class="lp__copy" @click="copyMeeting">
              <tl-icon name="copy" :size="26" color="#2B4ACB" />
            </view>
          </view>
        </view>
        <view class="lp__row">
          <text class="lp__label">密码</text>
          <text class="lp__value">{{ info.password }}</text>
        </view>
      </view>
    </view>

    <!-- 课堂资料 -->
    <view class="card">
      <view class="flex-between">
        <text class="t-title">课堂资料</text>
        <view class="lp__upload" @click="uploadFile">
          <tl-icon name="upload" :size="26" color="#2B4ACB" />
          <text class="lp__upload-text">上传</text>
        </view>
      </view>
      <view class="lp__file" v-for="(f, i) in files" :key="i">
        <view class="lp__file-icon">
          <tl-icon name="file-text" :size="32" color="#2B4ACB" />
        </view>
        <view class="flex-1" style="margin-left:18rpx;">
          <view class="lp__file-name">{{ f.name }}</view>
          <view class="t-sub" style="margin-top:4rpx;">{{ f.type }} · {{ f.size }}</view>
        </view>
        <text class="lp__arrow">›</text>
      </view>
    </view>

    <!-- 操作 -->
    <view class="lp__foot">
      <view class="btn-primary" @click="openMeeting">
        <text>开始授课（打开腾讯会议）</text>
      </view>
      <view class="lp__record-btn" @click="go('/pages/teacher/lesson-record/index?lessonNo=' + info.lessonNo)">课程结束，填写课堂记录</view>
    </view>
  </view>
</template>

<script>
import { fetchLessonPrepare } from '@/api/teacher.js'

export default {
  data() {
    return {
      info: {
        lessonNo: '',
        course: '',
        time: '',
        status: '待开始',
        meetingId: '',
        password: '',
        student: { name: '', grade: '', topic: '' }
      },
      files: []
    }
  },
  onLoad(options) {
    this.loadData(options.lessonNo)
  },
  methods: {
    async loadData(lessonNo) {
      try {
        const data = await fetchLessonPrepare(lessonNo)
        this.info = data
        this.files = data.files || []
      } catch (e) {
        // 请求层已统一提示
      }
    },
    go(url) {
      uni.navigateTo({ url })
    },
    contact() {
      uni.showToast({ title: '打开与学生的会话', icon: 'none' })
    },
    copyMeeting() {
      uni.setClipboardData({
        data: (this.info.meetingId || '').replace(/\s/g, ''),
        success() {
          uni.showToast({ title: '会议号已复制', icon: 'none' })
        }
      })
    },
    uploadFile() {
      uni.showToast({ title: '选择资料上传', icon: 'none' })
    },
    openMeeting() {
      uni.showToast({ title: '正在拉起腾讯会议', icon: 'none' })
    }
  }
}
</script>

<style scoped>
.lp__icon {
  width: 84rpx;
  height: 84rpx;
  background: #EAF0FF;
  border-radius: 22rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}
.lp__student {
  display: flex;
  align-items: center;
  margin-top: 8rpx;
}
.lp__student-name {
  font-size: 30rpx;
  font-weight: 600;
  color: #1F2A44;
}
.lp__chat {
  width: 64rpx;
  height: 64rpx;
  background: #EAF0FF;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.lp__meet-icon {
  width: 76rpx;
  height: 76rpx;
  background: #EAF0FF;
  border-radius: 20rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}
.lp__meet-info {
  background: #F5F7FB;
  border-radius: 20rpx;
  padding: 8rpx 28rpx 28rpx;
  margin-top: 26rpx;
}
.lp__row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 22rpx;
}
.lp__label {
  font-size: 26rpx;
  color: #8A94A6;
}
.lp__value {
  font-size: 28rpx;
  color: #1F2A44;
  font-weight: 600;
}
.lp__copy {
  margin-left: 14rpx;
  padding: 4rpx;
}

.lp__upload {
  display: flex;
  align-items: center;
}
.lp__upload-text {
  font-size: 26rpx;
  color: #2B4ACB;
  font-weight: 600;
  margin-left: 8rpx;
}
.lp__file {
  display: flex;
  align-items: center;
  padding: 22rpx 0;
  border-bottom: 2rpx solid #F5F7FB;
}
.lp__file:last-child {
  border-bottom: none;
  padding-bottom: 8rpx;
}
.lp__file-icon {
  width: 64rpx;
  height: 64rpx;
  background: #EAF0FF;
  border-radius: 16rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}
.lp__file-name {
  font-size: 28rpx;
  color: #1F2A44;
  font-weight: 600;
}
.lp__arrow {
  font-size: 36rpx;
  color: #C9D3E6;
}

.lp__foot {
  padding: 16rpx 32rpx 60rpx;
}
.lp__record-btn {
  height: 88rpx;
  border: 2rpx solid #2B4ACB;
  border-radius: 44rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 30rpx;
  color: #2B4ACB;
  font-weight: 600;
  margin-top: 24rpx;
}
</style>
