<template>
  <div>
    <PageHeader />

    <!-- 筛选栏 -->
    <div class="panel-card filter-bar">
      <el-input v-model="keyword" placeholder="搜索课程名称/教师" clearable class="filter-input" :prefix-icon="Search" />
      <el-select v-model="statusFilter" placeholder="审核状态" clearable class="filter-select">
        <el-option v-for="s in ['待审核', '已上线', '已拒绝']" :key="s" :label="s" :value="s" />
      </el-select>
      <el-button type="primary" :icon="Search" @click="onSearch">查询</el-button>
      <el-button :icon="Refresh" @click="resetFilter">重置</el-button>
      <span class="pending-tip">待审核 <b>{{ pendingCount }}</b> 门</span>
    </div>

    <!-- 审核列表 -->
    <div class="panel-card">
      <div class="panel-header">
        <span class="panel-title">课程审核队列</span>
        <span class="total-tip">共 {{ total }} 条记录</span>
      </div>
      <el-table v-loading="loading" :data="list" style="width: 100%">
        <el-table-column prop="name" label="课程名称" min-width="180" show-overflow-tooltip />
        <el-table-column prop="teacher" label="提交教师" min-width="90" />
        <el-table-column prop="subject" label="科目" width="80" />
        <el-table-column prop="grade" label="年级" width="80" />
        <el-table-column prop="price" label="价格" min-width="100" />
        <el-table-column prop="hours" label="课时" width="70" align="center" />
        <el-table-column prop="submitTime" label="提交时间" min-width="160" />
        <el-table-column label="状态" width="95">
          <template #default="{ row }">
            <span class="status-tag" :style="tagStyle(row.status)">{{ row.status }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100" align="center">
          <template #default="{ row }">
            <el-link v-if="row.status === '待审核'" type="primary" :underline="false" @click="openAudit(row)">审核</el-link>
            <el-link v-else type="info" :underline="false" @click="openAudit(row)">查看</el-link>
          </template>
        </el-table-column>
      </el-table>
      <div class="pager-wrap">
        <el-pagination
          background
          layout="total, prev, pager, next"
          :total="total"
          :page-size="pageSize"
          :current-page="page"
          @current-change="onPageChange"
        />
      </div>
    </div>

    <!-- 审核弹窗 -->
    <el-dialog v-model="auditVisible" title="课程审核" width="560px">
      <template v-if="current">
        <div class="detail-section">
          <div class="detail-title">课程信息</div>
          <el-descriptions :column="2" border size="small">
            <el-descriptions-item label="课程名称" :span="2">{{ current.name }}</el-descriptions-item>
            <el-descriptions-item label="提交教师">{{ current.teacher }}</el-descriptions-item>
            <el-descriptions-item label="科目/年级">{{ current.subject }} / {{ current.grade }}</el-descriptions-item>
            <el-descriptions-item label="课程价格">{{ current.price }}</el-descriptions-item>
            <el-descriptions-item label="课时数量">{{ current.hours }}课时</el-descriptions-item>
            <el-descriptions-item label="课程介绍" :span="2">{{ current.intro }}</el-descriptions-item>
          </el-descriptions>
        </div>
        <div class="detail-section">
          <div class="detail-title">课程图片</div>
          <div class="cover-box">
            <el-image
              v-if="current.cover && /^https?:\/\//.test(current.cover)"
              :src="current.cover"
              :preview-src-list="[current.cover]"
              fit="cover"
              style="width: 120px; height: 80px; border-radius: 6px;"
            />
            <template v-else>
              <el-icon :size="30" color="#c0c4cc"><Picture /></el-icon>
              <span>{{ current.cover }}</span>
            </template>
          </div>
        </div>
        <div v-if="current.status === '待审核'" class="detail-section">
          <div class="detail-title">审核意见</div>
          <el-input v-model="auditRemark" type="textarea" :rows="3" placeholder="请输入审核意见（拒绝时必填）" />
        </div>
      </template>
      <template #footer>
        <template v-if="current && current.status === '待审核'">
          <el-button @click="auditVisible = false">取消</el-button>
          <el-button type="danger" plain @click="auditAction('已拒绝')">拒绝</el-button>
          <el-button type="primary" @click="auditAction('已上线')">审核通过并上线</el-button>
        </template>
        <el-button v-else @click="auditVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Refresh, Picture } from '@element-plus/icons-vue'
import PageHeader from '@/components/PageHeader.vue'
import { courseApi } from '@/api'

type AuditRow = Record<string, any>

const list = ref<AuditRow[]>([])
const total = ref(0)
const page = ref(1)
const pageSize = 10
const loading = ref(false)
const keyword = ref('')
const statusFilter = ref('')
const pendingCount = ref(0)

const loadData = async () => {
  loading.value = true
  try {
    const data = await courseApi.audits({
      page: page.value,
      pageSize,
      keyword: keyword.value.trim() || undefined,
      status: statusFilter.value || undefined
    })
    list.value = data.list
    total.value = data.total
  } finally {
    loading.value = false
  }
}

const loadPendingCount = async () => {
  const data = await courseApi.audits({ page: 1, pageSize: 1, status: '待审核' })
  pendingCount.value = data.total
}

onMounted(() => {
  loadData()
  loadPendingCount()
})

const onSearch = () => {
  page.value = 1
  loadData()
}

const onPageChange = (p: number) => {
  page.value = p
  loadData()
}

const resetFilter = () => {
  keyword.value = ''
  statusFilter.value = ''
  onSearch()
}

const tagStyle = (status: string) => {
  const map: Record<string, { color: string; background: string }> = {
    待审核: { color: '#f59a23', background: '#fef3e6' },
    已上线: { color: '#16b777', background: '#e6f8f0' },
    已拒绝: { color: '#f04c4c', background: '#fdeaea' }
  }
  return map[status]
}

// 审核
const auditVisible = ref(false)
const auditRemark = ref('')
const current = ref<AuditRow | null>(null)
const openAudit = (row: AuditRow) => {
  current.value = row
  auditRemark.value = ''
  auditVisible.value = true
}
const auditAction = async (result: string) => {
  if (!current.value) return
  if (result === '已拒绝' && !auditRemark.value.trim()) {
    ElMessage.warning('拒绝时请填写审核意见')
    return
  }
  if (result === '已上线') {
    await courseApi.approveAudit(current.value.id, auditRemark.value.trim())
  } else {
    await courseApi.rejectAudit(current.value.id, auditRemark.value.trim())
  }
  ElMessage.success(result === '已上线' ? '审核通过，课程已上线' : '已拒绝该课程')
  auditVisible.value = false
  await Promise.all([loadData(), loadPendingCount()])
}
</script>

<style scoped>
.filter-bar {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
  flex-wrap: wrap;
}

.filter-input {
  width: 220px;
}

.filter-select {
  width: 130px;
}

.pending-tip {
  margin-left: auto;
  font-size: 13px;
  color: #909399;
}

.pending-tip b {
  color: #f59a23;
  font-size: 16px;
}

.total-tip {
  font-size: 13px;
  color: #909399;
}

.status-tag {
  display: inline-block;
  font-size: 12px;
  padding: 3px 10px;
  border-radius: 4px;
  white-space: nowrap;
}

.pager-wrap {
  display: flex;
  justify-content: flex-end;
  padding-top: 16px;
}

.detail-section {
  margin-bottom: 20px;
}

.detail-title {
  font-size: 15px;
  font-weight: 600;
  color: #1f2d3d;
  margin-bottom: 12px;
  padding-left: 8px;
  border-left: 3px solid #3b6ef5;
}

.cover-box {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 18px;
  background: #f7f8fa;
  border-radius: 8px;
  color: #909399;
  font-size: 13px;
}
</style>
