<template>
  <div>
    <PageHeader />

    <div class="panel-card">
      <div class="panel-header">
        <span class="panel-title">轮播图管理</span>
        <el-button type="primary" :icon="Plus" @click="onAdd">新增轮播图</el-button>
      </div>

      <el-table v-loading="loading" :data="list" style="width: 100%">
        <el-table-column label="图片" width="120">
          <template #default="{ row }">
            <div class="banner-thumb">
              <el-icon :size="20" color="#c0c4cc"><Picture /></el-icon>
              <span class="banner-file">{{ row.image }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="title" label="标题" min-width="160" />
        <el-table-column prop="linkType" label="跳转类型" width="110" />
        <el-table-column prop="link" label="跳转链接" min-width="200" show-overflow-tooltip />
        <el-table-column prop="sort" label="排序" width="70" align="center" />
        <el-table-column label="展示时间" min-width="190">
          <template #default="{ row }">{{ row.startTime }} 至 {{ row.endTime }}</template>
        </el-table-column>
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === '已上线' ? 'success' : 'info'" effect="light">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="170" align="center">
          <template #default="{ row }">
            <el-link type="primary" :underline="false" @click="onEdit(row)">编辑</el-link>
            <el-link
              :type="row.status === '已上线' ? 'warning' : 'success'"
              :underline="false"
              class="op-link"
              @click="toggleStatus(row)"
            >
              {{ row.status === '已上线' ? '下线' : '上线' }}
            </el-link>
            <el-link type="danger" :underline="false" class="op-link" @click="onDelete(row)">删除</el-link>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form label-width="90px">
        <el-form-item label="标题"><el-input v-model="form.title" placeholder="请输入轮播图标题" /></el-form-item>
        <el-form-item label="图片">
          <el-upload action="#" :auto-upload="false" :show-file-list="false">
            <el-button :icon="Upload">上传图片</el-button>
          </el-upload>
          <span class="upload-tip">建议尺寸 750×300，{{ form.image || '未选择文件' }}</span>
        </el-form-item>
        <el-form-item label="跳转类型">
          <el-select v-model="form.linkType" style="width: 100%">
            <el-option v-for="t in ['活动页面', '课程详情', '教师列表', '外部链接']" :key="t" :label="t" :value="t" />
          </el-select>
        </el-form-item>
        <el-form-item label="跳转链接"><el-input v-model="form.link" placeholder="请输入跳转链接" /></el-form-item>
        <el-form-item label="排序"><el-input-number v-model="form.sort" :min="1" /></el-form-item>
        <el-form-item label="展示时间">
          <el-date-picker v-model="form.range" type="daterange" range-separator="至" start-placeholder="开始日期" end-placeholder="结束日期" style="width: 100%" />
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
import { Plus, Picture, Upload } from '@element-plus/icons-vue'
import PageHeader from '@/components/PageHeader.vue'
import { contentApi } from '@/api'

type Banner = Record<string, any>

const list = ref<Banner[]>([])
const loading = ref(false)

const loadData = async () => {
  loading.value = true
  try {
    list.value = await contentApi.banners()
  } finally {
    loading.value = false
  }
}

onMounted(loadData)

const dialogVisible = ref(false)
const dialogTitle = ref('新增轮播图')
const editTarget = ref<Banner | null>(null)
const form = ref({ title: '', image: '', linkType: '活动页面', link: '', sort: 1, range: null as [Date, Date] | null })

const onAdd = () => {
  dialogTitle.value = '新增轮播图'
  editTarget.value = null
  form.value = { title: '', image: '', linkType: '活动页面', link: '', sort: list.value.length + 1, range: null }
  dialogVisible.value = true
}

const onEdit = (row: Banner) => {
  dialogTitle.value = '编辑轮播图'
  editTarget.value = row
  form.value = { title: row.title, image: row.image, linkType: row.linkType, link: row.link, sort: row.sort, range: null }
  dialogVisible.value = true
}

const fmtDate = (d: Date) => `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`

const save = async () => {
  if (!form.value.title.trim()) {
    ElMessage.warning('请输入轮播图标题')
    return
  }
  const payload: Banner = {
    title: form.value.title,
    linkType: form.value.linkType,
    link: form.value.link,
    sort: form.value.sort
  }
  if (form.value.range) {
    payload.startTime = fmtDate(form.value.range[0])
    payload.endTime = fmtDate(form.value.range[1])
  }
  if (editTarget.value) {
    await contentApi.updateBanner(editTarget.value.id, payload)
  } else {
    payload.image = '新轮播图.jpg'
    await contentApi.createBanner(payload)
  }
  await loadData()
  dialogVisible.value = false
  ElMessage.success('保存成功')
}

const toggleStatus = async (row: Banner) => {
  const next = row.status === '已上线' ? '已下线' : '已上线'
  await contentApi.bannerStatus(row.id, next)
  row.status = next
  ElMessage.success(`轮播图已${next === '已上线' ? '上线' : '下线'}`)
}

const onDelete = (row: Banner) => {
  ElMessageBox.confirm(`确定删除轮播图「${row.title}」吗？`, '删除确认', { type: 'warning' })
    .then(async () => {
      await contentApi.deleteBanner(row.id)
      await loadData()
      ElMessage.success('删除成功')
    })
    .catch(() => {})
}
</script>

<style scoped>
.banner-thumb {
  width: 96px;
  height: 44px;
  background: #f4f6fa;
  border-radius: 6px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 2px;
}

.banner-file {
  font-size: 10px;
  color: #909399;
  max-width: 90px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.upload-tip {
  margin-left: 10px;
  font-size: 12px;
  color: #909399;
}

.op-link {
  margin-left: 10px;
}
</style>
