<template>
  <view class="page-no-tab">
    <tl-navbar title="发布课程" right-icon="⊕" />

    <!-- 基础信息 -->
    <view class="card" style="margin-top:24rpx;">
      <view class="t-title">基础信息</view>
      <view class="form-item">
        <text class="form-item__label">课程名称</text>
        <input class="form-item__input" v-model="form.name" placeholder="请输入课程标题（不超过20字）" placeholder-class="ph" maxlength="20" />
      </view>
      <view class="form-item">
        <text class="form-item__label">学科分类</text>
        <view class="form-item__select" @click="pickSubject">
          <text :class="form.subject ? '' : 'ph'">{{ form.subject || '选择学科' }}</text>
          <text class="form-item__arrow">›</text>
        </view>
      </view>
      <view class="form-item">
        <text class="form-item__label">年级阶段</text>
        <view class="form-item__select" @click="pickGrade">
          <text :class="form.grade ? '' : 'ph'">{{ form.grade || '选择年级' }}</text>
          <text class="form-item__arrow">›</text>
        </view>
      </view>
      <view class="form-item">
        <text class="form-item__label">授课方式</text>
        <view class="opts">
          <view class="opts__item" :class="{ active: form.mode === '线上授课' }" @click="form.mode = '线上授课'">线上授课</view>
          <view class="opts__item" :class="{ active: form.mode === '线下授课' }" @click="form.mode = '线下授课'">线下授课</view>
        </view>
      </view>
      <view class="form-item">
        <text class="form-item__label">授课形式</text>
        <view class="opts">
          <view class="opts__item" :class="{ active: form.type === '一对一' }" @click="form.type = '一对一'">一对一</view>
          <view class="opts__item" :class="{ active: form.type === '小班课(2-5人)' }" @click="form.type = '小班课(2-5人)'">小班课(2-5人)</view>
        </view>
      </view>
      <view class="form-item">
        <text class="form-item__label">课时价格</text>
        <view class="price-row">
          <input class="form-item__input" v-model="form.price" placeholder="输入课时价格" placeholder-class="ph" type="digit" />
          <text class="price-row__unit">元/小时</text>
        </view>
      </view>
    </view>

    <!-- 课程详情 -->
    <view class="card">
      <view class="t-title">课程详情</view>
      <view class="form-item">
        <text class="form-item__label">课程封面</text>
        <view class="cover-box" @click="pickCover">
          <image v-if="form.cover" class="cover-box__img" :src="form.cover" mode="aspectFill" />
          <view v-else class="cover-box__empty">
            <tl-icon name="plus" :size="44" color="#A8B2C4" />
            <text class="cover-box__tip">{{ coverUploading ? '上传中...' : '上传封面图' }}</text>
          </view>
        </view>
      </view>
      <view class="form-item">
        <text class="form-item__label">课程简介</text>
        <textarea class="form-item__textarea" v-model="form.intro" placeholder="请输入课程简介（不超过200字）" placeholder-class="ph" maxlength="200" />
      </view>
      <view class="form-item">
        <text class="form-item__label">教学内容</text>
        <textarea class="form-item__textarea" v-model="form.content" placeholder="请输入教学内容" placeholder-class="ph" />
      </view>
    </view>

    <!-- 底部操作 -->
    <view class="footer">
      <view class="footer__draft" @click="saveDraft">保存草稿</view>
      <view class="footer__submit" @click="submit">提交审核</view>
      <view class="safe-bottom"></view>
    </view>
    <view style="height:140rpx;"></view>
  </view>
</template>

<script>
import { publishTeacherCourse } from '@/api/teacher.js'
import { uploadFile } from '@/utils/request.js'

