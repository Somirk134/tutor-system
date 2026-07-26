<template>
  <div ref="chartRef" class="chart"></div>
</template>

<script setup lang="ts">
import { onMounted, onBeforeUnmount, ref, watch } from 'vue'
import * as echarts from 'echarts'

const props = defineProps<{ data?: { dates: string[]; values: number[] } | null }>()

const chartRef = ref<HTMLDivElement>()
let chart: echarts.ECharts | null = null

const render = () => {
  if (!chartRef.value) return
  const tradeTrend = props.data || { dates: [], values: [] }
  if (!chart) {
    chart = echarts.init(chartRef.value)
  }
  chart.setOption({
    tooltip: {
      trigger: 'axis',
      valueFormatter: (v: number) => `¥${Number(v).toLocaleString()}`
    },
    legend: {
      data: ['交易金额(元)'],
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
      data: tradeTrend.dates,
      axisLine: { lineStyle: { color: '#e4e7ed' } },
      axisTick: { show: false },
      axisLabel: { color: '#909399', fontSize: 12 }
    },
    yAxis: {
      type: 'value',
      max: 200000,
      interval: 50000,
      axisLabel: {
        color: '#909399',
        fontSize: 12,
        formatter: (v: number) => v.toLocaleString()
      },
      splitLine: { lineStyle: { color: '#f0f2f5', type: 'dashed' } }
    },
    series: [
      {
        name: '交易金额(元)',
        type: 'line',
        data: tradeTrend.values,
        smooth: false,
        symbol: 'circle',
        symbolSize: 7,
        itemStyle: { color: '#3b6ef5', borderColor: '#fff', borderWidth: 2 },
        lineStyle: { color: '#3b6ef5', width: 2.5 },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(59, 110, 245, 0.18)' },
            { offset: 1, color: 'rgba(59, 110, 245, 0.02)' }
          ])
        }
      }
    ]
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
