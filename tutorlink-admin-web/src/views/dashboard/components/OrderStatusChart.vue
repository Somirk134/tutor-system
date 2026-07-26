<template>
  <div class="order-status">
    <div ref="chartRef" class="chart"></div>
    <div class="legend">
      <div v-for="item in orderStatus" :key="item.name" class="legend-item">
        <span class="legend-dot" :style="{ background: item.color }"></span>
        <span class="legend-name">{{ item.name }}</span>
        <span class="legend-percent">{{ item.percent }}</span>
        <span class="legend-value">{{ item.value.toLocaleString() }}</span>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, onBeforeUnmount, ref, watch } from 'vue'
import * as echarts from 'echarts'

interface StatusItem {
  name: string
  value: number
  percent: string
  color: string
}

const props = defineProps<{ data?: StatusItem[] | null }>()

const orderStatus = computed<StatusItem[]>(() => props.data || [])

const chartRef = ref<HTMLDivElement>()
let chart: echarts.ECharts | null = null

const render = () => {
  if (!chartRef.value) return
  const total = orderStatus.value.reduce((sum, item) => sum + item.value, 0)
  if (!chart) {
    chart = echarts.init(chartRef.value)
  }
  chart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    title: {
      text: total.toLocaleString(),
      subtext: '订单总数',
      left: 'center',
      top: '38%',
      textStyle: { fontSize: 24, fontWeight: 700, color: '#1f2d3d' },
      subtextStyle: { fontSize: 13, color: '#909399' }
    },
    series: [
      {
        type: 'pie',
        radius: ['58%', '82%'],
        avoidLabelOverlap: false,
        label: { show: false },
        labelLine: { show: false },
        data: orderStatus.value.map((item) => ({
          name: item.name,
          value: item.value,
          itemStyle: { color: item.color }
        }))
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
.order-status {
  display: flex;
  align-items: center;
  gap: 8px;
}

.chart {
  width: 200px;
  height: 240px;
  flex-shrink: 0;
}

.legend {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.legend-item {
  display: flex;
  align-items: center;
  font-size: 13px;
}

.legend-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  margin-right: 8px;
  flex-shrink: 0;
}

.legend-name {
  color: #606266;
  width: 52px;
}

.legend-percent {
  color: #909399;
  flex: 1;
  text-align: right;
}

.legend-value {
  color: #303133;
  font-weight: 600;
  width: 62px;
  text-align: right;
}
</style>
