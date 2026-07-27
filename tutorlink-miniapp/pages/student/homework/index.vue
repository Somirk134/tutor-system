<template>
  <view class="page-no-tab">
    <tl-navbar title="课后作业" />

    <!-- 作业信息 -->
    <view class="card" style="margin-top:24rpx;">
      <view class="flex">
        <view class="hw__icon">
          <tl-icon name="edit" :size="40" color="#2B4ACB" />
        </view>
        <view class="flex-1" style="margin-left:22rpx;">
          <view class="t-title" style="font-size:32rpx;">{{ hw.title }}</view>
          <view class="t-sub" style="margin-top:8rpx;">{{ hw.desc }}</view>
        </view>
        <text class="tag" :class="reviewed ? 'tag-green' : (submitted ? 'tag-blue' : 'tag-orange')">{{ reviewed ? '已批改' : (submitted ? '已提交' : '待提交') }}</text>
      </view>
      <view class="divider"></view>
      <view class="hw__req">
        <view class="t-sub">老师要求</view>
        <view class="hw__req-text">{{ hw.requirement }}</view>
      </view>
      <view class="hw__deadline">
        <tl-icon name="clock" :size="26" color="#F2622B" />
        <text class="hw__deadline-text">截止时间：{{ hw.deadline }}</text>
      </view>
    </view>

    <!-- 提交方式 -->
    <view class="card">
      <view class="t-title">提交方式</view>
      <view class="hw__ways">
        <view class="hw__way" :class="{ active: way === 0 }" @click="way = 0">
          <tl-icon name="upload" :size="40" :color="way === 0 ? '#ffffff' : '#2B4ACB'" />
          <text class="hw__way-text" :class="{ active: way === 0 }">上传图片</text>
        </view>
        <view class="hw__way" :class="{ active: way === 1 }" @click="way = 1">
          <tl-icon name="file-text" :size="40" :color="way === 1 ? '#ffffff' : '#2B4ACB'" />
          <text class="hw__way-text" :class="{ active: way === 1 }">上传PDF</text>
        </view>
      </view>

      <!-- 已选文件 -->
      <view class="hw__file" v-for="(f, i) in uploaded" :key="i" @click="preview(f)">
        <tl-icon name="file-text" :size="30" color="#2B4ACB" />
        <text class="hw__file-name">{{ fileName(f) }}</text>
        <tl-icon name="check-circle" :size="28" color="#22A06B" />
      </view>

      <view class="btn-blue" style="margin-top:32rpx;" @click="upload">上传作业</view>
    </view>

    <!-- 提交状态 -->
    <view class="card" style="margin-bottom:40rpx;">
      <view class="t-title">提交状态</view>
      <view class="hw__status">
        <view class="hw__status-icon" :class="{ done: submitted }">
          <tl-icon :name="submitted ? 'check' : 'clock'" :size="40" color="#ffffff" />
        </view>
        <view style="margin-left:22rpx;">
          <view class="hw__status-title">{{ reviewed ? '已批改' : (submitted ? '已提交' : '尚未提交') }}</view>
          <view class="t-sub" style="margin-top:6rpx;">{{ submitted ? (reviewed ? '老师已完成批改，查看下方批语' : '等待老师批改') : '请在截止时间前完成提交' }}</view>
        </view>
      </view>
      <!-- 批改结果 -->
      <view class="hw__remark" v-if="reviewed && hw.remark">
        <text class="hw__remark-label">老师批语</text>
        <text class="hw__remark-text">{{ hw.remark }}</text>
      </view>
    </view>
  </view>
</template>

<script>
import { fetchHomework, submitHomework } from '@/api/student.js'
import { uploadFile } from '@/utils/request.js'

