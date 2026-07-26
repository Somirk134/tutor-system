<template>
  <div>
    <PageHeader />

    <!-- 筛选栏 -->
    <div class="panel-card filter-bar">
      <el-input v-model="keyword" placeholder="搜索退款单号/订单号/用户" clearable class="filter-input" :prefix-icon="Search" />
      <el-select v-model="statusFilter" placeholder="退款状态" clearable class="filter-select">
        <el-option v-for="s in ['待审核', '已同意', '已退款', '已拒绝']" :key="s" :label="s" :value="s" />
      </el-select>
      <el-button type="primary" :icon="Search" @click="onSearch">查询</el-button>
      <el-button :icon="Refresh" @click="resetFilter">重置</el-button>
      <span class="pending-tip">待处理 <b>{{ pendingCount }}</b> 笔</span>
    </div>

    <!-- 退款列表 -->
    <div class="panel-card">
      <div class="panel-header">
        <span class="panel-title">退款申请列表</span>
        <span class="total-tip">共 {{ total }} 条申请</span>
      </div>
      <el-table v-loading="loading" :data="list" style="width: 100%">
        <el-table-column prop="refundNo" label="退款单号" min-width="150" />
        <el-table-column prop="orderNo" label="关联订单号" min-width="150" />
        <el-table-column prop="user" label="申请用户" min-width="90" />
        <el-table-column prop="teacher" label="教师" min-width="90" />
        <el-table-column prop="course" label="课程" min-width="160" show-overflow-tooltip />
        <el-table-column prop="amount" label="退款金额" min-width="100" />
        <el-table-column prop="applyTime" label="申请时间" min-width="160" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <span class="status-tag" :style="tagStyle(row.status)">{{ row.status }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100" align="center">
          <template #default="{ row }">
            <el-link v-if="row.status === '待审核'" type="primary" :underline="false" @click="openAudit(row)">处理</el-link>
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

    <!-- 退款处理弹窗 -->
    <el-dialog v-model="auditVisible" title="退款申请处理" width="520px">
      <template v-if="current">
        <el-descriptions :column="1" border size="small">
          <el-descriptions-item label="退款单号">{{ current.refundNo }}</el-descriptions-item>
          <el-descriptions-item label="关联订单号">{{ current.orderNo }}</el-descriptions-item>
          <el-descriptions-item label="申请用户">{{ current.user }}</el-descriptions-item>
          <el-descriptions-item label="教师">{{ current.teacher }}</el-descriptions-item>
          <el-descriptions-item label="课程">{{ current.course }}</el-descriptions-item>
          <el-descriptions-item label="退款金额">
            <span class="amount-text">{{ current.amount }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="退款原因">{{ current.reason }}</el-descriptions-item>
          <el-descriptions-item label="申请时间">{{ current.applyTime }}</el-descriptions-item>
          <el-descriptions-item label="当前状态">
            <span class="status-tag" :style="tagStyle(current.status)">{{ current.status }}</span>
          </el-descriptions-item>
        </el-descriptions>
        <div v-if="current.status === '待审核'" class="audit-remark">
          <el-input v-model="auditRemark" type="textarea" :rows="3" placeholder="请输入处理意见（拒绝时必填）" />
        </div>
      </template>
      <template #footer>
        <template v-if="current && current.status === '待审核'">
          <el-button @click="auditVisible = false">取消</el-button>
          <el-button type="danger" plain @click="auditAction('已拒绝')">拒绝退款</el-button>
          <el-button type="primary" @click="auditAction('已同意')">同意退款</el-button>
        </template>
        <el-button v-else @click="auditVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Refresh } from '@element-plus/icons-vue'
import PageHeader from '@/components/PageHeader.vue'
import { refundTagMap } from '@/mock/orders'
import { orderApi } from '@/api'

type RefundRow = Record<string, any>

const list = ref<RefundRow[]>([])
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
    const data = await orderApi.refunds({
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
  const data = await orderApi.refunds({ page: 1, pageSize: 1, status: '待审核' })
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
  const t = refundTagMap[status]
  return t ? { color: t.color, background: t.bg } : {}
}

// 处理
const auditVisible = ref(false)
const auditRemark = ref('')
const current = ref<RefundRow | null>(null)
const openAudit = (row: RefundRow) => {
  current.value = row
  auditRemark.value = ''
  auditVisible.value = true
}
const auditAction = async (result: string) => {
  if (!current.value) return
  if (result === '已拒绝' && !auditRemark.value.trim()) {
    ElMessage.warning('拒绝退款时请填写处理意见')
    return
  }
  if (result === '已同意') {
    await orderApi.approveRefund(current.value.id, auditRemark.value.trim())
  } else {
    await orderApi.rejectRefund(current.value.id, auditRemark.value.trim())
  }
  ElMessage.success(result === '已同意' ? '已同意退款，款项将原路退回' : '已拒绝该退款申请')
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
  width: 260px;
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
  color: #f04c4c;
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

.audit-remark {
  margin-top: 14px;
}

.amount-text {
  color: #f04c4c;
  font-weight: 700;
}
</style>
