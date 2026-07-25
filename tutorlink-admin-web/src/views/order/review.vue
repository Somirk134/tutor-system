<template>
  <div>
    <PageHeader />

    <!-- 筛选栏 -->
    <div class="panel-card filter-bar">
      <el-input v-model="keyword" placeholder="搜索用户/教师/课程" clearable class="filter-input" :prefix-icon="Search" />
      <el-select v-model="ratingFilter" placeholder="评分" clearable class="filter-select">
        <el-option v-for="r in [5, 4, 3, 2, 1]" :key="r" :label="`${r}星`" :value="r" />
      </el-select>
      <el-select v-model="statusFilter" placeholder="状态" clearable class="filter-select">
        <el-option label="正常" value="正常" />
        <el-option label="已标记" value="已标记" />
      </el-select>
      <el-button type="primary" :icon="Search">查询</el-button>
      <el-button :icon="Refresh" @click="resetFilter">重置</el-button>
    </div>

    <!-- 评价列表 -->
    <div class="panel-card">
      <div class="panel-header">
        <span class="panel-title">评价列表</span>
        <span class="total-tip">共 {{ filteredList.length }} 条评价</span>
      </div>
      <el-table :data="filteredList" style="width: 100%">
        <el-table-column label="评价用户" min-width="110">
          <template #default="{ row }">
            {{ row.user }}
            <el-tag size="small" effect="plain" class="role-tag">{{ row.role }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="teacher" label="被评教师" min-width="90" />
        <el-table-column prop="course" label="课程" min-width="160" show-overflow-tooltip />
        <el-table-column label="评分" width="140">
          <template #default="{ row }">
            <el-rate :model-value="row.rating" disabled size="small" />
          </template>
        </el-table-column>
        <el-table-column prop="content" label="评价内容" min-width="220" show-overflow-tooltip>
          <template #default="{ row }">
            <span :class="{ 'marked-text': row.status === '已标记' }">{{ row.content }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="time" label="评价时间" min-width="160" />
        <el-table-column label="状态" width="85">
          <template #default="{ row }">
            <el-tag :type="row.status === '正常' ? 'success' : 'danger'" effect="light">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="130" align="center">
          <template #default="{ row }">
            <el-link type="primary" :underline="false" @click="openDetail(row)">查看</el-link>
            <el-link v-if="row.status === '已标记'" type="danger" :underline="false" class="op-link" @click="onDelete(row)">删除</el-link>
            <el-link v-else type="warning" :underline="false" class="op-link" @click="markReview(row)">标记</el-link>
          </template>
        </el-table-column>
      </el-table>
      <div class="pager-wrap">
        <el-pagination background layout="total, prev, pager, next" :total="filteredList.length" :page-size="10" />
      </div>
    </div>

    <!-- 评价详情 -->
    <el-drawer v-model="detailVisible" title="评价详情" size="420px">
      <template v-if="current">
        <div class="review-detail-head">
          <el-avatar :size="44" :style="{ background: '#3b6ef5' }">{{ current.user.charAt(0) }}</el-avatar>
          <div>
            <div class="review-user-name">{{ current.user }}（{{ current.role }}）</div>
            <el-rate :model-value="current.rating" disabled size="small" />
          </div>
        </div>
        <el-descriptions :column="1" border size="small">
          <el-descriptions-item label="被评教师">{{ current.teacher }}</el-descriptions-item>
          <el-descriptions-item label="课程">{{ current.course }}</el-descriptions-item>
          <el-descriptions-item label="评价内容">{{ current.content }}</el-descriptions-item>
          <el-descriptions-item label="评价时间">{{ current.time }}</el-descriptions-item>
          <el-descriptions-item label="教师回复">{{ current.reply || '暂无回复' }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="current.status === '正常' ? 'success' : 'danger'" effect="light" size="small">{{ current.status }}</el-tag>
          </el-descriptions-item>
        </el-descriptions>
      </template>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh } from '@element-plus/icons-vue'
import PageHeader from '@/components/PageHeader.vue'
import { reviews } from '@/mock/orders'

const list = ref(reviews.map((r) => ({ ...r })))
const keyword = ref('')
const ratingFilter = ref<number | ''>('')
const statusFilter = ref('')

const filteredList = computed(() =>
  list.value.filter((r) => {
    const kw = keyword.value.trim()
    if (kw && !r.user.includes(kw) && !r.teacher.includes(kw) && !r.course.includes(kw)) return false
    if (ratingFilter.value !== '' && r.rating !== ratingFilter.value) return false
    if (statusFilter.value && r.status !== statusFilter.value) return false
    return true
  })
)

const resetFilter = () => {
  keyword.value = ''
  ratingFilter.value = ''
  statusFilter.value = ''
}

// 详情
const detailVisible = ref(false)
const current = ref<(typeof reviews)[number] | null>(null)
const openDetail = (row: (typeof reviews)[number]) => {
  current.value = row
  detailVisible.value = true
}

// 标记不当评价
const markReview = (row: (typeof reviews)[number]) => {
  ElMessageBox.confirm('确定将该评价标记为不当内容吗？', '标记确认', { type: 'warning' })
    .then(() => {
      row.status = '已标记'
      ElMessage.success('已标记该评价')
    })
    .catch(() => {})
}

// 删除不当评价
const onDelete = (row: (typeof reviews)[number]) => {
  ElMessageBox.confirm('确定删除该不当评价吗？删除后不可恢复。', '删除确认', { type: 'warning' })
    .then(() => {
      list.value = list.value.filter((r) => r.id !== row.id)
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
  width: 240px;
}

.filter-select {
  width: 110px;
}

.total-tip {
  font-size: 13px;
  color: #909399;
}

.role-tag {
  margin-left: 4px;
}

.marked-text {
  color: #f04c4c;
}

.op-link {
  margin-left: 10px;
}

.pager-wrap {
  display: flex;
  justify-content: flex-end;
  padding-top: 16px;
}

.review-detail-head {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
}

.review-user-name {
  font-size: 15px;
  font-weight: 600;
  color: #1f2d3d;
  margin-bottom: 4px;
}
</style>
