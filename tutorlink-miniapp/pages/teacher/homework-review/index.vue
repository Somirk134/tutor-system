<template>
  <view class="page">
    <tl-navbar title="作业批改" />

    <!-- 统计 -->
    <view class="card stat">
      <view class="stat__item">
        <text class="t-sub">待批改</text>
        <text class="stat__num" style="color:#E5484D;">{{ stats.pending }}</text>
      </view>
      <view class="stat__item">
        <text class="t-sub">已批改</text>
        <text class="stat__num" style="color:#2E9E63;">{{ stats.reviewed }}</text>
      </view>
      <view class="stat__item">
        <text class="t-sub">待提交</text>
        <text class="stat__num">{{ stats.waiting }}</text>
      </view>
    </view>

    <!-- 页签 -->
    <view class="tabs">
      <view
        class="tabs__item"
        v-for="(t, i) in tabs"
        :key="i"
        :class="{ active: current === i }"
        @click="onTab(i)"
      >{{ t }}</view>
    </view>

    <!-- 作业列表 -->
    <view class="card hw" v-for="hw in list" :key="hw.id">
      <view class="flex-between">
        <text class="t-title" style="font-size:29rpx;">{{ hw.course }}</text>
        <text class="tag" :class="hw.statusCls" style="margin-right:0;">{{ hw.status }}</text>
      </view>
      <view class="t-sub" style="margin-top:8rpx;">学生：{{ hw.student }} · {{ hw.lessonNo }}</view>
      <view class="t-sub" style="margin-top:8rpx;">要求：{{ hw.requirement }}</view>
      <view class="t-sub" v-if="hw.submitTime" style="margin-top:8rpx;">提交时间:{{ hw.submitTime }}</view>

      <!-- 提交附件 -->
      <view class="hw__files" v-if="hw.attachments && hw.attachments.length">
        <view class="hw__file" v-for="(f, fi) in hw.attachments" :key="fi" @click="preview(f)">
          <tl-icon name="file" :size="26" color="#2B4ACB" />
          <text class="hw__file-name">{{ fileName(f) }}</text>
        </view>
      </view>

      <!-- 已批改：显示批语 -->
      <view class="hw__remark" v-if="hw.status === '已批改'">
        <text class="hw__remark-label">我的批语</text>
        <text class="hw__remark-text">{{ hw.remark }}</text>
      </view>

      <!-- 待批改：展开批改表单 -->
      <template v-else-if="hw.status === '待批改'">
        <view v-if="editingId === hw.id" class="hw__form">
          <textarea
            class="hw__input"
            v-model="remark"
            placeholder="请输入批语，如：完成认真，第3题注意计算步骤"
            :maxlength="200"
          />
          <view class="hw__actions">
            <view class="hw__btn hw__btn--ghost" @click="cancelEdit">取消</view>
            <view class="hw__btn hw__btn--primary" @click="submitReview(hw)">{{ submitting ? '提交中...' : '提交批改' }}</view>
          </view>
        </view>
        <view v-else class="btn-primary" style="margin-top:20rpx;" @click="startEdit(hw)">批改作业</view>
      </template>
    </view>

    <view class="empty" v-if="!list.length">
      <text class="t-sub">暂无{{ tabs[current] === '全部' ? '' : tabs[current] }}作业</text>
    </view>
  </view>
</template>

<script>
import { fetchTeacherHomeworks, reviewTeacherHomework } from '@/api/teacher.js'

export default {
  data() {
    return {
      current: 0,
      tabs: ['全部', '待批改', '已批改', '待提交'],
      stats: { pending: 0, reviewed: 0, waiting: 0 },
      list: [],
      editingId: null,
      remark: '',
      submitting: false
    }
  },
  onShow() {
    this.loadData()
  },
  methods: {
    async loadData() {
      try {
        const data = await fetchTeacherHomeworks(this.tabs[this.current])
        this.stats = data.stats || this.stats
        this.list = data.list || []
      } catch (e) {
        // 请求层已统一提示
      }
    },
    onTab(i) {
      this.current = i
      this.editingId = null
      this.loadData()
    },
    startEdit(hw) {
      this.editingId = hw.id
      this.remark = ''
    },
    cancelEdit() {
      this.editingId = null
      this.remark = ''
    },
    async submitReview(hw) {
      if (this.submitting) return
      if (!this.remark.trim()) {
        uni.showToast({ title: '请填写批语', icon: 'none' })
        return
      }
      this.submitting = true
      try {
        await reviewTeacherHomework(hw.id, this.remark.trim())
        uni.showToast({ title: '批改完成', icon: 'success' })
        this.editingId = null
        this.remark = ''
        this.loadData()
      } catch (e) {
        // 请求层已统一提示
      } finally {
        this.submitting = false
      }
    },
    fileName(f) {
      if (!f) return ''
      const clean = String(f).split('?')[0]
      return clean.substring(clean.lastIndexOf('/') + 1) || f
    },
    preview(f) {
      const url = String(f)
      if (/^https?:\/\//.test(url)) {
        if (/\.(png|jpe?g|gif|webp|bmp)$/i.test(url.split('?')[0])) {
          uni.previewImage({ urls: [url] })
        } else {
          uni.setClipboardData({
            data: url,
            success: () => uni.showToast({ title: '链接已复制', icon: 'none' })
          })
        }
      }
    }
  }
}
</script>

<style scoped>
.stat {
  display: flex;
  margin-top: 24rpx;
}
.stat__item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
}
.stat__num {
  font-size: 48rpx;
  font-weight: 700;
  color: #122A54;
  margin-top: 10rpx;
}

.tabs {
  display: flex;
  padding: 0 32rpx 16rpx;
}
.tabs__item {
  font-size: 26rpx;
  color: #8A94A6;
  margin-right: 44rpx;
  padding-bottom: 12rpx;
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
  bottom: 0;
  width: 40rpx;
  height: 6rpx;
  border-radius: 3rpx;
  background: #122A54;
}

.hw__files {
  margin-top: 16rpx;
}
.hw__file {
  display: flex;
  align-items: center;
  background: #F4F7FC;
  border-radius: 16rpx;
  padding: 16rpx 20rpx;
  margin-top: 12rpx;
}
.hw__file-name {
  font-size: 24rpx;
  color: #2B4ACB;
  margin-left: 12rpx;
  word-break: break-all;
}

.hw__remark {
  margin-top: 16rpx;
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

.hw__form {
  margin-top: 20rpx;
}
.hw__input {
  width: 100%;
  box-sizing: border-box;
  height: 160rpx;
  background: #F4F7FC;
  border-radius: 16rpx;
  padding: 20rpx;
  font-size: 26rpx;
  color: #122A54;
}
.hw__actions {
  display: flex;
  margin-top: 20rpx;
}
.hw__btn {
  flex: 1;
  height: 76rpx;
  border-radius: 38rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 27rpx;
}
.hw__btn--ghost {
  border: 2rpx solid #D5DDEB;
  color: #55617A;
  margin-right: 20rpx;
}
.hw__btn--primary {
  background: #122A54;
  color: #ffffff;
}

.empty {
  padding: 80rpx 0;
  display: flex;
  justify-content: center;
}
</style>