export default {
  data() {
    return {
      way: 0,
      submitted: false,
      reviewed: false,
      uploading: false,
      uploaded: [],
      hw: {}
    }
  },
  onLoad(options) {
    this.loadData(options && options.lessonNo)
  },
  methods: {
    async loadData(lessonNo) {
      try {
        const data = await fetchHomework(lessonNo)
        this.hw = data
        this.submitted = data.submitStatus === '已提交'
        this.reviewed = data.reviewStatus === '已批改'
        this.uploaded = data.attachments || []
      } catch (e) {
        // 未登录等异常由请求层统一处理
      }
    },
    async doSubmit(files) {
      try {
        await submitHomework(this.hw.id, files)
        this.uploaded = files
        this.submitted = true
        uni.showToast({ title: '作业已提交', icon: 'success' })
      } catch (e) {
        // 异常由请求层统一提示
      }
    },
    /** 选择本地文件 → 逐个上传 MinIO 拿 URL → 提交作业 */
    async uploadAndSubmit(tempPaths) {
      if (this.uploading) {
        return
      }
      this.uploading = true
      uni.showLoading({ title: '上传中...', mask: true })
      try {
        const urls = []
        for (const path of tempPaths) {
          const data = await uploadFile(path, 'homework')
          urls.push(data.url)
        }
        uni.hideLoading()
        await this.doSubmit(urls)
      } catch (e) {
        uni.hideLoading()
        // 上传/提交异常已由请求层统一提示
      } finally {
        this.uploading = false
      }
    },
    upload() {
      if (this.way === 0) {
        uni.chooseImage({
          count: 3,
          success: (res) => {
            this.uploadAndSubmit(res.tempFilePaths)
          }
        })
      } else {
        // 从聊天会话选择 PDF 文件（微信小程序限制，无法直接读本地磁盘）
        uni.chooseMessageFile({
          count: 1,
          type: 'file',
          extension: ['pdf'],
          success: (res) => {
            this.uploadAndSubmit(res.tempFiles.map((f) => f.path))
          }
        })
      }
    },
    /** 附件展示名：URL 取最后一段，兼容历史数据的纯文件名 */
    fileName(f) {
      const s = String(f || '')
      return s.includes('/') ? s.substring(s.lastIndexOf('/') + 1) : s
    },
    preview(f) {
      const s = String(f || '')
      if (/\.(jpg|jpeg|png|gif|webp|bmp)$/i.test(s)) {
        uni.previewImage({ urls: this.uploaded.filter((u) => /\.(jpg|jpeg|png|gif|webp|bmp)$/i.test(u)), current: s })
      }
    }
  }
}
</script>

<style scoped>
.hw__icon {
  width: 84rpx;
  height: 84rpx;
  background: #EAF0FF;
  border-radius: 22rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}
.hw__req {
  margin-top: 8rpx;
}
.hw__req-text {
  font-size: 28rpx;
  color: #1F2A44;
  line-height: 1.7;
  margin-top: 12rpx;
}
.hw__deadline {
  display: flex;
  align-items: center;
  margin-top: 22rpx;
}
.hw__deadline-text {
  font-size: 26rpx;
  color: #F2622B;
  margin-left: 10rpx;
}

.hw__ways {
  display: flex;
  margin-top: 26rpx;
}
.hw__way {
  flex: 1;
  height: 150rpx;
  background: #EAF0FF;
  border-radius: 24rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}
.hw__way + .hw__way {
  margin-left: 22rpx;
}
.hw__way.active {
  background: #2B4ACB;
}
.hw__way-text {
  font-size: 26rpx;
  color: #2B4ACB;
  font-weight: 600;
  margin-top: 12rpx;
}
.hw__way-text.active {
  color: #ffffff;
}

.hw__file {
  display: flex;
  align-items: center;
  background: #F5F7FB;
  border-radius: 18rpx;
  padding: 22rpx 24rpx;
  margin-top: 20rpx;
}
.hw__file-name {
  flex: 1;
  font-size: 26rpx;
  color: #1F2A44;
  margin-left: 14rpx;
}

.hw__status {
  display: flex;
  align-items: center;
  margin-top: 26rpx;
}
.hw__status-icon {
  width: 88rpx;
  height: 88rpx;
  border-radius: 50%;
  background: #F2622B;
  display: flex;
  align-items: center;
  justify-content: center;
}
.hw__status-icon.done {
  background: #22A06B;
}
.hw__status-title {
  font-size: 30rpx;
  font-weight: 700;
  color: #1F2A44;
}
.hw__remark {
  margin-top: 22rpx;
  background: #F0FAF4;
  border-radius: 16rpx;
  padding: 20rpx;
  display: flex;
  flex-direction: column;
}
.hw__remark-label {
  font-size: 24rpx;
  color: #2E9E63;
  font-weight: 600;
}
.hw__remark-text {
  font-size: 26rpx;
  color: #33415C;
  margin-top: 8rpx;
  line-height: 1.6;
}
</style>
