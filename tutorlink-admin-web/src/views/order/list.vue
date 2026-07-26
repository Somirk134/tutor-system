<template>
  <div>
    <PageHeader />

    <!-- 筛选栏 -->
    <div class="panel-card filter-bar">
      <el-input v-model="keyword" placeholder="搜索订单号/学生/教师" clearable class="filter-input" :prefix-icon="Search" />
      <el-select v-model="statusFilter" placeholder="订单状态" clearable class="filter-select">
        <el-option v-for="s in orderStatusOptions.filter((o) => o !== '全部')" :key="s" :label="s" :value="s" />
      </el-select>
      <el-date-picker v-model="dateRange" type="daterange" range-separator="至" start-placeholder="开始日期" end-placeholder="结束日期" class="filter-date" />
      <el-button type="primary" :icon="Search" @click="onSearch">查询</el-button>
      <el-button :icon="Refresh" @click="resetFilter">重置</el-button>
    </div>

    <!-- 订单列表 -->
    <div class="panel-card">
      <div class="panel-header">
        <span class="panel-title">订单列表</span>
        <span class="total-tip">共 {{ total }} 笔订单</span>
      </div>
      <el-table v-loading="loading" :data="list" style="width: 100%">
        <el-table-column prop="orderNo" label="订单号" min-width="150" />
        <el-table-column prop="student" label="学生" min-width="90" />
        <el-table-column prop="teacher" label="教师" min-width="90" />
        <el-table-column prop="course" label="课程" min-width="170" show-overflow-tooltip />
        <el-table-column prop="amount" label="金额" min-width="100" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <span class="status-tag" :style="tagStyle(row.status)">{{ row.status }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" min-width="160" />
        <el-table-column label="操作" width="130" align="center">
          <template #default="{ row }">
            <el-link type="primary" :underline="false" @click="openDetail(row)">详情</el-link>
            <el-link
              v-if="row.status === '待支付' || row.status === '待确认'"
              type="danger"
              :underline="false"
              class="op-link"
              @click="cancelOrder(row)"
            >取消订单</el-link>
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

    <!-- 订单详情抽屉 -->
    <el-drawer v-model="detailVisible" title="订单详情" size="460px">
      <template v-if="current">
        <div class="detail-section">
          <div class="detail-title">订单信息</div>
          <el-descriptions :column="1" border size="small">
            <el-descriptions-item label="订单号">{{ current.orderNo }}</el-descriptions-item>
            <el-descriptions-item label="订单状态">
              <span class="status-tag" :style="tagStyle(current.status)">{{ current.status }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="创建时间">{{ current.createTime }}</el-descriptions-item>
          </el-descriptions>
        </div>
        <div class="detail-section">
          <div class="detail-title">课程信息</div>
          <el-descriptions :column="1" border size="small">
            <el-descriptions-item label="课程名称">{{ current.course }}</el-descriptions-item>
            <el-descriptions-item label="授课教师">{{ current.teacher }}</el-descriptions-item>
            <el-descriptions-item label="课时数">{{ current.hours }}课时</el-descriptions-item>
            <el-descriptions-item label="上课时间">{{ current.classTime }}</el-descriptions-item>
          </el-descriptions>
        </div>
        <div class="detail-section">
          <div class="detail-title">用户信息</div>
          <el-descriptions :column="1" border size="small">
            <el-descriptions-item label="学生">{{ current.student }}</el-descriptions-item>
            <el-descriptions-item label="家长">{{ current.parent }}</el-descriptions-item>
          </el-descriptions>
        </div>
        <div class="detail-section">
          <div class="detail-title">支付信息</div>
          <el-descriptions :column="1" border size="small">
            <el-descriptions-item label="订单金额">
              <span class="amount-text">{{ current.amount }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="支付方式">{{ current.payWay }}</el-descriptions-item>
            <el-descriptions-item label="支付时间">{{ current.payTime }}</el-descriptions-item>
          </el-descriptions>
        </div>
      </template>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh } from '@element-plus/icons-vue'
import PageHeader from '@/components/PageHeader.vue'
import { orderStatusOptions, orderTagMap } from '@/constants'
import { orderApi } from '@/api'

type OrderRow = Record<string, any>

const list = ref<OrderRow[]>([])
const total = ref(0)
const page = ref(1)
const pageSize = 10
const loading = ref(false)
// 支持从数据概览“查看订单”携带订单号进入时直接筛选
const keyword = ref(String(useRoute().query.keyword || ''))
const statusFilter = ref('')
const dateRange = ref<[Date, Date] | null>(null)

const loadData = async () => {
  loading.value = true
  try {
    const data = await orderApi.list({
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
  statusFilter.value = ''
  dateRange.value = null
  onSearch()
}

const tagStyle = (status: string) => {
  const t = orderTagMap[status]
  return t ? { color: t.color, background: t.bg } : {}
}

// 详情
const detailVisible = ref(false)
const current = ref<OrderRow | null>(null)
const openDetail = (row: OrderRow) => {
  current.value = row
  detailVisible.value = true
}

// 取消订单
const cancelOrder = (row: OrderRow) => {
  ElMessageBox.confirm(`确定取消订单「${row.orderNo}」吗？`, '取消确认', { type: 'warning' })
    .then(async () => {
      await orderApi.cancel(row.id)
      row.status = '已取消'
      ElMessage.success('订单已取消')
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

.filter-date {
  width: 260px;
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

.amount-text {
  color: #f04c4c;
  font-weight: 700;
  font-size: 15px;
}
</style>
