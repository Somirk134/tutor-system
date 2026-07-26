<template>
  <div>
    <PageHeader />

    <!-- 筛选栏 -->
    <div class="panel-card filter-bar">
      <el-input v-model="keyword" placeholder="搜索课程名称/教师" clearable class="filter-input" :prefix-icon="Search" />
      <el-select v-model="subjectFilter" placeholder="科目" clearable class="filter-select">
        <el-option v-for="s in subjectOptions" :key="s" :label="s" :value="s" />
      </el-select>
      <el-select v-model="gradeFilter" placeholder="年级" clearable class="filter-select">
        <el-option v-for="g in ['小学', '初中', '高中', '大学']" :key="g" :label="g" :value="g" />
      </el-select>
      <el-select v-model="statusFilter" placeholder="状态" clearable class="filter-select">
        <el-option v-for="s in ['待审核', '已上线', '已拒绝', '已下架']" :key="s" :label="s" :value="s" />
      </el-select>
      <el-button type="primary" :icon="Search" @click="onSearch">查询</el-button>
      <el-button :icon="Refresh" @click="resetFilter">重置</el-button>
    </div>

    <!-- 课程列表 -->
    <div class="panel-card">
      <div class="panel-header">
        <span class="panel-title">课程列表</span>
        <span class="total-tip">共 {{ total }} 门课程</span>
      </div>
      <el-table v-loading="loading" :data="list" style="width: 100%">
        <el-table-column prop="name" label="课程名称" min-width="180" show-overflow-tooltip />
        <el-table-column prop="teacher" label="教师" min-width="90" />
        <el-table-column prop="subject" label="科目" width="80" />
        <el-table-column prop="grade" label="年级" width="80" />
        <el-table-column prop="price" label="价格" min-width="100" />
        <el-table-column label="状态" width="95">
          <template #default="{ row }">
            <span class="status-tag" :style="tagStyle(row.status)">{{ row.status }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="publishTime" label="发布时间" min-width="160" />
        <el-table-column label="操作" width="230" align="center">
          <template #default="{ row }">
            <el-link type="primary" :underline="false" @click="openDetail(row)">查看</el-link>
            <el-link type="primary" :underline="false" class="op-link" @click="onEdit(row)">编辑</el-link>
            <el-link
              v-if="row.status === '已上线' || row.status === '已下架'"
              :type="row.status === '已上线' ? 'warning' : 'success'"
              :underline="false"
              class="op-link"
              @click="toggleShelf(row)"
            >
              {{ row.status === '已上线' ? '下架' : '上架' }}
            </el-link>
            <el-link type="danger" :underline="false" class="op-link" @click="onDelete(row)">删除</el-link>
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

    <!-- 课程详情 -->
    <el-drawer v-model="detailVisible" title="课程详情" size="440px">
      <template v-if="current">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="课程名称">{{ current.name }}</el-descriptions-item>
          <el-descriptions-item label="授课教师">{{ current.teacher }}</el-descriptions-item>
          <el-descriptions-item label="科目">{{ current.subject }}</el-descriptions-item>
          <el-descriptions-item label="适合年级">{{ current.grade }}</el-descriptions-item>
          <el-descriptions-item label="价格">{{ current.price }}</el-descriptions-item>
          <el-descriptions-item label="课时">{{ current.hours }}课时</el-descriptions-item>
          <el-descriptions-item label="授课方式">{{ current.mode }}</el-descriptions-item>
          <el-descriptions-item label="报名人数">{{ current.students }}人</el-descriptions-item>
          <el-descriptions-item label="状态">{{ current.status }}</el-descriptions-item>
          <el-descriptions-item label="发布时间">{{ current.publishTime }}</el-descriptions-item>
          <el-descriptions-item label="课程介绍">{{ current.intro }}</el-descriptions-item>
        </el-descriptions>
      </template>
    </el-drawer>

    <!-- 编辑弹窗 -->
    <el-dialog v-model="editVisible" title="编辑课程" width="480px">
      <el-form v-if="editForm" label-width="80px">
        <el-form-item label="课程名称"><el-input v-model="editForm.name" /></el-form-item>
        <el-form-item label="价格"><el-input v-model="editForm.price" /></el-form-item>
        <el-form-item label="课时"><el-input-number v-model="editForm.hours" :min="1" /></el-form-item>
        <el-form-item label="授课方式">
          <el-select v-model="editForm.mode" style="width: 100%">
            <el-option v-for="m in ['线上', '线下', '线上+线下']" :key="m" :label="m" :value="m" />
          </el-select>
        </el-form-item>
        <el-form-item label="课程介绍"><el-input v-model="editForm.intro" type="textarea" :rows="3" /></el-form-item>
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
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh } from '@element-plus/icons-vue'
import PageHeader from '@/components/PageHeader.vue'
import { courseApi } from '@/api'

type CourseRow = Record<string, any>

const list = ref<CourseRow[]>([])
const total = ref(0)
const page = ref(1)
const pageSize = 10
const loading = ref(false)
const keyword = ref('')
const subjectFilter = ref('')
const gradeFilter = ref('')
const statusFilter = ref('')

const subjectOptions = ['数学', '语文', '英语', '物理', '化学', '编程']

const loadData = async () => {
  loading.value = true
  try {
    const data = await courseApi.list({
      page: page.value,
      pageSize,
      keyword: keyword.value.trim() || undefined,
      subject: subjectFilter.value || undefined,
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
  subjectFilter.value = ''
  gradeFilter.value = ''
  statusFilter.value = ''
  onSearch()
}

const tagStyle = (status: string) => {
  const map: Record<string, { color: string; background: string }> = {
    待审核: { color: '#f59a23', background: '#fef3e6' },
    已上线: { color: '#16b777', background: '#e6f8f0' },
    已拒绝: { color: '#f04c4c', background: '#fdeaea' },
    已下架: { color: '#909399', background: '#f4f4f5' }
  }
  return map[status]
}

// 详情
const detailVisible = ref(false)
const current = ref<CourseRow | null>(null)
const openDetail = (row: CourseRow) => {
  current.value = row
  detailVisible.value = true
}

// 编辑
const editVisible = ref(false)
const editForm = ref<CourseRow | null>(null)
const onEdit = (row: CourseRow) => {
  editForm.value = { ...row }
  editVisible.value = true
}
const saveEdit = async () => {
  if (editForm.value) {
    await courseApi.update(editForm.value.id, editForm.value)
    await loadData()
  }
  editVisible.value = false
  ElMessage.success('保存成功')
}

// 上下架
const toggleShelf = async (row: CourseRow) => {
  const next = row.status === '已上线' ? '已下架' : '已上线'
  await courseApi.status(row.id, next)
  row.status = next
  ElMessage.success(`课程已${next === '已上线' ? '上架' : '下架'}`)
}

// 删除
const onDelete = (row: CourseRow) => {
  ElMessageBox.confirm(`确定删除课程「${row.name}」吗？`, '删除确认', { type: 'warning' })
    .then(async () => {
      await courseApi.remove(row.id)
      await loadData()
      ElMessage.success('删除成功')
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
  width: 220px;
}

.filter-select {
  width: 120px;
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
</style>
