<template>
  <div>
    <PageHeader />

    <!-- 筛选栏 -->
    <div class="panel-card filter-bar">
      <el-input v-model="keyword" placeholder="搜索提现单号/教师" clearable class="filter-input" :prefix-icon="Search" />
      <el-select v-model="statusFilter" placeholder="提现状态" clearable class="filter-select">
        <el-option v-for="s in ['待审核', '待打款', '已打款', '已拒绝']" :key="s" :label="s" :value="s" />
      </el-select>
      <el-button type="primary" :icon="Search" @click="onSearch">查询</el-button>
      <el-button :icon="Refresh" @click="resetFilter">重置</el-button>
      <span class="pending-tip">待审核 <b>{{ pendingCount }}</b> 笔</span>
    </div>

    <!-- 提现列表 -->
    <div class="panel-card">
      <div class="panel-header">
        <span class="panel-title">教师提现申请</span>
        <span class="total-tip">共 {{ total }} 条申请</span>
      </div>
      <el-table v-loading="loading" :data="list" style="width: 100%">
        <el-table-column prop="withdrawNo" label="提现单号" min-width="150" />
        <el-table-column prop="teacher" label="教师" min-width="90" />
        <el-table-column prop="amount" label="提现金额" min-width="110" />
        <el-table-column prop="bankCard" label="到账银行卡" min-width="170" />
        <el-table-column prop="applyTime" label="申请时间" min-width="160" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <span class="status-tag" :style="tagStyle(row.status)">{{ row.status }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="170" align="center">
          <template #default="{ row }">
            <template v-if="row.status === '待审核'">
              <el-link type="primary" :underline="false" @click="approve(row)">审核通过</el-link>
              <el-link type="danger" :underline="false" class="op-link" @click="reject(row)">拒绝</el-link>
            </template>
            <el-link v-else-if="row.status === '待打款'" type="success" :underline="false" @click="pay(row)">确认打款</el-link>
            <span v-else class="done-text">已处理</span>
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
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh } from '@element-plus/icons-vue'
import PageHeader from '@/components/PageHeader.vue'
import { withdrawTagMap } from '@/mock/finance'
import { financeApi } from '@/api'

type WithdrawRow = Record<string, any>

const list = ref<WithdrawRow[]>([])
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
    const data = await financeApi.withdrawals({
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
  const data = await financeApi.withdrawals({ page: 1, pageSize: 1, status: '待审核' })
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
  const t = withdrawTagMap[status]
  return t ? { color: t.color, background: t.bg } : {}
}

// 审核通过
const approve = (row: WithdrawRow) => {
  ElMessageBox.confirm(`确定通过 ${row.teacher} 的提现申请（${row.amount}）吗？`, '审核确认', { type: 'warning' })
    .then(async () => {
      await financeApi.approveWithdrawal(row.id)
      row.status = '待打款'
      loadPendingCount()
      ElMessage.success('审核通过，等待打款')
    })
    .catch(() => {})
}

// 拒绝
const reject = (row: WithdrawRow) => {
  ElMessageBox.prompt('请输入拒绝原因', '拒绝提现', {
    inputPlaceholder: '如：账户信息有误',
    inputValidator: (v: string) => (v && v.trim() ? true : '请填写拒绝原因')
  })
    .then(async ({ value }) => {
      await financeApi.rejectWithdrawal(row.id, value.trim())
      row.status = '已拒绝'
      loadPendingCount()
      ElMessage.success('已拒绝该提现申请')
    })
    .catch(() => {})
}

// 确认打款
const pay = (row: WithdrawRow) => {
  ElMessageBox.confirm(`确认已向「${row.bankCard}」打款 ${row.amount} 吗？`, '打款确认', { type: 'warning' })
    .then(async () => {
      await financeApi.payWithdrawal(row.id)
      row.status = '已打款'
      ElMessage.success('打款完成')
    })
    .catch(() => {})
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
  width: 240px;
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

.op-link {
  margin-left: 10px;
}

.done-text {
  font-size: 12px;
  color: #c0c4cc;
}

.pager-wrap {
  display: flex;
  justify-content: flex-end;
  padding-top: 16px;
}
</style>