export default {
  data() {
    return {
      subjects: ['高中数学', '初中数学', '高中英语', '初中英语', '高中物理', '竞赛数学'],
      grades: ['初一', '初二', '初三', '高一', '高二', '高三'],
      submitting: false,
      coverUploading: false,
      form: {
        name: '',
        subject: '',
        grade: '',
        mode: '线上授课',
        type: '一对一',
        price: '',
        intro: '',
        content: '',
        cover: ''
      }
    }
  },
  methods: {
    pickSubject() {
      uni.showActionSheet({
        itemList: this.subjects,
        success: (res) => {
          this.form.subject = this.subjects[res.tapIndex]
        }
      })
    },
    pickGrade() {
      uni.showActionSheet({
        itemList: this.grades,
        success: (res) => {
          this.form.grade = this.grades[res.tapIndex]
        }
      })
    },
    pickCover() {
      if (this.coverUploading) {
        return
      }
      uni.chooseImage({
        count: 1,
        success: async (res) => {
          this.coverUploading = true
          try {
            const data = await uploadFile(res.tempFilePaths[0], 'cover')
            this.form.cover = data.url
          } catch (e) {
            // 上传失败已由请求层统一提示
          } finally {
            this.coverUploading = false
          }
        }
      })
    },
    saveDraft() {
      uni.showToast({ title: '功能演示', icon: 'none' })
    },
    async submit() {
      if (!this.form.name) {
        uni.showToast({ title: '请输入课程名称', icon: 'none' })
        return
      }
      if (!this.form.price) {
        uni.showToast({ title: '请输入课时价格', icon: 'none' })
        return
      }
      if (this.submitting) {
        return
      }
      this.submitting = true
      try {
        await publishTeacherCourse({
          name: this.form.name,
          subject: this.form.subject,
          grade: this.form.grade,
          mode: this.form.mode + ' · ' + this.form.type,
          price: this.form.price,
          intro: this.form.intro || this.form.content,
          cover: this.form.cover
        })
        uni.showToast({ title: '已提交审核', icon: 'none' })
        setTimeout(() => {
          uni.navigateBack()
        }, 800)
      } catch (e) {
        // 请求层已统一提示
      } finally {
        this.submitting = false
      }
    }
  }
}
</script>

<style scoped>
.form-item {
  margin-top: 28rpx;
}
.form-item__label {
  font-size: 26rpx;
  color: #4A5568;
  display: block;
  margin-bottom: 14rpx;
}
.form-item__input {
  background: #F5F7FB;
  border-radius: 14rpx;
  height: 80rpx;
  padding: 0 24rpx;
  font-size: 26rpx;
  flex: 1;
}
.form-item__select {
  background: #F5F7FB;
  border-radius: 14rpx;
  height: 80rpx;
  padding: 0 24rpx;
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.form-item__arrow {
  color: #C9D3E6;
  font-size: 32rpx;
}
.form-item__textarea {
  background: #F5F7FB;
  border-radius: 14rpx;
  width: 100%;
  height: 160rpx;
  padding: 20rpx 24rpx;
  font-size: 26rpx;
}
.cover-box {
  width: 240rpx;
  height: 160rpx;
  background: #F5F7FB;
  border-radius: 14rpx;
  overflow: hidden;
}
.cover-box__img {
  width: 100%;
  height: 100%;
}
.cover-box__empty {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}
.cover-box__tip {
  font-size: 24rpx;
  color: #A8B2C4;
  margin-top: 10rpx;
}
.ph {
  color: #A8B2C4;
  font-size: 26rpx;
}

.opts {
  display: flex;
}
.opts__item {
  border: 2rpx solid #E3E8F2;
  color: #4A5568;
  border-radius: 14rpx;
  font-size: 26rpx;
  padding: 14rpx 32rpx;
  margin-right: 20rpx;
}
.opts__item.active {
  background: #EAF0FF;
  border-color: #2B4ACB;
  color: #2B4ACB;
  font-weight: 600;
}

.price-row {
  display: flex;
  align-items: center;
}
.price-row__unit {
  font-size: 26rpx;
  color: #8A94A6;
  margin-left: 20rpx;
  flex-shrink: 0;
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
.footer__draft {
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
.footer__submit {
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
