<template>
  <div>
    <PageHeader />

    <!-- 收入统计卡片 -->
    <div class="income-cards">
      <div v-for="card in incomeCards" :key="card.title" class="income-card panel-card">
        <div class="card-icon" :style="{ background: card.bg, color: card.color }">
          <component :is="card.icon" class="icon-svg" />
        </div>
        <div class="card-body">
          <div class="card-title">{{ card.title }}</div>
          <div class="card-value">{{ card.value }}</div>
          <div class="card-sub">
            {{ card.sub }}
            <span class="card-rate" :class="card.up ? 'up' : 'down'">
              <el-icon><CaretTop v-if="card.up" /><CaretBottom v-else /></el-icon>{{ card.rate }}
            </span>
          </div>
        </div>
      </div>
    </div>

    <!-- 图表区 -->
    <div class="chart-row">
      <div class="panel-card chart-panel">
        <div class="panel-header">
          <span class="panel-title">收入趋势（近6个月）</span>
        </div>
        <div ref="trendChartRef" class="chart-box" />
      </div>
      <div class="panel-card chart-panel-sm">
        <div class="panel-header">
          <span class="panel-title">收入来源分布</span>
        </div>
        <div ref="sourceChartRef" class="chart-box" />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onBeforeUnmount, onMounted, ref } from 'vue'
import * as echarts from 'echarts'
import PageHeader from '@/components/PageHeader.vue'
import { financeApi } from '@/api'

const incomeCards = ref<any[]>([])
let incomeTrend: { months: string[]; platform: number[]; teacher: number[] } = { months: [], platform: [], teacher: [] }
let incomeSource: { name: string; value: number; color: string }[] = []

const trendChartRef = ref<HTMLElement>()
const sourceChartRef = ref<HTMLElement>()
let trendChart: echarts.ECharts | null = null
let sourceChart: echarts.ECharts | null = null

const initCharts = () => {
  if (trendChartRef.value) {
    trendChart = echarts.init(trendChartRef.value)
    trendChart.setOption({
      grid: { left: 60, right: 20, top: 40, bottom: 30 },
      tooltip: { trigger: 'axis' },
      legend: { data: ['平台收入', '教师收入'], right: 0, top: 0, itemWidth: 12, itemHeight: 12 },
      xAxis: {
        type: 'category',
        data: incomeTrend.months,
        axisLine: { lineStyle: { color: '#dcdfe6' } },
        axisLabel: { color: '#909399', fontSize: 11 }
      },
      yAxis: {
        type: 'value',
        splitLine: { lineStyle: { color: '#f0f2f5' } },
        axisLabel: { color: '#909399', fontSize: 11, formatter: (v: number) => `${v / 10000}万` }
      },
      series: [
        {
          name: '平台收入',
          type: 'bar',
          data: incomeTrend.platform,
          barWidth: 16,
          itemStyle: { color: '#3b6ef5', borderRadius: [4, 4, 0, 0] }
        },
        {
          name: '教师收入',
          type: 'bar',
          data: incomeTrend.teacher,
          barWidth: 16,
          itemStyle: { color: '#16b777', borderRadius: [4, 4, 0, 0] }
        }
      ]
    })
  }

  if (sourceChartRef.value) {
    sourceChart = echarts.init(sourceChartRef.value)
    sourceChart.setOption({
      tooltip: { trigger: 'item', formatter: '{b}: ¥{c} ({d}%)' },
      legend: { bottom: 0, itemWidth: 12, itemHeight: 12, textStyle: { fontSize: 12 } },
      series: [
        {
          type: 'pie',
          radius: ['45%', '68%'],
          center: ['50%', '44%'],
          avoidLabelOverlap: true,
          label: { show: false },
          data: incomeSource.map((s) => ({ name: s.name, value: s.value, itemStyle: { color: s.color } }))
        }
      ]
    })
  }
}

const handleResize = () => {
  trendChart?.resize()
  sourceChart?.resize()
}

onMounted(async () => {
  const data = await financeApi.incomeOverview()
  incomeCards.value = data.incomeCards || []
  incomeTrend = data.incomeTrend || incomeTrend
  incomeSource = data.incomeSource || []
  initCharts()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  trendChart?.dispose()
  sourceChart?.dispose()
})
</script>

<style scoped>
.income-cards {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 16px;
}

.income-card {
  display: flex;
  align-items: center;
  gap: 14px;
}

.card-icon {
  width: 52px;
  height: 52px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.icon-svg {
  width: 24px;
  height: 24px;
}

.card-title {
  font-size: 13px;
  color: #909399;
}

.card-value {
  font-size: 22px;
  font-weight: 700;
  color: #1f2d3d;
  margin: 4px 0;
}

.card-sub {
  font-size: 12px;
  color: #909399;
  display: flex;
  align-items: center;
  gap: 8px;
}

.card-rate {
  display: inline-flex;
  align-items: center;
}

.card-rate.up {
  color: #16b777;
}

.card-rate.down {
  color: #f04c4c;
}

.chart-row {
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 16px;
}

.chart-box {
  height: 320px;
}

@media (max-width: 1200px) {
  .income-cards {
    grid-template-columns: repeat(2, 1fr);
  }

  .chart-row {
    grid-template-columns: 1fr;
  }
}
</style>
