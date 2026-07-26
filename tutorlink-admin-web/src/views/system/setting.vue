<template>
  <div>
    <PageHeader />

    <div class="setting-grid">
      <!-- 基础信息 -->
      <div class="panel-card">
        <div class="panel-header">
          <span class="panel-title">基础信息</span>
        </div>
        <el-form label-width="110px" class="setting-form">
          <el-form-item label="平台名称"><el-input v-model="form.platformName" /></el-form-item>
          <el-form-item label="平台Logo">
            <el-upload action="#" :auto-upload="false" :show-file-list="false">
              <el-button :icon="Upload">上传Logo</el-button>
            </el-upload>
            <span class="upload-tip">{{ form.platformLogo }}</span>
          </el-form-item>
          <el-form-item label="客服电话"><el-input v-model="form.servicePhone" /></el-form-item>
          <el-form-item label="客服时间"><el-input v-model="form.serviceTime" /></el-form-item>
        </el-form>
      </div>

      <!-- 交易配置 -->
      <div class="panel-card">
        <div class="panel-header">
          <span class="panel-title">交易配置</span>
        </div>
        <el-form label-width="140px" class="setting-form">
          <el-form-item label="平台服务费率">
            <el-input-number v-model="form.serviceFeeRate" :min="0" :max="100" />
            <span class="unit">%</span>
          </el-form-item>
          <el-form-item label="最低提现金额">
            <el-input-number v-model="form.withdrawMin" :min="0" :step="50" />
            <span class="unit">元</span>
          </el-form-item>
          <el-form-item label="提现手续费率">
            <el-input-number v-model="form.withdrawFeeRate" :min="0" :max="10" :step="0.1" :precision="1" />
            <span class="unit">%</span>
          </el-form-item>
          <el-form-item label="订单自动确认">
            <el-input-number v-model="form.autoConfirmDays" :min="1" :max="15" />
            <span class="unit">天（课程结束后）</span>
          </el-form-item>
          <el-form-item label="退款审核时限">
            <el-input-number v-model="form.refundAuditDays" :min="1" :max="7" />
            <span class="unit">天</span>
          </el-form-item>
        </el-form>
      </div>

      <!-- 通知配置 -->
      <div class="panel-card">
        <div class="panel-header">
          <span class="panel-title">通知配置</span>
        </div>
        <el-form label-width="140px" class="setting-form">
          <el-form-item label="教师审核通知">
            <el-switch v-model="form.teacherAuditNotice" />
            <span class="switch-tip">新教师提交认证时通知审核员</span>
          </el-form-item>
          <el-form-item label="课程审核通知">
            <el-switch v-model="form.courseAuditNotice" />
            <span class="switch-tip">新课程提交审核时通知审核员</span>
          </el-form-item>
          <el-form-item label="订单消息通知">
            <el-switch v-model="form.orderNotice" />
            <span class="switch-tip">订单状态变更时推送消息</span>
          </el-form-item>
        </el-form>
      </div>

      <!-- 系统维护 -->
      <div class="panel-card">
        <div class="panel-header">
          <span class="panel-title">系统维护</span>
        </div>
        <el-form label-width="140px" class="setting-form">
          <el-form-item label="维护模式">
            <el-switch v-model="form.maintenanceMode" />
            <span class="switch-tip warning-tip">开启后小程序端将显示维护页面</span>
          </el-form-item>
        </el-form>
      </div>
    </div>

    <div class="save-bar panel-card">
      <el-button @click="reset">还原</el-button>
      <el-button type="primary" :icon="Check" @click="save">保存设置</el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Upload, Check } from '@element-plus/icons-vue'
import PageHeader from '@/components/PageHeader.vue'
import { systemApi } from '@/api'

const form = ref<Record<string, any>>({})

const loadData = async () => {
  form.value = await systemApi.settings()
}

onMounted(loadData)

const save = async () => {
  await systemApi.updateSettings(form.value)
  ElMessage.success('系统设置已保存')
}

const reset = async () => {
  await loadData()
  ElMessage.info('已还原为上次保存的配置')
}
</script>

<style scoped>
.setting-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
  margin-bottom: 16px;
}

.setting-form {
  max-width: 480px;
}

.unit {
  margin-left: 8px;
  font-size: 13px;
  color: #909399;
}

.upload-tip {
  margin-left: 10px;
  font-size: 12px;
  color: #909399;
}

.switch-tip {
  margin-left: 12px;
  font-size: 12px;
  color: #909399;
}

.warning-tip {
  color: #f59a23;
}

.save-bar {
  display: flex;
  justify-content: center;
  gap: 12px;
}

@media (max-width: 1200px) {
  .setting-grid {
    grid-template-columns: 1fr;
  }
}
</style>
