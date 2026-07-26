<template>
  <div>
    <PageHeader />

    <div class="panel-card">
      <el-tabs v-model="activeTab">
        <!-- 教师列表 -->
        <el-tab-pane label="教师列表" name="list">
          <div class="filter-bar">
            <el-input v-model="keyword" placeholder="搜索姓名/学校" clearable class="filter-input" :prefix-icon="Search" />
            <el-select v-model="certFilter" placeholder="认证状态" clearable class="filter-select">
              <el-option label="已认证" value="已认证" />
              <el-option label="待审核" value="待审核" />
              <el-option label="已拒绝" value="已拒绝" />
            </el-select>
            <el-button type="primary" :icon="Search" @click="onSearch">查询</el-button>
            <el-button :icon="Refresh" @click="resetFilter">重置</el-button>
            <el-button type="primary" plain :icon="Plus" class="add-btn" @click="onCreate">新增教师</el-button>
          </div>

          <el-table v-loading="loading" :data="teacherList" style="width: 100%">
            <el-table-column label="头像" width="70">
              <template #default="{ row }">
                <el-avatar :size="36" :style="{ background: '#8b5cf6' }">{{ row.name.charAt(0) }}</el-avatar>
              </template>
            </el-table-column>
            <el-table-column prop="name" label="姓名" min-width="90" />
            <el-table-column prop="education" label="学历" width="70" />
            <el-table-column prop="school" label="学校" min-width="130" />
            <el-table-column label="教授科目" min-width="160">
              <template #default="{ row }">
                <el-tag v-for="s in row.subjects" :key="s" size="small" class="subject-tag" effect="plain">{{ s }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="认证状态" width="95">
              <template #default="{ row }">
                <el-tag :type="certTagType(row.certStatus)" effect="light">{{ row.certStatus }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="评分" width="80">
              <template #default="{ row }">
                <span v-if="row.rating > 0" class="rating-text">{{ row.rating }}</span>
                <span v-else class="rating-empty">—</span>
              </template>
            </el-table-column>
            <el-table-column prop="orderCount" label="订单数量" width="90" align="center" />
            <el-table-column prop="income" label="收入" min-width="110" />
            <el-table-column label="操作" width="160" align="center">
              <template #default="{ row }">
                <el-link type="primary" :underline="false" @click="openDetail(row)">详情</el-link>
                <el-link type="primary" :underline="false" class="op-link" @click="onEdit(row)">编辑</el-link>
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
        </el-tab-pane>

        <!-- 认证审核 -->
        <el-tab-pane name="audit">
          <template #label>
            认证审核
            <el-badge :value="pendingCount" :hidden="pendingCount === 0" class="tab-badge" />
          </template>
          <div class="filter-bar">
            <el-select v-model="auditStatusFilter" placeholder="审核状态" clearable class="filter-select">
              <el-option label="待审核" value="待审核" />
              <el-option label="待补充" value="待补充" />
              <el-option label="已通过" value="已通过" />
              <el-option label="已拒绝" value="已拒绝" />
            </el-select>
          </div>
          <el-table :data="filteredAudits" style="width: 100%">
            <el-table-column prop="name" label="姓名" min-width="90" />
            <el-table-column prop="phone" label="手机号" min-width="120" />
            <el-table-column prop="school" label="毕业院校" min-width="130" />
            <el-table-column prop="education" label="学历" width="70" />
            <el-table-column prop="major" label="专业" min-width="120" />
            <el-table-column prop="submitTime" label="提交时间" min-width="160" />
            <el-table-column label="状态" width="90">
              <template #default="{ row }">
                <el-tag :type="certTagType(row.status)" effect="light">{{ row.status }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="审核意见" min-width="140" show-overflow-tooltip>
              <template #default="{ row }">
                <span v-if="row.remark">{{ row.remark }}</span>
                <span v-else class="rating-empty">—</span>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="100" align="center">
              <template #default="{ row }">
                <el-link type="primary" :underline="false" @click="openAudit(row)">
                  {{ isPendingAudit(row.status) ? '审核资料' : '查看' }}
                </el-link>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </div>

    <!-- 教师详情抽屉 -->
    <el-drawer v-model="detailVisible" title="教师详情" size="500px">
      <template v-if="current">
        <div class="detail-section">
          <div class="detail-title">教师资料</div>
          <div class="teacher-head">
            <el-avatar :size="52" :style="{ background: '#8b5cf6' }">{{ current.name.charAt(0) }}</el-avatar>
            <div>
              <div class="teacher-name">
                {{ current.name }}
                <el-tag :type="certTagType(current.certStatus)" size="small" effect="light">{{ current.certStatus }}</el-tag>
              </div>
              <div class="teacher-meta">{{ current.school }} · {{ current.education }} · {{ current.major }}</div>
            </div>
          </div>
          <el-descriptions :column="1" border size="small">
            <el-descriptions-item label="教学简介">{{ current.intro }}</el-descriptions-item>
            <el-descriptions-item label="服务区域">{{ current.serviceArea }}</el-descriptions-item>
            <el-descriptions-item label="教龄">{{ current.teachYears }}年</el-descriptions-item>
          </el-descriptions>
        </div>

        <div class="detail-section">
          <div class="detail-title">教学数据</div>
          <div class="study-stats">
            <div class="study-stat">
              <div class="study-value">{{ current.students }}</div>
              <div class="study-label">服务学生</div>
            </div>
            <div class="study-stat">
              <div class="study-value">{{ current.finishedOrders }}</div>
              <div class="study-label">完成订单</div>
            </div>
            <div class="study-stat">
              <div class="study-value">{{ current.avgRating || '—' }}</div>
              <div class="study-label">平均评分</div>
            </div>
            <div class="study-stat">
              <div class="study-value orange">{{ current.income }}</div>
              <div class="study-label">收入统计</div>
            </div>
          </div>
        </div>

        <div class="detail-section">
          <div class="detail-title">学生评价</div>
          <template v-if="current.reviews.length">
            <div v-for="(r, i) in current.reviews" :key="i" class="review-card">
              <div class="review-head">
                <span class="review-user">{{ r.user }}</span>
                <el-rate :model-value="r.rating" disabled size="small" />
              </div>
              <div class="review-content">{{ r.content }}</div>
              <div v-if="r.reply" class="review-reply">教师回复：{{ r.reply }}</div>
            </div>
          </template>
          <el-empty v-else description="暂无评价" :image-size="60" />
        </div>
      </template>
    </el-drawer>

    <!-- 认证审核弹窗 -->
    <el-dialog v-model="auditVisible" title="教师认证审核" width="560px">
      <template v-if="currentAudit">
        <div class="detail-section">
          <div class="detail-title">身份信息</div>
          <el-descriptions :column="2" border size="small">
            <el-descriptions-item label="姓名">{{ currentAudit.name }}</el-descriptions-item>
            <el-descriptions-item label="手机号">{{ currentAudit.phone }}</el-descriptions-item>
            <el-descriptions-item label="身份证" :span="2">{{ currentAudit.idCard }}</el-descriptions-item>
          </el-descriptions>
        </div>
        <div class="detail-section">
          <div class="detail-title">学历信息</div>
          <el-descriptions :column="2" border size="small">
            <el-descriptions-item label="毕业院校">{{ currentAudit.school }}</el-descriptions-item>
            <el-descriptions-item label="学历">{{ currentAudit.education }}</el-descriptions-item>
            <el-descriptions-item label="专业" :span="2">{{ currentAudit.major }}</el-descriptions-item>
          </el-descriptions>
        </div>
        <div class="detail-section">
          <div class="detail-title">教学资质</div>
          <div class="cert-files">
            <div v-for="c in currentAudit.certificates" :key="c" class="cert-file">
              <el-icon color="#3b6ef5"><Document /></el-icon>{{ c }}
            </div>
          </div>
          <el-descriptions :column="1" border size="small" style="margin-top: 10px">
            <el-descriptions-item label="教学经历">{{ currentAudit.experience }}</el-descriptions-item>
            <el-descriptions-item label="荣誉证明">
              {{ currentAudit.honors.length ? currentAudit.honors.join('、') : '无' }}
            </el-descriptions-item>
          </el-descriptions>
        </div>
        <div v-if="auditEditable" class="detail-section">
          <div class="detail-title">审核意见</div>
          <el-input
            v-model="auditRemark"
            type="textarea"
            :rows="3"
            maxlength="200"
            show-word-limit
            placeholder="通过时可不填；拒绝或要求补充资料时必须填写具体原因"
          />
        </div>
        <div v-else class="detail-section">
          <div class="detail-title">审核结果</div>
          <el-descriptions :column="1" border size="small">
            <el-descriptions-item label="状态">
              <el-tag :type="certTagType(currentAudit.status)" size="small" effect="light">{{ currentAudit.status }}</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="审核意见">{{ currentAudit.remark || '无' }}</el-descriptions-item>
          </el-descriptions>
        </div>
      </template>
      <template #footer>
        <template v-if="auditEditable">
          <el-button type="warning" plain @click="auditAction('待补充')">要求补充资料</el-button>
          <el-button type="danger" plain @click="auditAction('已拒绝')">拒绝</el-button>
          <el-button type="primary" @click="auditAction('已通过')">通过</el-button>
        </template>
        <el-button v-else @click="auditVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- 新增/编辑教师弹窗 -->
    <el-dialog v-model="editVisible" :title="editForm?.id ? '编辑教师' : '新增教师'" width="520px">
      <el-form v-if="editForm" label-width="80px">
        <el-form-item label="姓名" required><el-input v-model="editForm.name" maxlength="20" /></el-form-item>
        <el-form-item label="手机号" required><el-input v-model="editForm.phone" maxlength="20" /></el-form-item>
        <el-form-item label="学历">
          <el-select v-model="editForm.education" style="width: 100%">
            <el-option v-for="e in educationOptions" :key="e" :label="e" :value="e" />
          </el-select>
        </el-form-item>
        <el-form-item label="学校"><el-input v-model="editForm.school" /></el-form-item>
        <el-form-item label="专业"><el-input v-model="editForm.major" /></el-form-item>
        <el-form-item label="教授科目">
          <el-select
            v-model="editForm.subjects"
            multiple
            filterable
            allow-create
            default-first-option
            placeholder="输入后回车可新增科目"
            style="width: 100%"
          >
            <el-option v-for="s in subjectOptions" :key="s" :label="s" :value="s" />
          </el-select>
        </el-form-item>
        <el-form-item label="教龄">
          <el-input-number v-model="editForm.teachYears" :min="0" :max="50" />
        </el-form-item>
        <el-form-item label="服务区域"><el-input v-model="editForm.serviceArea" /></el-form-item>
        <el-form-item label="教学简介">
          <el-input v-model="editForm.intro" type="textarea" :rows="3" maxlength="200" show-word-limit />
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
import { computed, onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
import PageHeader from '@/components/PageHeader.vue'
import { userApi } from '@/api'

type AnyRow = Record<string, any>

const activeTab = ref('list')
const keyword = ref('')
const certFilter = ref('')

const teacherList = ref<AnyRow[]>([])
const total = ref(0)
const page = ref(1)
const pageSize = 10
const loading = ref(false)
const audits = ref<AnyRow[]>([])

const loadTeachers = async () => {
  loading.value = true
  try {
    const data = await userApi.teachers({
      page: page.value,
      pageSize,
      keyword: keyword.value.trim() || undefined,
      certStatus: certFilter.value || undefined
    })
    teacherList.value = data.list
    total.value = data.total
  } finally {
    loading.value = false
  }
}

const loadAudits = async () => {
  const data = await userApi.teacherAudits({ page: 1, pageSize: 100 })
  audits.value = data.list
}

onMounted(() => {
  loadTeachers()
  loadAudits()
})

const onSearch = () => {
  page.value = 1
  loadTeachers()
}

const onPageChange = (p: number) => {
  page.value = p
  loadTeachers()
}

const pendingCount = computed(() => audits.value.filter((a) => isPendingAudit(a.status)).length)

const auditStatusFilter = ref('')
const filteredAudits = computed(() =>
  auditStatusFilter.value ? audits.value.filter((a) => a.status === auditStatusFilter.value) : audits.value
)

const isPendingAudit = (status: string) => status === '待审核' || status === '待补充'

const resetFilter = () => {
  keyword.value = ''
  certFilter.value = ''
  onSearch()
}

const certTagType = (status: string) => {
  if (status === '已认证' || status === '已通过') return 'success'
  if (status === '待审核') return 'warning'
  if (status === '待补充') return 'info'
  return 'danger'
}

// 教师详情
const detailVisible = ref(false)
const current = ref<AnyRow | null>(null)
const openDetail = (row: AnyRow) => {
  current.value = row
  detailVisible.value = true
}

// 新增/编辑教师
const educationOptions = ['本科', '硕士', '博士']
const subjectOptions = [
  '小学数学', '小学语文', '小学英语', '初中数学', '初中语文', '初中英语', '初中物理',
  '高中数学', '高中语文', '高中英语', '高中物理', '高中化学', '少儿编程', '思维训练'
]
const editVisible = ref(false)
const editForm = ref<AnyRow | null>(null)

const onCreate = () => {
  editForm.value = {
    name: '',
    phone: '',
    education: '本科',
    school: '',
    major: '',
    subjects: [],
    teachYears: 0,
    serviceArea: '',
    intro: ''
  }
  editVisible.value = true
}

const onEdit = (row: AnyRow) => {
  editForm.value = { ...row, subjects: [...(row.subjects || [])] }
  editVisible.value = true
}

const saveEdit = async () => {
  const form = editForm.value
  if (!form) return
  if (!form.name?.trim() || !form.phone?.trim()) {
    ElMessage.warning('姓名和手机号不能为空')
    return
  }
  if (form.id) {
    await userApi.updateTeacher(form.id, form)
    ElMessage.success('保存成功')
  } else {
    await userApi.createTeacher(form)
    ElMessage.success('新增成功，教师默认为待审核状态')
  }
  editVisible.value = false
  await loadTeachers()
}

// 删除教师
const onDelete = (row: AnyRow) => {
  ElMessageBox.confirm(`确定删除教师「${row.name}」吗？删除后不可恢复`, '删除确认', {
    type: 'warning',
    confirmButtonText: '删除',
    cancelButtonText: '取消'
  })
    .then(async () => {
      await userApi.deleteTeacher(row.id)
      ElMessage.success('已删除')
      if (teacherList.value.length === 1 && page.value > 1) {
        page.value -= 1
      }
      await loadTeachers()
    })
    .catch(() => {})
}

// 认证审核
const auditVisible = ref(false)
const currentAudit = ref<AnyRow | null>(null)
const auditRemark = ref('')
const auditEditable = computed(() => !!currentAudit.value && isPendingAudit(currentAudit.value.status))

const openAudit = (row: AnyRow) => {
  currentAudit.value = row
  auditRemark.value = ''
  auditVisible.value = true
}

const auditAction = async (result: string) => {
  const audit = currentAudit.value
  if (!audit) return
  const remark = auditRemark.value.trim()
  if ((result === '已拒绝' || result === '待补充') && !remark) {
    ElMessage.warning(result === '已拒绝' ? '请填写拒绝原因' : '请填写需补充的资料说明')
    return
  }
  if (result === '已通过') {
    await userApi.approveTeacherAudit(audit.id, remark)
    ElMessage.success('审核完成：已通过')
  } else if (result === '已拒绝') {
    await userApi.rejectTeacherAudit(audit.id, remark)
    ElMessage.success('审核完成：已拒绝')
  } else {
    await userApi.supplementTeacherAudit(audit.id, remark)
    ElMessage.warning(`已通知 ${audit.name} 补充认证资料`)
  }
  auditVisible.value = false
  await Promise.all([loadAudits(), loadTeachers()])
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

.subject-tag {
  margin-right: 6px;
}

.add-btn {
  margin-left: auto;
}

.op-link {
  margin-left: 12px;
}

.rating-text {
  color: #f59a23;
  font-weight: 600;
}

.rating-empty {
  color: #c0c4cc;
}

.tab-badge {
  margin-left: 6px;
  vertical-align: middle;
}

.pager-wrap {
  display: flex;
  justify-content: flex-end;
  padding-top: 16px;
}

.detail-section {
  margin-bottom: 22px;
}

.detail-title {
  font-size: 15px;
  font-weight: 600;
  color: #1f2d3d;
  margin-bottom: 12px;
  padding-left: 8px;
  border-left: 3px solid #3b6ef5;
}

.teacher-head {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 14px;
}

.teacher-name {
  font-size: 16px;
  font-weight: 700;
  color: #1f2d3d;
  display: flex;
  align-items: center;
  gap: 8px;
}

.teacher-meta {
  font-size: 13px;
  color: #909399;
  margin-top: 4px;
}

.study-stats {
  display: flex;
  gap: 10px;
}

.study-stat {
  flex: 1;
  background: #f7f8fa;
  border-radius: 8px;
  text-align: center;
  padding: 14px 4px;
}

.study-value {
  font-size: 16px;
  font-weight: 700;
  color: #1f2d3d;
  white-space: nowrap;
}

.study-value.orange {
  color: #f59a23;
  font-size: 14px;
}

.study-label {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}

.review-card {
  background: #f7f8fa;
  border-radius: 8px;
  padding: 12px;
  margin-bottom: 10px;
}

.review-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 6px;
}

.review-user {
  font-size: 13px;
  font-weight: 600;
  color: #303133;
}

.review-content {
  font-size: 13px;
  color: #606266;
  line-height: 1.6;
}

.review-reply {
  font-size: 12px;
  color: #3b6ef5;
  background: #e8f0fe;
  border-radius: 6px;
  padding: 6px 10px;
  margin-top: 8px;
}

.cert-files {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.cert-file {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: #303133;
  background: #f2f6ff;
  border: 1px solid #d6e2ff;
  border-radius: 6px;
  padding: 7px 12px;
}
</style>
