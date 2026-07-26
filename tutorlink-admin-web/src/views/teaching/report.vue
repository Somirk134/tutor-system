<template>
  <div>
    <PageHeader />

    <!-- 报告列表 -->
    <div class="panel-card">
      <div class="panel-header">
        <span class="panel-title">学习报告列表</span>
        <span class="total-tip">共 {{ total }} 份报告</span>
      </div>
      <el-table v-loading="loading" :data="list" style="width: 100%">
        <el-table-column prop="student" label="学生" min-width="90" />
        <el-table-column prop="grade" label="年级" width="90" />
        <el-table-column prop="course" label="课程" min-width="180" show-overflow-tooltip />
        <el-table-column prop="teacher" label="教师" min-width="90" />
        <el-table-column prop="period" label="报告周期" width="110" />
        <el-table-column label="学习进度" min-width="180">
          <template #default="{ row }">
            <div class="progress-cell">
              <el-progress :percentage="row.progress" :stroke-width="8" color="#3b6ef5" style="flex: 1" />
              <span class="progress-text">{{ row.finishedLessons }}/{{ row.totalLessons }}课时</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100" align="center">
          <template #default="{ row }">
            <el-link type="primary" :underline="false" @click="openReport(row)">查看报告</el-link>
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

    <!-- 报告详情抽屉 -->
    <el-drawer v-model="reportVisible" title="学习报告" size="560px" @opened="renderCharts">
      <template v-if="current">
        <div class="report-head">
          <el-avatar :size="48" :style="{ background: '#3b6ef5' }">{{ current.student.charAt(0) }}</el-avatar>
          <div>
            <div class="report-student">{{ current.student }}（{{ current.grade }}）</div>
            <div class="report-meta">{{ current.course }} · {{ current.teacher }} · {{ current.period }}</div>
          </div>
        </div>

        <div class="detail-section">
          <div class="detail-title">学习进度</div>
          <div class="progress-box">
            <el-progress type="circle" :percentage="current.progress" :width="90" color="#3b6ef5" />
            <div class="progress-info">
              <div class="progress-num">{{ current.finishedLessons }} / {{ current.totalLessons }}</div>
              <div class="progress-label">已完成课时 / 总课时</div>
            </div>
          </div>
        </div>

        <div class="detail-section">
          <div class="detail-title">成绩变化趋势</div>
          <div ref="scoreChartRef" class="chart-box" />
        </div>

        <div class="detail-section">
          <div class="detail-title">能力评估</div>
          <div ref="abilityChartRef" class="chart-box" />
        </div>

        <div class="detail-section">
          <div class="detail-title">教师评语</div>
          <div class="comment-box">{{ current.comment }}</div>
        </div>
      </template>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { nextTick, onMounted, ref } from 'vue'
import * as echarts from 'echarts'
import PageHeader from '@/components/PageHeader.vue'
import { teachingApi } from '@/api'

type ReportRow = Record<string, any>

const list = ref<ReportRow[]>([])
const total = ref(0)
const page = ref(1)
const pageSize = 10
const loading = ref(false)

const loadData = async () => {
  loading.value = true
  try {
    const data = await teachingApi.reports({ page: page.value, pageSize })
    list.value = data.list
    total.value = data.total
  } finally {
    loading.value = false
  }
}

onMounted(loadData)

const onPageChange = (p: number) => {
  page.value = p
  loadData()
}

const reportVisible = ref(false)
const current = ref<ReportRow | null>(null)
const scoreChartRef = ref<HTMLElement>()
const abilityChartRef = ref<HTMLElement>()
let scoreChart: echarts.ECharts | null = null
let abilityChart: echarts.ECharts | null = null

const openReport = (row: ReportRow) => {
  current.value = row
  reportVisible.value = true
}

const renderCharts = async () => {
  await nextTick()
  if (!current.value) return

  // 成绩趋势折线图
  if (scoreChartRef.value) {
    scoreChart?.dispose()
    scoreChart = echarts.init(scoreChartRef.value)
    scoreChart.setOption({
      grid: { left: 40, right: 20, top: 30, bottom: 30 },
      tooltip: { trigger: 'axis' },
      xAxis: {
        type: 'category',
        data: current.value.scoreLabels,
        axisLine: { lineStyle: { color: '#dcdfe6' } },
        axisLabel: { color: '#909399', fontSize: 11 }
      },
      yAxis: {
        type: 'value',
        min: 60,
        max: 100,
        splitLine: { lineStyle: { color: '#f0f2f5' } },
        axisLabel: { color: '#909399', fontSize: 11 }
      },
      series: [
        {
          type: 'line',
          data: current.value.scoreTrend,
          smooth: true,
          symbolSize: 7,
          lineStyle: { color: '#3b6ef5', width: 3 },
          itemStyle: { color: '#3b6ef5' },
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(59,110,245,0.25)' },
              { offset: 1, color: 'rgba(59,110,245,0.02)' }
            ])
          },
          label: { show: true, color: '#3b6ef5', fontSize: 11 }
        }
      ]
    })
  }

  // 能力评估雷达图
  if (abilityChartRef.value) {
    abilityChart?.dispose()
    abilityChart = echarts.init(abilityChartRef.value)
    const names = Object.keys(current.value.ability)
    const values = Object.values(current.value.ability)
    abilityChart.setOption({
      tooltip: {},
      radar: {
        indicator: names.map((n) => ({ name: n, max: 100 })),
        radius: 70,
        axisName: { color: '#606266', fontSize: 12 },
        splitArea: { areaStyle: { color: ['#fafbfc', '#f4f6fa'] } },
        splitLine: { lineStyle: { color: '#e4e7ed' } },
        axisLine: { lineStyle: { color: '#e4e7ed' } }
      },
      series: [
        {
          type: 'radar',
          data: [
            {
              value: values,
              name: '能力评估',
              areaStyle: { color: 'rgba(59,110,245,0.25)' },
              lineStyle: { color: '#3b6ef5', width: 2 },
              itemStyle: { color: '#3b6ef5' }
            }
          ]
        }
      ]
    })
  }
}
</script>

<style scoped>
.total-tip {
  font-size: 13px;
  color: #909399;
}

.pager-wrap {
  display: flex;
  justify-content: flex-end;
  padding-top: 16px;
}

.progress-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.progress-text {
  font-size: 12px;
  color: #909399;
  white-space: nowrap;
}

.report-head {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 20px;
}

.report-student {
  font-size: 16px;
  font-weight: 700;
  color: #1f2d3d;
}

.report-meta {
  font-size: 13px;
  color: #909399;
  margin-top: 4px;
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

.progress-box {
  display: flex;
  align-items: center;
  gap: 24px;
  background: #f7f8fa;
  border-radius: 8px;
  padding: 16px;
}

.progress-num {
  font-size: 22px;
  font-weight: 700;
  color: #1f2d3d;
}

.progress-label {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}

.chart-box {
  height: 220px;
}

.comment-box {
  background: #f7f8fa;
  border-radius: 8px;
  padding: 14px;
  font-size: 13px;
  line-height: 1.8;
  color: #606266;
}
</style>
