<template>
  <div>
    <PageHeader />

    <div class="panel-card">
      <div class="panel-header">
        <span class="panel-title">排课日历</span>
        <div class="legend">
          <span class="legend-item"><i class="dot done" />已完成</span>
          <span class="legend-item"><i class="dot doing" />进行中</span>
          <span class="legend-item"><i class="dot todo" />待上课</span>
        </div>
      </div>

      <el-calendar v-model="calendarDate">
        <template #date-cell="{ data }">
          <div class="cell" :class="{ 'is-selected': data.isSelected }" @click="selectDay(data.day)">
            <div class="cell-day">{{ Number(data.day.split('-')[2]) }}</div>
            <div v-if="scheduleMap[data.day]" class="cell-lessons">
              <div
                v-for="(l, i) in scheduleMap[data.day].slice(0, 2)"
                :key="i"
                class="cell-lesson"
                :class="statusClass(l.status)"
              >
                {{ l.time.split('-')[0] }} {{ l.course }}
              </div>
              <div v-if="scheduleMap[data.day].length > 2" class="cell-more">
                +{{ scheduleMap[data.day].length - 2 }} 节课
              </div>
            </div>
          </div>
        </template>
      </el-calendar>
    </div>

    <!-- 当日课程明细 -->
    <div class="panel-card">
      <div class="panel-header">
        <span class="panel-title">{{ selectedDay }} 课程安排</span>
        <span class="total-tip">共 {{ dayLessons.length }} 节课</span>
      </div>
      <el-table v-if="dayLessons.length" :data="dayLessons" style="width: 100%">
        <el-table-column prop="time" label="时间段" width="130" />
        <el-table-column prop="course" label="课程" min-width="180" show-overflow-tooltip />
        <el-table-column prop="teacher" label="教师" min-width="90" />
        <el-table-column prop="student" label="学生" min-width="90" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <span class="status-tag" :style="tagStyle(row.status)">{{ row.status }}</span>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-else description="当日暂无排课" :image-size="80" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import PageHeader from '@/components/PageHeader.vue'
import { lessonTagMap } from '@/mock/teaching'
import { teachingApi } from '@/api'

// 默认定位到有排课数据的 2024-05-23
const calendarDate = ref(new Date(2024, 4, 23))
const selectedDay = ref('2024-05-23')
const scheduleMap = ref<Record<string, any[]>>({})

const monthOf = (d: Date) => `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}`

const loadMonth = async () => {
  scheduleMap.value = await teachingApi.schedules(monthOf(calendarDate.value))
}

onMounted(loadMonth)

// 切换月份时重新拉取当月排课
watch(() => monthOf(calendarDate.value), loadMonth)

const dayLessons = computed(() => scheduleMap.value[selectedDay.value] || [])

const selectDay = (day: string) => {
  selectedDay.value = day
}

const statusClass = (status: string) => {
  if (status === '已完成') return 'done'
  if (status === '进行中') return 'doing'
  return 'todo'
}

const tagStyle = (status: string) => {
  const t = lessonTagMap[status]
  return t ? { color: t.color, background: t.bg } : {}
}
</script>

<style scoped>
.panel-card + .panel-card {
  margin-top: 16px;
}

.legend {
  display: flex;
  gap: 16px;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 5px;
  font-size: 12px;
  color: #909399;
}

.dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  display: inline-block;
}

.dot.done {
  background: #16b777;
}

.dot.doing {
  background: #3b6ef5;
}

.dot.todo {
  background: #f59a23;
}

.cell {
  height: 100%;
  min-height: 76px;
  padding: 4px 6px;
  box-sizing: border-box;
}

.cell-day {
  font-size: 13px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 4px;
}

.cell-lesson {
  font-size: 11px;
  line-height: 1.5;
  padding: 1px 5px;
  border-radius: 3px;
  margin-bottom: 3px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.cell-lesson.done {
  color: #16b777;
  background: #e6f8f0;
}

.cell-lesson.doing {
  color: #3b6ef5;
  background: #e8f0fe;
}

.cell-lesson.todo {
  color: #f59a23;
  background: #fef3e6;
}

.cell-more {
  font-size: 11px;
  color: #909399;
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

:deep(.el-calendar-table .el-calendar-day) {
  height: auto;
  min-height: 84px;
  padding: 0;
}
</style>
