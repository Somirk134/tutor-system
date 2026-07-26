<template>
  <div>
    <PageHeader />

    <!-- 筛选栏 -->
    <div class="panel-card filter-bar">
      <el-input v-model="keyword" placeholder="搜索流水号/关联单号" clearable class="filter-input" :prefix-icon="Search" />
      <el-select v-model="typeFilter" placeholder="交易类型" clearable class="filter-select">
        <el-option v-for="t in billTypeOptions.filter((o) => o !== '全部')" :key="t" :label="t" :value="t" />
      </el-select>
      <el-date-picker v-model="dateRange" type="daterange" range-separator="至" start-placeholder="开始日期" end-placeholder="结束日期" class="filter-date" />
      <el-button type="primary" :icon="Search" @click="onSearch">查询</el-button>
      <el-button :icon="Refresh" @click="resetFilter">重置</el-button>
      <el-button type="success" plain :icon="Download" @click="exportBills">导出对账</el-button>
    </div>

    <!-- 流水列表 -->
    <div class="panel-card">
      <div class="panel-header">
        <span class="panel-title">交易流水</span>
        <span class="total-tip">共 {{ total }} 条流水</span>
      </div>
      <el-table v-loading="loading" :data="list" style="width: 100%">
        <el-table-column prop="billNo" label="流水号" min-width="150" />
        <el-table-column prop="orderNo" label="关联单号" min-width="150" />
        <el-table-column label="交易类型" width="120">
          <template #default="{ row }">
            <el-tag :type="typeTag(row.type)" effect="light">{{ row.type }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="金额" min-width="120">
          <template #default="{ row }">
            <span :class="row.amount.startsWith('+') ? 'amount-in' : 'amount-out'">{{ row.amount }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="time" label="交易时间" min-width="170" />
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
import { ElMessage } from 'element-plus'
import { Search, Refresh, Download } from '@element-plus/icons-vue'
import PageHeader from '@/components/PageHeader.vue'
import { billTypeOptions } from '@/mock/finance'
import { financeApi } from '@/api'

type BillRow = Record<string, any>

const list = ref<BillRow[]>([])
const total = ref(0)
const page = ref(1)
const pageSize = 10
const loading = ref(false)
const keyword = ref('')
const typeFilter = ref('')
const dateRange = ref<[Date, Date] | null>(null)

const loadData = async () => {
  loading.value = true
  try {
    const data = await financeApi.bills({
      page: page.value,
      pageSize,
      keyword: keyword.value.trim() || undefined,
      type: typeFilter.value || undefined
    })
    list.value = data.list
    total.value = data.total
  } finally {
    loading.value = false
  }
}

onMounted(loadData)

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
  typeFilter.value = ''
  dateRange.value = null
  onSearch()
}

const typeTag = (type: string) => {
  const map: Record<string, string> = {
    课程收入: 'success',
    平台服务费: 'primary',
    教师提现: 'warning',
    订单退款: 'danger'
  }
  return map[type] || 'info'
}

const exportBills = () => {
  ElMessage.success('对账单导出任务已创建，稍后可下载')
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

.filter-date {
  width: 260px;
}

.total-tip {
  font-size: 13px;
  color: #909399;
}

.amount-in {
  color: #16b777;
  font-weight: 600;
}

.amount-out {
  color: #f04c4c;
  font-weight: 600;
}

.pager-wrap {
  display: flex;
  justify-content: flex-end;
  padding-top: 16px;
}
</style>
