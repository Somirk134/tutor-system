<template>
  <div>
    <PageHeader />

    <div class="panel-card">
      <el-tabs v-model="activeTab">
        <!-- 推荐教师 -->
        <el-tab-pane label="推荐教师" name="teacher">
          <div class="tab-toolbar">
            <span class="tab-tip">配置首页「金牌教师推荐」栏目展示的教师</span>
            <el-button type="primary" :icon="Plus" size="small" @click="addTip('教师')">添加推荐教师</el-button>
          </div>
          <el-table v-loading="loading" :data="teacherList" style="width: 100%">
            <el-table-column label="教师" min-width="110">
              <template #default="{ row }">
                <div class="cell-user">
                  <el-avatar :size="32" :style="{ background: '#8b5cf6' }">{{ row.name.charAt(0) }}</el-avatar>
                  {{ row.name }}
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="subjects" label="教授科目" min-width="180" />
            <el-table-column label="评分" width="90">
              <template #default="{ row }">
                <span class="rating-text">{{ row.rating }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="orderCount" label="订单数" width="90" align="center" />
            <el-table-column prop="sort" label="推荐排序" width="90" align="center" />
            <el-table-column label="状态" width="90">
              <template #default="{ row }">
                <el-tag :type="row.status === '推荐中' ? 'success' : 'info'" effect="light">{{ row.status }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="130" align="center">
              <template #default="{ row }">
                <el-link :type="row.status === '推荐中' ? 'warning' : 'success'" :underline="false" @click="toggle('teacher', row)">
                  {{ row.status === '推荐中' ? '暂停推荐' : '恢复推荐' }}
                </el-link>
                <el-link type="danger" :underline="false" class="op-link" @click="remove('teacher', row.id, '教师')">移除</el-link>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <!-- 热门课程 -->
        <el-tab-pane label="热门课程" name="course">
          <div class="tab-toolbar">
            <span class="tab-tip">配置首页「热门课程」栏目展示的课程</span>
            <el-button type="primary" :icon="Plus" size="small" @click="addTip('课程')">添加热门课程</el-button>
          </div>
          <el-table v-loading="loading" :data="courseList" style="width: 100%">
            <el-table-column prop="name" label="课程名称" min-width="180" show-overflow-tooltip />
            <el-table-column prop="teacher" label="教师" min-width="90" />
            <el-table-column prop="price" label="价格" min-width="100" />
            <el-table-column prop="students" label="报名人数" width="100" align="center" />
            <el-table-column prop="sort" label="推荐排序" width="90" align="center" />
            <el-table-column label="状态" width="90">
              <template #default="{ row }">
                <el-tag :type="row.status === '推荐中' ? 'success' : 'info'" effect="light">{{ row.status }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="130" align="center">
              <template #default="{ row }">
                <el-link :type="row.status === '推荐中' ? 'warning' : 'success'" :underline="false" @click="toggle('course', row)">
                  {{ row.status === '推荐中' ? '暂停推荐' : '恢复推荐' }}
                </el-link>
                <el-link type="danger" :underline="false" class="op-link" @click="remove('course', row.id, '课程')">移除</el-link>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <!-- 精选内容 -->
        <el-tab-pane label="精选内容" name="content">
          <div class="tab-toolbar">
            <span class="tab-tip">配置首页「精选内容」栏目展示的文章</span>
            <el-button type="primary" :icon="Plus" size="small" @click="addTip('内容')">添加精选内容</el-button>
          </div>
          <el-table v-loading="loading" :data="contentList" style="width: 100%">
            <el-table-column prop="title" label="标题" min-width="220" show-overflow-tooltip />
            <el-table-column label="类型" width="110">
              <template #default="{ row }">
                <el-tag effect="plain">{{ row.type }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="浏览量" width="110" align="center">
              <template #default="{ row }">{{ row.views.toLocaleString() }}</template>
            </el-table-column>
            <el-table-column prop="sort" label="推荐排序" width="90" align="center" />
            <el-table-column label="状态" width="90">
              <template #default="{ row }">
                <el-tag :type="row.status === '推荐中' ? 'success' : 'info'" effect="light">{{ row.status }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="130" align="center">
              <template #default="{ row }">
                <el-link :type="row.status === '推荐中' ? 'warning' : 'success'" :underline="false" @click="toggle('content', row)">
                  {{ row.status === '推荐中' ? '暂停推荐' : '恢复推荐' }}
                </el-link>
                <el-link type="danger" :underline="false" class="op-link" @click="remove('content', row.id, '内容')">移除</el-link>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import PageHeader from '@/components/PageHeader.vue'
import { contentApi } from '@/api'

type RecommendRow = Record<string, any>
type TabKey = 'teacher' | 'course' | 'content'

const activeTab = ref<TabKey>('teacher')
const loading = ref(false)

const teacherList = ref<RecommendRow[]>([])
const courseList = ref<RecommendRow[]>([])
const contentList = ref<RecommendRow[]>([])

const tabConfig: Record<TabKey, { list: typeof teacherList; fetch: () => Promise<any[]>; status: (id: number, status: string) => Promise<void>; del: (id: number) => Promise<void> }> = {
  teacher: {
    list: teacherList,
    fetch: contentApi.recommendTeachers,
    status: contentApi.recommendTeacherStatus,
    del: contentApi.deleteRecommendTeacher
  },
  course: {
    list: courseList,
    fetch: contentApi.recommendCourses,
    status: contentApi.recommendCourseStatus,
    del: contentApi.deleteRecommendCourse
  },
  content: {
    list: contentList,
    fetch: contentApi.recommendContents,
    status: contentApi.recommendContentStatus,
    del: contentApi.deleteRecommendContent
  }
}

const loadData = async () => {
  loading.value = true
  try {
    const [teachers, courses, contents] = await Promise.all([
      tabConfig.teacher.fetch(),
      tabConfig.course.fetch(),
      tabConfig.content.fetch()
    ])
    teacherList.value = teachers
    courseList.value = courses
    contentList.value = contents
  } finally {
    loading.value = false
  }
}

onMounted(loadData)

const toggle = async (tab: TabKey, row: RecommendRow) => {
  const next = row.status === '推荐中' ? '已暂停' : '推荐中'
  await tabConfig[tab].status(row.id, next)
  row.status = next
  ElMessage.success(next === '推荐中' ? '已恢复推荐' : '已暂停推荐')
}

const remove = (tab: TabKey, id: number, label: string) => {
  ElMessageBox.confirm(`确定将该${label}从推荐位移除吗？`, '移除确认', { type: 'warning' })
    .then(async () => {
      await tabConfig[tab].del(id)
      const list = tabConfig[tab].list.value
      const idx = list.findIndex((x) => x.id === id)
      if (idx > -1) list.splice(idx, 1)
      ElMessage.success('已移除')
    })
    .catch(() => {})
}

const addTip = (label: string) => {
  ElMessage.info(`请从${label}库中选择要推荐的${label}（演示环境）`)
}
</script>

<style scoped>
.tab-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 14px;
}

.tab-tip {
  font-size: 13px;
  color: #909399;
}

.cell-user {
  display: flex;
  align-items: center;
  gap: 8px;
}

.rating-text {
  color: #f59a23;
  font-weight: 600;
}

.op-link {
  margin-left: 10px;
}
</style>
