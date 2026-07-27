<template>
  <div>
    <PageHeader />

    <!-- 筛选栏 -->
    <div class="panel-card filter-bar">
      <el-input v-model="keyword" placeholder="搜索教师/学生/课程/课堂编号" clearable class="filter-input" :prefix-icon="Search" />
      <el-select v-model="submitFilter" placeholder="提交状态" clearable class="filter-select">
        <el-option v-for="s in ['已提交', '未提交']" :key="s" :label="s" :value="s" />
      </el-select>
      <el-select v-model="reviewFilter" placeholder="批改状态" clearable class="filter-select">
        <el-option v-for="s in ['已批改', '待批改']" :key="s" :label="s" :value="s" />
      </el-select>
      <el-button type="primary" :icon="Search" @click="onSearch">查询</el-button>
      <el-button :icon="Refresh" @click="resetFilter">重置</el-button>
    </div>

    <!-- 作业列表 -->
    <div class="panel-card">
      <div class="panel-header">
        <span class="panel-title">作业列表</span>
        <span class="total-tip">共 {{ total }} 条记录</span>
      </div>
      <el-table v-loading="loading" :data="list" style="width: 100%">
        <el-table-column prop="lessonNo" label="课堂编号" width="140" />
        <el-table-column prop="course" label="课程" min-width="170" show-overflow-tooltip />
        <el-table-column prop="student" label="学生" min-width="90" />
        <el-table-column prop="teacher" label="教师" min-width="90" />
        <el-table-column prop="requirement" label="作业要求" min-width="220" show-overflow-tooltip />
        <el-table-column label="提交时间" min-width="150">
          <template #default="{ row }">
            <span v-if="row.submitTime">{{ row.submitTime }}</span>
            <span v-else class="empty-text">未提交</span>
          </template>
        </el-table-column>
        <el-table-column label="提交状态" width="95">
          <template #default="{ row }">
            <span class="status-tag" :style="tagStyle(row.submitStatus)">{{ row.submitStatus }}</span>
          </template>
        </el-table-column>
        <el-table-column label="批改状态" width="95">
          <template #default="{ row }">
            <span class="status-tag" :style="tagStyle(row.reviewStatus)">{{ row.reviewStatus }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="80" align="center">
          <template #default="{ row }">
            <el-link type="primary" :underline="false" @click="openDetail(row)">详情</el-link>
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

    <!-- 作业详情抽屉 -->
    <el-drawer v-model="detailVisible" title="作业详情" size="440px">
      <template v-if="current">
        <el-descriptions :column="1" border size="small" title="作业信息">
          <el-descriptions-item label="课堂编号">{{ current.lessonNo }}</el-descriptions-item>
          <el-descriptions-item label="课程">{{ current.course }}</el-descriptions-item>
          <el-descriptions-item label="学生">{{ current.student }}</el-descriptions-item>
          <el-descriptions-item label="教师">{{ current.teacher }}</el-descriptions-item>
          <el-descriptions-item label="作业要求">{{ current.requirement }}</el-descriptions-item>
        </el-descriptions>

        <el-descriptions :column="1" border size="small" title="提交与批改" class="drawer-section">
          <el-descriptions-item label="提交状态">
            <span class="status-tag" :style="tagStyle(current.submitStatus)">{{ current.submitStatus }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="提交时间">{{ current.submitTime || '未提交' }}</el-descriptions-item>
          <el-descriptions-item label="提交附件">
            <template v-if="current.attachments && current.attachments.length">
              <div v-for="(a, i) in current.attachments" :key="i">
                <el-link v-if="isUrl(a)" :href="a" target="_blank" type="primary">{{ fileName(a) }}</el-link>
                <span v-else>{{ a }}</span>
              </div>
            </template>
            <span v-else class="empty-text">暂无附件</span>
          </el-descriptions-item>
          <el-descriptions-item label="批改状态">
            <span class="status-tag" :style="tagStyle(current.reviewStatus)">{{ current.reviewStatus }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="批语">{{ current.remark || '暂无批语' }}</el-descriptions-item>
        </el-descriptions>

        <!-- 已提交且待批改时可录入批语 -->
        <div v-if="current.submitStatus === '已提交' && current.reviewStatus === '待批改'" class="review-box">
          <div class="review-title">批改作业</div>
          <el-input v-model="reviewRemark" type="textarea" :rows="4" placeholder="请输入批语" />
          <el-button type="primary" class="review-btn" :loading="reviewing" @click="submitReview">提交批改</el-button>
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
import { homeworkTagMap } from '@/constants'
import { teachingApi } from '@/api'

type HomeworkRow = Record<string, any>

const list = ref<HomeworkRow[]>([])
const total = ref(0)
const page = ref(1)
const pageSize = 10
const loading = ref(false)
const keyword = ref('')
const submitFilter = ref('')
const reviewFilter = ref('')

const loadData = async () => {
  loading.value = true
  try {
    const data = await teachingApi.homeworks({
      page: page.value,
      pageSize,
      keyword: keyword.value.trim() || undefined,
      submitStatus: submitFilter.value || undefined,
      reviewStatus: reviewFilter.value || undefined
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
  submitFilter.value = ''
  reviewFilter.value = ''
  onSearch()
}

const tagStyle = (status: string) => {
  const t = homeworkTagMap[status]
  return t ? { color: t.color, background: t.bg } : {}
}

// 附件展示：URL 显为可点击链接，兼容历史数据的纯文件名
const isUrl = (v: string) => /^https?:\/\//.test(v)
const fileName = (v: string) => (v.includes('/') ? v.substring(v.lastIndexOf('/') + 1) : v)

// 详情与批改
const detailVisible = ref(false)
const current = ref<HomeworkRow | null>(null)
const reviewRemark = ref('')
const reviewing = ref(false)

const openDetail = (row: HomeworkRow) => {
  current.value = row
  reviewRemark.value = ''
  detailVisible.value = true
}

const submitReview = async () => {
  if (!current.value) return
  if (!reviewRemark.value.trim()) {
    ElMessage.warning('请输入批语')
    return
  }
  reviewing.value = true
  try {
    await teachingApi.reviewHomework(current.value.id, reviewRemark.value.trim())
    ElMessage.success('批改已提交')
    detailVisible.value = false
    loadData()
  } finally {
    reviewing.value = false
  }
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

.empty-text {
  color: #c0c4cc;
}

.drawer-section {
  margin-top: 20px;
}

.review-box {
  margin-top: 20px;
}

.review-title {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 10px;
}

.review-btn {
  margin-top: 12px;
  width: 100%;
}

.pager-wrap {
  display: flex;
  justify-content: flex-end;
  padding-top: 16px;
}
</style>
