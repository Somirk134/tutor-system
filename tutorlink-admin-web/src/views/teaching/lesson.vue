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
      <el-button type="primary" :icon="Search">查询</el-button>
      <el-button :icon="Refresh" @click="resetFilter">重置</el-button>
    </div>

    <!-- 上课记录列表 -->
    <div class="panel-card">
      <div class="panel-header">
        <span class="panel-title">上课记录</span>
        <span class="total-tip">共 {{ filteredList.length }} 条记录</span>
      </div>
      <el-table :data="filteredList" style="width: 100%">
        <el-table-column prop="teacher" label="教师" min-width="90" />
        <el-table-column prop="student" label="学生" min-width="90" />
        <el-table-column prop="course" label="课程" min-width="170" show-overflow-tooltip />
        <el-table-column prop="classTime" label="上课时间" min-width="180" />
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
        <el-pagination background layout="total, prev, pager, next" :total="filteredList.length" :page-size="10" />
      </div>
    </div>

    <!-- 详情抽屉 -->
    <el-drawer v-model="detailVisible" title="上课记录详情" size="420px">
      <template v-if="current">
        <el-descriptions :column="1" border size="small">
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
          <el-descriptions-item label="课后反馈">{{ current.feedback || '暂无反馈' }}</el-descriptions-item>
        </el-descriptions>
      </template>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue'
import { Search, Refresh } from '@element-plus/icons-vue'
import PageHeader from '@/components/PageHeader.vue'
import { lessons, lessonTagMap } from '@/mock/teaching'

const list = ref(lessons.map((l) => ({ ...l })))
const keyword = ref('')
const signFilter = ref('')
const finishFilter = ref('')

const filteredList = computed(() =>
  list.value.filter((l) => {
    const kw = keyword.value.trim()
    if (kw && !l.teacher.includes(kw) && !l.student.includes(kw) && !l.course.includes(kw)) return false
    if (signFilter.value && l.signStatus !== signFilter.value) return false
    if (finishFilter.value && l.finishStatus !== finishFilter.value) return false
    return true
  })
)

const resetFilter = () => {
  keyword.value = ''
  signFilter.value = ''
  finishFilter.value = ''
}

const tagStyle = (status: string) => {
  const t = lessonTagMap[status]
  return t ? { color: t.color, background: t.bg } : {}
}

// 详情
const detailVisible = ref(false)
const current = ref<(typeof lessons)[number] | null>(null)
const openDetail = (row: (typeof lessons)[number]) => {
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

.pager-wrap {
  display: flex;
  justify-content: flex-end;
  padding-top: 16px;
}
</style>
