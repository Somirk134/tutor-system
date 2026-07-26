<template>
  <div>
    <PageHeader />

    <!-- 筛选栏 -->
    <div class="panel-card filter-bar">
      <el-input v-model="keyword" placeholder="搜索昵称/手机号" clearable class="filter-input" :prefix-icon="Search" />
      <el-select v-model="statusFilter" placeholder="状态" clearable class="filter-select">
        <el-option label="正常" value="正常" />
        <el-option label="禁用" value="禁用" />
      </el-select>
      <el-button type="primary" :icon="Search" @click="onSearch">查询</el-button>
      <el-button :icon="Refresh" @click="resetFilter">重置</el-button>
    </div>

    <!-- 家长列表 -->
    <div class="panel-card">
      <div class="panel-header">
        <span class="panel-title">家长列表</span>
        <span class="total-tip">共 {{ total }} 名家长</span>
      </div>
      <el-table v-loading="loading" :data="list" style="width: 100%">
        <el-table-column label="头像" width="70">
          <template #default="{ row }">
            <el-avatar :size="36" :style="{ background: '#f59a23' }">{{ row.nickname.charAt(0) }}</el-avatar>
          </template>
        </el-table-column>
        <el-table-column prop="nickname" label="昵称" min-width="100" />
        <el-table-column prop="phone" label="手机号" min-width="120" />
        <el-table-column prop="childrenCount" label="孩子数量" width="90" align="center" />
        <el-table-column prop="totalSpent" label="消费金额" min-width="110" />
        <el-table-column prop="registerTime" label="注册时间" min-width="160" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === '正常' ? 'success' : 'danger'" effect="light">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" align="center">
          <template #default="{ row }">
            <el-link type="primary" :underline="false" @click="openDetail(row)">查看详情</el-link>
            <el-link
              :type="row.status === '正常' ? 'danger' : 'success'"
              :underline="false"
              class="op-link"
              @click="toggleStatus(row)"
            >
              {{ row.status === '正常' ? '禁用' : '启用' }}
            </el-link>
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

    <!-- 家长详情抽屉 -->
    <el-drawer v-model="detailVisible" title="家长详情" size="480px">
      <template v-if="current">
        <div class="detail-section">
          <div class="detail-title">基础信息</div>
          <el-descriptions :column="2" border size="small">
            <el-descriptions-item label="昵称">{{ current.nickname }}</el-descriptions-item>
            <el-descriptions-item label="手机号">{{ current.phone }}</el-descriptions-item>
            <el-descriptions-item label="注册时间" :span="2">{{ current.registerTime }}</el-descriptions-item>
          </el-descriptions>
        </div>

        <div class="detail-section">
          <div class="detail-title">孩子信息</div>
          <div v-for="child in current.children" :key="child.name" class="child-card">
            <div class="child-head">
              <el-avatar :size="32" :style="{ background: '#3b6ef5' }">{{ child.name.charAt(0) }}</el-avatar>
              <div>
                <div class="child-name">{{ child.name }}</div>
                <div class="child-meta">{{ child.age }}岁 · {{ child.grade }}</div>
              </div>
            </div>
            <div class="child-study">{{ child.study }}</div>
          </div>
        </div>

        <div class="detail-section">
          <div class="detail-title">消费情况</div>
          <div class="study-stats">
            <div class="study-stat">
              <div class="study-value">{{ current.orderCount }}</div>
              <div class="study-label">订单数量</div>
            </div>
            <div class="study-stat">
              <div class="study-value">{{ current.boughtCourses }}</div>
              <div class="study-label">购买课程</div>
            </div>
            <div class="study-stat">
              <div class="study-value orange">{{ current.totalSpent }}</div>
              <div class="study-label">消费金额</div>
            </div>
          </div>
        </div>
      </template>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Refresh } from '@element-plus/icons-vue'
import PageHeader from '@/components/PageHeader.vue'
import { userApi } from '@/api'

type ParentRow = Record<string, any>

const list = ref<ParentRow[]>([])
const total = ref(0)
const page = ref(1)
const pageSize = 10
const loading = ref(false)
const keyword = ref('')
const statusFilter = ref('')

const loadData = async () => {
  loading.value = true
  try {
    const data = await userApi.parents({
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
  onSearch()
}

const detailVisible = ref(false)
const current = ref<ParentRow | null>(null)
const openDetail = (row: ParentRow) => {
  current.value = row
  detailVisible.value = true
}

const toggleStatus = async (row: ParentRow) => {
  const next = row.status === '正常' ? '禁用' : '正常'
  await userApi.parentStatus(row.id, next)
  row.status = next
  ElMessage.success(`已${next === '正常' ? '启用' : '禁用'}该家长账号`)
}
</script>

<style scoped>
.filter-bar {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
}

.filter-input {
  width: 220px;
}

.filter-select {
  width: 140px;
}

.total-tip {
  font-size: 13px;
  color: #909399;
}

.op-link {
  margin-left: 12px;
}

.pager-wrap {
  display: flex;
  justify-content: flex-end;
  padding-top: 16px;
}

.detail-section {
  margin-bottom: 24px;
}

.detail-title {
  font-size: 15px;
  font-weight: 600;
  color: #1f2d3d;
  margin-bottom: 12px;
  padding-left: 8px;
  border-left: 3px solid #3b6ef5;
}

.child-card {
  background: #f7f8fa;
  border-radius: 8px;
  padding: 12px;
  margin-bottom: 10px;
}

.child-head {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 8px;
}

.child-name {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
}

.child-meta {
  font-size: 12px;
  color: #909399;
}

.child-study {
  font-size: 13px;
  color: #606266;
}

.study-stats {
  display: flex;
  gap: 12px;
}

.study-stat {
  flex: 1;
  background: #f7f8fa;
  border-radius: 8px;
  text-align: center;
  padding: 14px 0;
}

.study-value {
  font-size: 18px;
  font-weight: 700;
  color: #1f2d3d;
}

.study-value.orange {
  color: #f59a23;
}

.study-label {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}
</style>
