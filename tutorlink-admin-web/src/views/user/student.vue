<template>
  <div>
    <PageHeader />

    <!-- 筛选栏 -->
    <div class="panel-card filter-bar">
      <el-input v-model="keyword" placeholder="搜索昵称/手机号" clearable class="filter-input" :prefix-icon="Search" />
      <el-select v-model="gradeFilter" placeholder="年级" clearable class="filter-select">
        <el-option v-for="g in gradeOptions" :key="g" :label="g" :value="g" />
      </el-select>
      <el-select v-model="statusFilter" placeholder="状态" clearable class="filter-select">
        <el-option label="正常" value="正常" />
        <el-option label="禁用" value="禁用" />
      </el-select>
      <el-button type="primary" :icon="Search" @click="onSearch">查询</el-button>
      <el-button :icon="Refresh" @click="resetFilter">重置</el-button>
    </div>

    <!-- 学生列表 -->
    <div class="panel-card">
      <div class="panel-header">
        <span class="panel-title">学生列表</span>
        <span class="total-tip">共 {{ total }} 名学生</span>
      </div>
      <el-table v-loading="loading" :data="list" style="width: 100%">
        <el-table-column label="头像" width="70">
          <template #default="{ row }">
            <el-avatar :size="36" :style="{ background: '#3b6ef5' }">{{ row.nickname.charAt(0) }}</el-avatar>
          </template>
        </el-table-column>
        <el-table-column prop="nickname" label="昵称" min-width="100" />
        <el-table-column prop="phone" label="手机号" min-width="120" />
        <el-table-column prop="school" label="学校" min-width="120" />
        <el-table-column prop="grade" label="年级" min-width="90" />
        <el-table-column prop="registerTime" label="注册时间" min-width="160" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === '正常' ? 'success' : 'danger'" effect="light">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" align="center">
          <template #default="{ row }">
            <el-link type="primary" :underline="false" @click="openDetail(row)">查看详情</el-link>
            <el-link type="primary" :underline="false" class="op-link" @click="onEdit(row)">编辑</el-link>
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

    <!-- 学生详情抽屉 -->
    <el-drawer v-model="detailVisible" title="学生详情" size="480px">
      <template v-if="current">
        <div class="detail-section">
          <div class="detail-title">基础信息</div>
          <el-descriptions :column="2" border size="small">
            <el-descriptions-item label="姓名">{{ current.name }}</el-descriptions-item>
            <el-descriptions-item label="年龄">{{ current.age }}岁</el-descriptions-item>
            <el-descriptions-item label="学校">{{ current.school }}</el-descriptions-item>
            <el-descriptions-item label="年级">{{ current.grade }}</el-descriptions-item>
            <el-descriptions-item label="联系方式" :span="2">{{ current.phone }}</el-descriptions-item>
          </el-descriptions>
        </div>

        <div class="detail-section">
          <div class="detail-title">学习数据</div>
          <div class="study-stats">
            <div class="study-stat">
              <div class="study-value">{{ current.boughtCourses }}</div>
              <div class="study-label">购买课程</div>
            </div>
            <div class="study-stat">
              <div class="study-value">{{ current.studyHours }}h</div>
              <div class="study-label">学习时长</div>
            </div>
            <div class="study-stat">
              <div class="study-value">{{ current.finishedCourses }}</div>
              <div class="study-label">完成课程</div>
            </div>
          </div>
          <div class="score-list">
            <div class="score-title">成绩记录</div>
            <div v-for="s in current.scores" :key="s.subject" class="score-item">
              <span class="score-subject">{{ s.subject }}</span>
              <span>{{ s.score }}</span>
            </div>
          </div>
        </div>

        <div class="detail-section">
          <div class="detail-title">消费记录</div>
          <div class="study-stats">
            <div class="study-stat">
              <div class="study-value">{{ current.orderCount }}</div>
              <div class="study-label">订单数量</div>
            </div>
            <div class="study-stat">
              <div class="study-value orange">{{ current.totalSpent }}</div>
              <div class="study-label">消费金额</div>
            </div>
          </div>
          <div class="score-title">最近订单</div>
          <el-table :data="current.recentOrders" size="small">
            <el-table-column prop="course" label="课程" min-width="140" show-overflow-tooltip />
            <el-table-column prop="amount" label="金额" width="80" />
            <el-table-column prop="time" label="时间" width="100" />
          </el-table>
        </div>
      </template>
    </el-drawer>

    <!-- 编辑弹窗 -->
    <el-dialog v-model="editVisible" title="编辑学生" width="440px">
      <el-form v-if="editForm" label-width="80px">
        <el-form-item label="昵称"><el-input v-model="editForm.nickname" /></el-form-item>
        <el-form-item label="手机号"><el-input v-model="editForm.phone" /></el-form-item>
        <el-form-item label="学校"><el-input v-model="editForm.school" /></el-form-item>
        <el-form-item label="年级">
          <el-select v-model="editForm.grade" style="width: 100%">
            <el-option v-for="g in gradeOptions" :key="g" :label="g" :value="g" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editVisible = false">取消</el-button>
        <el-button type="primary" @click="saveEdit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Refresh } from '@element-plus/icons-vue'
import PageHeader from '@/components/PageHeader.vue'
import { userApi } from '@/api'

type StudentRow = Record<string, any>

const list = ref<StudentRow[]>([])
const total = ref(0)
const page = ref(1)
const pageSize = 10
const loading = ref(false)
const keyword = ref('')
const gradeFilter = ref('')
const statusFilter = ref('')

const gradeOptions = ['一年级', '三年级', '四年级', '五年级', '初一', '初二', '初三', '高一', '高二', '高三']

const loadData = async () => {
  loading.value = true
  try {
    const data = await userApi.students({
      page: page.value,
      pageSize,
      keyword: keyword.value.trim() || undefined,
      grade: gradeFilter.value || undefined,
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
  gradeFilter.value = ''
  statusFilter.value = ''
  onSearch()
}

// 详情
const detailVisible = ref(false)
const current = ref<StudentRow | null>(null)
const openDetail = (row: StudentRow) => {
  current.value = row
  detailVisible.value = true
}

// 编辑
const editVisible = ref(false)
const editForm = ref<StudentRow | null>(null)
const onEdit = (row: StudentRow) => {
  editForm.value = { ...row }
  editVisible.value = true
}
const saveEdit = async () => {
  if (editForm.value) {
    await userApi.updateStudent(editForm.value.id, editForm.value)
    await loadData()
  }
  editVisible.value = false
  ElMessage.success('保存成功')
}

// 禁用/启用
const toggleStatus = async (row: StudentRow) => {
  const next = row.status === '正常' ? '禁用' : '正常'
  await userApi.studentStatus(row.id, next)
  row.status = next
  ElMessage.success(`已${next === '正常' ? '启用' : '禁用'}该学生账号`)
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

.study-stats {
  display: flex;
  gap: 12px;
  margin-bottom: 14px;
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

.score-title {
  font-size: 13px;
  font-weight: 600;
  color: #606266;
  margin-bottom: 8px;
}

.score-item {
  display: flex;
  justify-content: space-between;
  font-size: 13px;
  color: #606266;
  padding: 7px 10px;
  background: #f7f8fa;
  border-radius: 6px;
  margin-bottom: 6px;
}

.score-subject {
  font-weight: 600;
  color: #303133;
}
</style>
