<template>
  <div>
    <PageHeader />

    <div class="panel-card">
      <div class="panel-header">
        <span class="panel-title">科目分类管理</span>
        <el-button type="primary" :icon="Plus" @click="onAdd()">新增分类</el-button>
      </div>

      <el-table v-loading="loading" :data="tree" row-key="id" default-expand-all style="width: 100%">
        <el-table-column prop="name" label="分类名称" min-width="180" />
        <el-table-column prop="sort" label="排序" width="80" align="center" />
        <el-table-column prop="courseCount" label="课程数量" width="110" align="center">
          <template #default="{ row }">
            <span class="count-text">{{ row.courseCount.toLocaleString() }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === '启用' ? 'success' : 'info'" effect="light">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="230" align="center">
          <template #default="{ row }">
            <el-link v-if="!row.parentId" type="primary" :underline="false" @click="onAdd(row)">添加科目</el-link>
            <el-link type="primary" :underline="false" class="op-link" @click="onEdit(row)">编辑</el-link>
            <el-link
              :type="row.status === '启用' ? 'warning' : 'success'"
              :underline="false"
              class="op-link"
              @click="toggleStatus(row)"
            >
              {{ row.status === '启用' ? '停用' : '启用' }}
            </el-link>
            <el-link type="danger" :underline="false" class="op-link" @click="onDelete(row)">删除</el-link>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="420px">
      <el-form label-width="80px">
        <el-form-item label="上级分类">
          <el-input :model-value="form.parentName || '无（学段分类）'" disabled />
        </el-form-item>
        <el-form-item label="分类名称"><el-input v-model="form.name" placeholder="请输入分类名称" /></el-form-item>
        <el-form-item label="排序"><el-input-number v-model="form.sort" :min="1" /></el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio value="启用">启用</el-radio>
            <el-radio value="停用">停用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import PageHeader from '@/components/PageHeader.vue'
import { courseApi } from '@/api'

interface CategoryNode {
  id: number
  name: string
  sort: number
  status: string
  courseCount: number
  parentId?: number
  parentName?: string
  children?: CategoryNode[]
}

const tree = ref<CategoryNode[]>([])
const loading = ref(false)

const loadData = async () => {
  loading.value = true
  try {
    const data = await courseApi.categories()
    // 后端返回学段-科目两级树，补充 parentName 供弹窗展示
    tree.value = (data as CategoryNode[]).map((c) => ({
      ...c,
      children: c.children?.map((child) => ({ ...child, parentId: c.id, parentName: c.name }))
    }))
  } finally {
    loading.value = false
  }
}

onMounted(loadData)

const dialogVisible = ref(false)
const dialogTitle = ref('新增分类')
const form = ref<CategoryNode>({ id: 0, name: '', sort: 1, status: '启用', courseCount: 0 })
const editTarget = ref<CategoryNode | null>(null)

const onAdd = (parent?: CategoryNode) => {
  dialogTitle.value = parent ? `添加科目（${parent.name}）` : '新增分类'
  editTarget.value = null
  form.value = {
    id: 0, name: '', sort: 1, status: '启用', courseCount: 0,
    parentId: parent?.id, parentName: parent?.name
  }
  dialogVisible.value = true
}

const onEdit = (row: CategoryNode) => {
  dialogTitle.value = '编辑分类'
  editTarget.value = row
  form.value = { ...row }
  dialogVisible.value = true
}

const save = async () => {
  if (!form.value.name.trim()) {
    ElMessage.warning('请输入分类名称')
    return
  }
  const payload = {
    name: form.value.name,
    sort: form.value.sort,
    status: form.value.status,
    parentId: form.value.parentId ?? 0
  }
  if (editTarget.value) {
    await courseApi.updateCategory(editTarget.value.id, payload)
  } else {
    await courseApi.createCategory(payload)
  }
  await loadData()
  dialogVisible.value = false
  ElMessage.success('保存成功')
}

const toggleStatus = async (row: CategoryNode) => {
  const next = row.status === '启用' ? '停用' : '启用'
  await courseApi.updateCategory(row.id, { name: row.name, sort: row.sort, status: next, parentId: row.parentId ?? 0 })
  row.status = next
  ElMessage.success(`已${next}该分类`)
}

const onDelete = (row: CategoryNode) => {
  ElMessageBox.confirm(`确定删除分类「${row.name}」吗？`, '删除确认', { type: 'warning' })
    .then(async () => {
      await courseApi.deleteCategory(row.id)
      await loadData()
      ElMessage.success('删除成功')
    })
    .catch(() => {})
}
</script>

<style scoped>
.count-text {
  font-weight: 600;
  color: #303133;
}

.op-link {
  margin-left: 10px;
}
</style>
