<template>
  <div>
    <PageHeader />

    <!-- 筛选栏 -->
    <div class="panel-card filter-bar">
      <el-input v-model="keyword" placeholder="搜索公告标题" clearable class="filter-input" :prefix-icon="Search" />
      <el-select v-model="typeFilter" placeholder="公告类型" clearable class="filter-select">
        <el-option v-for="t in noticeTypeOptions" :key="t" :label="t" :value="t" />
      </el-select>
      <el-select v-model="statusFilter" placeholder="状态" clearable class="filter-select">
        <el-option label="已发布" value="已发布" />
        <el-option label="草稿" value="草稿" />
      </el-select>
      <el-button type="primary" :icon="Search" @click="onSearch">查询</el-button>
      <el-button :icon="Refresh" @click="resetFilter">重置</el-button>
      <el-button type="primary" :icon="Plus" class="add-btn" @click="onAdd">发布公告</el-button>
    </div>

    <!-- 公告列表 -->
    <div class="panel-card">
      <div class="panel-header">
        <span class="panel-title">公告列表</span>
        <span class="total-tip">共 {{ total }} 条公告</span>
      </div>
      <el-table v-loading="loading" :data="list" style="width: 100%">
        <el-table-column label="标题" min-width="240" show-overflow-tooltip>
          <template #default="{ row }">
            <el-tag v-if="row.top" type="danger" size="small" effect="dark" class="top-tag">置顶</el-tag>
            {{ row.title }}
          </template>
        </el-table-column>
        <el-table-column label="类型" width="110">
          <template #default="{ row }">
            <el-tag :type="typeTag(row.type)" effect="light">{{ row.type }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="publisher" label="发布人" width="100" />
        <el-table-column prop="publishTime" label="发布时间" min-width="160" />
        <el-table-column label="状态" width="85">
          <template #default="{ row }">
            <el-tag :type="row.status === '已发布' ? 'success' : 'info'" effect="light">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="210" align="center">
          <template #default="{ row }">
            <el-link type="primary" :underline="false" @click="onEdit(row)">编辑</el-link>
            <el-link type="warning" :underline="false" class="op-link" @click="toggleTop(row)">
              {{ row.top ? '取消置顶' : '置顶' }}
            </el-link>
            <el-link v-if="row.status === '草稿'" type="success" :underline="false" class="op-link" @click="publish(row)">发布</el-link>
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

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="560px">
      <el-form label-width="80px">
        <el-form-item label="公告标题"><el-input v-model="form.title" placeholder="请输入公告标题" /></el-form-item>
        <el-form-item label="公告类型">
          <el-select v-model="form.type" style="width: 100%">
            <el-option v-for="t in noticeTypeOptions" :key="t" :label="t" :value="t" />
          </el-select>
        </el-form-item>
        <el-form-item label="公告内容"><el-input v-model="form.content" type="textarea" :rows="5" placeholder="请输入公告内容" /></el-form-item>
        <el-form-item label="是否置顶"><el-switch v-model="form.top" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button plain @click="save('草稿')">存为草稿</el-button>
        <el-button type="primary" @click="save('已发布')">发布</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
import PageHeader from '@/components/PageHeader.vue'
import { noticeTypeOptions } from '@/constants'
import { contentApi } from '@/api'

const route = useRoute()

type Notice = Record<string, any>

const list = ref<Notice[]>([])
const total = ref(0)
const page = ref(1)
const pageSize = 10
const loading = ref(false)
const keyword = ref('')
const typeFilter = ref('')
const statusFilter = ref('')

const loadData = async () => {
  loading.value = true
  try {
    const data = await contentApi.notices({
      page: page.value,
      pageSize,
      keyword: keyword.value.trim() || undefined,
      type: typeFilter.value || undefined,
      status: statusFilter.value || undefined
    })
    list.value = data.list
    total.value = data.total
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadData()
  // 从数据概览“发布公告”跳转时自动弹出新建弹窗
  if (route.query.action === 'create') {
    onAdd()
  }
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
  typeFilter.value = ''
  statusFilter.value = ''
  onSearch()
}

const typeTag = (type: string) => {
  const map: Record<string, string> = { 平台公告: 'primary', 活动通知: 'warning', 系统消息: 'info' }
  return map[type] || 'info'
}

// 新增/编辑
const dialogVisible = ref(false)
const dialogTitle = ref('发布公告')
const editTarget = ref<Notice | null>(null)
const form = ref({ title: '', type: '平台公告', content: '', top: false })

const onAdd = () => {
  dialogTitle.value = '发布公告'
  editTarget.value = null
  form.value = { title: '', type: '平台公告', content: '', top: false }
  dialogVisible.value = true
}

const onEdit = (row: Notice) => {
  dialogTitle.value = '编辑公告'
  editTarget.value = row
  form.value = { title: row.title, type: row.type, content: row.content, top: row.top }
  dialogVisible.value = true
}

const save = async (status: string) => {
  if (!form.value.title.trim()) {
    ElMessage.warning('请输入公告标题')
    return
  }
  if (editTarget.value) {
    await contentApi.updateNotice(editTarget.value.id, { ...form.value, status })
  } else {
    await contentApi.createNotice({ ...form.value, status })
  }
  await loadData()
  dialogVisible.value = false
  ElMessage.success(status === '已发布' ? '公告已发布' : '已保存为草稿')
}

// 置顶
const toggleTop = async (row: Notice) => {
  await contentApi.topNotice(row.id, !row.top)
  row.top = !row.top
  ElMessage.success(row.top ? '已置顶' : '已取消置顶')
}

// 发布草稿
const publish = async (row: Notice) => {
  await contentApi.publishNotice(row.id)
  await loadData()
  ElMessage.success('公告已发布')
}

// 删除
const onDelete = (row: Notice) => {
  ElMessageBox.confirm(`确定删除公告「${row.title}」吗？`, '删除确认', { type: 'warning' })
    .then(async () => {
      await contentApi.deleteNotice(row.id)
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
  width: 240px;
}

.filter-select {
  width: 120px;
}

.add-btn {
  margin-left: auto;
}

.total-tip {
  font-size: 13px;
  color: #909399;
}

.top-tag {
  margin-right: 6px;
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
