<template>
  <div ref="chartRef" class="chart"></div>
</template>

<script setup lang="ts">
import { onMounted, onBeforeUnmount, ref, watch } from 'vue'
import * as echarts from 'echarts'

interface GrowthData {
  dates: string[]
  student: number[]
  parent: number[]
  teacher: number[]
}

const props = defineProps<{ data?: GrowthData | null }>()

const chartRef = ref<HTMLDivElement>()
let chart: echarts.ECharts | null = null

const render = () => {
  if (!chartRef.value) return
  const userGrowth = props.data || { dates: [], student: [], parent: [], teacher: [] }
  const series = [
    { name: '学生', data: userGrowth.student, color: '#3b6ef5' },
    { name: '家长', data: userGrowth.parent, color: '#f59a23' },
    { name: '教师', data: userGrowth.teacher, color: '#16b777' }
  ]
  if (!chart) {
    chart = echarts.init(chartRef.value)
  }
  chart.setOption({
    tooltip: { trigger: 'axis' },
    legend: {
      data: series.map((s) => s.name),
      top: 0,
      icon: 'roundRect',
      itemWidth: 12,
      itemHeight: 8,
      textStyle: { color: '#606266', fontSize: 12 }
    },
    grid: { left: 10, right: 20, top: 36, bottom: 0, containLabel: true },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: userGrowth.dates,
      axisLine: { lineStyle: { color: '#e4e7ed' } },
      axisTick: { show: false },
      axisLabel: { color: '#909399', fontSize: 12 }
    },
    yAxis: {
      type: 'value',
      max: 1000,
      interval: 200,
      axisLabel: {
        color: '#909399',
        fontSize: 12,
        formatter: (v: number) => v.toLocaleString()
      },
      splitLine: { lineStyle: { color: '#f0f2f5', type: 'dashed' } }
    },
    series: series.map((s) => ({
      name: s.name,
      type: 'line',
      data: s.data,
      symbol: 'circle',
      symbolSize: 7,
      itemStyle: { color: s.color, borderColor: '#fff', borderWidth: 2 },
      lineStyle: { color: s.color, width: 2.5 }
    }))
  })
}

const resize = () => chart?.resize()

watch(() => props.data, () => render(), { deep: true })

onMounted(() => {
  render()
  window.addEventListener('resize', resize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', resize)
  chart?.dispose()
})
</script>

<style scoped>
.chart {
  width: 100%;
  height: 260px;
}
</style>
