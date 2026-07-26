<template>
  <div>
    <PageHeader />

    <!-- 筛选栏 -->
    <div class="panel-card filter-bar">
      <el-input v-model="keyword" placeholder="搜索教师/学生/课程" clearable class="filter-input" :prefix-icon="Search" />
      <el-select v-model="signFilter" placeholder="签到状态" clearable class="filter-select">
        <el-option v-for="s in ['已签到', '未签到', '待上课']" :key="s" :label="s" :value="s" />
      </el-select>
      <el-select v-model="finishFilter" placeholder="完成状态" clearable class="filter-select">
        <el-option v-for="s in ['已完成', '进行中', '未开始', '已取消']" :key="s" :label="s" :value="s" />
      </el-select>
      <el-button type="primary" :icon="Search" @click="onSearch">查询</el-button>
      <el-button :icon="Refresh" @click="resetFilter">重置</el-button>
    </div>

    <!-- 课堂记录列表 -->
    <div class="panel-card">
      <div class="panel-header">
        <span class="panel-title">课堂记录</span>
        <span class="total-tip">共 {{ total }} 条记录</span>
      </div>
      <el-table v-loading="loading" :data="list" style="width: 100%">
        <el-table-column prop="lessonNo" label="课堂编号" width="140" />
        <el-table-column prop="teacher" label="教师" min-width="90" />
        <el-table-column prop="student" label="学生" min-width="90" />
        <el-table-column prop="course" label="课程" min-width="170" show-overflow-tooltip />
        <el-table-column prop="classTime" label="上课时间" min-width="180" />
        <el-table-column prop="method" label="授课方式" width="95" />
        <el-table-column label="签到状态" width="95">
          <template #default="{ row }">
            <span class="status-tag" :style="tagStyle(row.signStatus)">{{ row.signStatus }}</span>
          </template>
        </el-table-column>
        <el-table-column label="完成状态" width="95">
          <template #default="{ row }">
            <span class="status-tag" :style="tagStyle(row.finishStatus)">{{ row.finishStatus }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="feedback" label="课后反馈" min-width="240" show-overflow-tooltip>
          <template #default="{ row }">
            <span v-if="row.feedback">{{ row.feedback }}</span>
            <span v-else class="empty-text">暂无反馈</span>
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

    <!-- 课堂档案抽屉 -->
    <el-drawer v-model="detailVisible" title="课堂档案" size="480px">
      <template v-if="current">
        <el-descriptions :column="1" border size="small" title="基本信息">
          <el-descriptions-item label="课堂编号">{{ current.lessonNo }}</el-descriptions-item>
          <el-descriptions-item label="教师">{{ current.teacher }}</el-descriptions-item>
          <el-descriptions-item label="学生">{{ current.student }}</el-descriptions-item>
          <el-descriptions-item label="课程">{{ current.course }}</el-descriptions-item>
          <el-descriptions-item label="上课时间">{{ current.classTime }}</el-descriptions-item>
          <el-descriptions-item label="签到状态">
            <span class="status-tag" :style="tagStyle(current.signStatus)">{{ current.signStatus }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="完成状态">
            <span class="status-tag" :style="tagStyle(current.finishStatus)">{{ current.finishStatus }}</span>
          </el-descriptions-item>
        </el-descriptions>

        <el-descriptions :column="1" border size="small" title="会议信息" class="drawer-section">
          <el-descriptions-item label="授课方式">{{ current.method }}</el-descriptions-item>
          <el-descriptions-item label="会议号">{{ current.meetingId }}</el-descriptions-item>
        </el-descriptions>

        <el-descriptions :column="1" border size="small" title="课堂记录" class="drawer-section">
          <template v-if="current.record">
            <el-descriptions-item label="本节内容">{{ current.record.content }}</el-descriptions-item>
            <el-descriptions-item label="课堂表现">
              <el-rate :model-value="current.record.rating" disabled />
            </el-descriptions-item>
            <el-descriptions-item label="老师点评">{{ current.record.comment }}</el-descriptions-item>
            <el-descriptions-item label="布置作业">{{ current.record.homework }}</el-descriptions-item>
          </template>
          <el-descriptions-item v-else label="课堂记录">
            <span class="empty-text">教师尚未填写</span>
          </el-descriptions-item>
        </el-descriptions>

        <el-descriptions :column="1" border size="small" title="资料与报告" class="drawer-section">
          <el-descriptions-item label="课堂资料">
            <template v-if="current.materials.length">
              <div v-for="(m, i) in current.materials" :key="i">{{ m }}</div>
            </template>
            <span v-else class="empty-text">暂无资料</span>
          </el-descriptions-item>
          <el-descriptions-item label="学习报告">
            <span class="status-tag" :style="tagStyle(current.reportStatus === '已生成' ? '已完成' : '未开始')">{{ current.reportStatus }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="课后反馈">{{ current.feedback || '暂无反馈' }}</el-descriptions-item>
        </el-descriptions>
      </template>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { Search, Refresh } from '@element-plus/icons-vue'
import PageHeader from '@/components/PageHeader.vue'
import { lessonTagMap } from '@/mock/teaching'
import { teachingApi } from '@/api'

type LessonRow = Record<string, any>

const list = ref<LessonRow[]>([])
const total = ref(0)
const page = ref(1)
const pageSize = 10
const loading = ref(false)
const keyword = ref('')
const signFilter = ref('')
const finishFilter = ref('')

const loadData = async () => {
  loading.value = true
  try {
    const data = await teachingApi.lessons({
      page: page.value,
      pageSize,
      keyword: keyword.value.trim() || undefined,
      signStatus: signFilter.value || undefined,
      finishStatus: finishFilter.value || undefined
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
  signFilter.value = ''
  finishFilter.value = ''
  onSearch()
}

const tagStyle = (status: string) => {
  const t = lessonTagMap[status]
  return t ? { color: t.color, background: t.bg } : {}
}

// 详情
const detailVisible = ref(false)
const current = ref<LessonRow | null>(null)
const openDetail = (row: LessonRow) => {
  current.value = row
  detailVisible.value = true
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

.pager-wrap {
  display: flex;
  justify-content: flex-end;
  padding-top: 16px;
}
</style>
