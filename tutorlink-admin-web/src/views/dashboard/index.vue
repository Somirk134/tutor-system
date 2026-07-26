<template>
  <div class="dashboard">
    <!-- 面包屑 -->
    <el-breadcrumb separator="/" class="breadcrumb">
      <el-breadcrumb-item>首页</el-breadcrumb-item>
      <el-breadcrumb-item>数据概览</el-breadcrumb-item>
    </el-breadcrumb>

    <!-- 欢迎语 + 日期区间 -->
    <div class="welcome-row">
      <div class="welcome-text">
        <span class="welcome-title">欢迎回来，{{ adminName }}！</span>
        <span class="welcome-date">{{ todayText }}</span>
      </div>
      <div class="welcome-actions">
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          range-separator="~"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          value-format="YYYY-MM-DD"
          size="default"
          class="date-range"
        />
        <el-button class="refresh-btn" @click="onRefresh">
          <el-icon><Refresh /></el-icon>
        </el-button>
      </div>
    </div>

    <!-- 核心数据卡片 -->
    <div class="stat-cards">
      <div v-for="card in statCards" :key="card.title" class="stat-card">
        <div class="stat-top">
          <div class="stat-info">
            <div class="stat-title">{{ card.title }}</div>
            <div class="stat-value">{{ card.value }}</div>
          </div>
          <div class="stat-icon" :style="{ background: card.bg }">
            <el-icon :size="20" :color="card.color">
              <component :is="card.icon" />
            </el-icon>
          </div>
        </div>
        <div class="stat-bottom">
          <span class="stat-sub">{{ card.sub }}</span>
          <span class="stat-rate" :class="card.up ? 'up' : 'down'">
            <el-icon :size="12"><Top v-if="card.up" /><Bottom v-else /></el-icon>
            {{ card.rate }}
          </span>
        </div>
      </div>
    </div>

    <!-- 主体两栏：左侧内容 + 右侧栏 -->
    <div class="main-grid">
      <!-- 左侧内容区 -->
      <div class="main-left">
        <!-- 第一行：交易金额趋势 + 订单状态分布 -->
        <div class="row-2col">
          <div class="panel-card">
            <div class="panel-header">
              <span class="panel-title">交易金额趋势</span>
              <div class="tab-group">
                <span
                  v-for="tab in tradeTabs"
                  :key="tab"
                  class="tab-item"
                  :class="{ active: activeTradeTab === tab }"
                  @click="onTradeTab(tab)"
                >
                  {{ tab }}
                </span>
              </div>
            </div>
            <TradeTrendChart :data="tradeTrend" />
          </div>
          <div class="panel-card">
            <div class="panel-header">
              <span class="panel-title">订单状态分布</span>
            </div>
            <OrderStatusChart :data="orderStatus" />
          </div>
        </div>

        <!-- 第二行：用户增长趋势 + 热门课程TOP5 -->
        <div class="row-2col">
          <div class="panel-card">
            <div class="panel-header">
              <span class="panel-title">用户增长趋势</span>
              <el-icon color="#909399" style="cursor: pointer"><Rank /></el-icon>
            </div>
            <UserGrowthChart :data="userGrowth" />
          </div>
          <div class="panel-card">
            <div class="panel-header">
              <span class="panel-title">热门课程TOP5</span>
              <span class="panel-more" @click="go('/course/list')">更多 <el-icon><ArrowRight /></el-icon></span>
            </div>
            <div class="hot-course-head">报名人数</div>
            <ul class="hot-course-list">
              <li v-for="course in hotCourses" :key="course.rank" class="hot-course-item">
                <span class="rank-badge" :class="`rank-${course.rank}`">{{ course.rank }}</span>
                <span class="course-name">{{ course.name }}</span>
                <span class="course-price">{{ course.price }}</span>
                <span class="course-count">{{ course.count }}</span>
              </li>
            </ul>
          </div>
        </div>

        <!-- 第三行：最新订单 -->
        <div class="panel-card">
          <div class="panel-header">
            <span class="panel-title">最新订单</span>
          </div>
          <el-table :data="latestOrders" style="width: 100%">
            <el-table-column prop="orderNo" label="订单号" min-width="150" />
            <el-table-column prop="student" label="学生/家长" min-width="100" />
            <el-table-column prop="teacher" label="教师" min-width="90" />
            <el-table-column prop="course" label="课程" min-width="170" />
            <el-table-column prop="amount" label="金额" min-width="100" />
            <el-table-column label="状态" min-width="90">
              <template #default="{ row }">
                <span
                  class="status-tag"
                  :style="{
                    color: orderStatusTag[row.status]?.color,
                    background: orderStatusTag[row.status]?.bg
                  }"
                >
                  {{ row.status }}
                </span>
              </template>
            </el-table-column>
            <el-table-column prop="time" label="下单时间" min-width="160" />
            <el-table-column label="操作" width="70" align="center">
              <template #default="{ row }">
                <el-link type="primary" :underline="false" @click="viewOrder(row)">查看</el-link>
              </template>
            </el-table-column>
          </el-table>
          <div class="table-more" @click="go('/order/list')">
            查看更多订单
            <el-icon :size="13"><ArrowRight /></el-icon>
          </div>
        </div>
      </div>

      <!-- 右侧栏 -->
      <div class="main-right">
        <!-- 系统公告 -->
        <div class="panel-card">
          <div class="panel-header">
            <span class="panel-title">系统公告</span>
            <span class="panel-more" @click="go('/content/notice')">更多 <el-icon><ArrowRight /></el-icon></span>
          </div>
          <ul class="notice-list">
            <li v-for="notice in notices" :key="notice.title" class="notice-item">
              <span v-if="notice.top" class="notice-top-tag">置顶</span>
              <span v-else class="notice-dot" :style="{ background: notice.dot }"></span>
              <span class="notice-title" @click="go('/content/notice')">{{ notice.title }}</span>
              <span class="notice-date">{{ notice.date }}</span>
            </li>
          </ul>
          <el-button class="publish-btn" @click="onPublish">
            <el-icon style="margin-right: 6px"><Plus /></el-icon>发布公告
          </el-button>
        </div>

        <!-- 快捷操作 -->
        <div class="panel-card">
          <div class="panel-header">
            <span class="panel-title">快捷操作</span>
          </div>
          <div class="quick-grid">
            <div v-for="action in quickActions" :key="action.label" class="quick-item" @click="go(action.path)">
              <div class="quick-icon" :style="{ background: action.bg }">
                <el-icon :size="20" :color="action.color">
                  <component :is="action.icon" />
                </el-icon>
              </div>
              <span class="quick-label">{{ action.label }}</span>
            </div>
          </div>
        </div>

        <!-- 待处理事项 -->
        <div class="panel-card">
          <div class="panel-header">
            <span class="panel-title">待处理事项</span>
            <span class="panel-more" @click="go('/user/teacher')">更多 <el-icon><ArrowRight /></el-icon></span>
          </div>
          <ul class="todo-list">
            <li v-for="todo in todoItems" :key="todo.label" class="todo-item" @click="go(todo.path)">
              <el-icon :size="15" color="#606266"><component :is="todo.icon" /></el-icon>
              <span class="todo-label">{{ todo.label }}</span>
              <span class="todo-count">{{ todo.count }}</span>
            </li>
          </ul>
        </div>

        <!-- 平台使用统计 -->
        <div class="panel-card">
          <div class="panel-header">
            <span class="panel-title">平台使用统计</span>
            <span class="panel-more" @click="go('/finance/income')">更多 <el-icon><ArrowRight /></el-icon></span>
          </div>
          <ul class="stats-list">
            <li v-for="stat in platformStats" :key="stat.label" class="stats-item">
              <el-icon :size="15" color="#909399"><component :is="stat.icon" /></el-icon>
              <span class="stats-label">{{ stat.label }}</span>
              <span class="stats-value">{{ stat.value }}</span>
            </li>
          </ul>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import TradeTrendChart from './components/TradeTrendChart.vue'
import OrderStatusChart from './components/OrderStatusChart.vue'
import UserGrowthChart from './components/UserGrowthChart.vue'
import { dashboardApi } from '@/api'
import { getAdmin } from '@/api/request'
// 纯展示性 UI 配置（图标/配色/入口）仍取自本地常量
import { quickActions, orderStatusTag } from '@/constants'

const router = useRouter()
const adminName = getAdmin()?.name || '管理员'

const weekdays = ['日', '一', '二', '三', '四', '五', '六']
const now = new Date()
const todayText = `今天是 ${now.getFullYear()}年${now.getMonth() + 1}月${now.getDate()}日 星期${weekdays[now.getDay()]}`

const dateRange = ref<[string, string]>(['2024-05-16', '2024-05-23'])
const tradeTabs = ['今日', '近7日', '近30日']
const tradeRangeMap: Record<string, string> = { 今日: 'today', 近7日: '7d', 近30日: '30d' }
const activeTradeTab = ref('近7日')

const statCards = ref<any[]>([])
const tradeTrend = ref<any>(null)
const orderStatus = ref<any[]>([])
const userGrowth = ref<any>(null)
const hotCourses = ref<any[]>([])
const notices = ref<any[]>([])
const latestOrders = ref<any[]>([])
const todoItems = ref<any[]>([])
const platformStats = ref<any[]>([])

const go = (path: string, query?: Record<string, any>) => router.push({ path, query })

const loadData = async () => {
  const data = await dashboardApi.overview()
  statCards.value = data.statCards || []
  orderStatus.value = data.orderStatus || []
  userGrowth.value = data.userGrowth
  hotCourses.value = data.hotCourses || []
  notices.value = data.notices || []
  latestOrders.value = data.latestOrders || []
  todoItems.value = data.todoItems || []
  platformStats.value = data.platformStats || []
  // 趋势图按当前选中区间取数（默认近7日直接复用聚合接口数据）
  if (activeTradeTab.value === '近7日') {
    tradeTrend.value = data.tradeTrend
  } else {
    tradeTrend.value = await dashboardApi.tradeTrend(tradeRangeMap[activeTradeTab.value])
  }
}

onMounted(loadData)

/** 切换交易趋势区间：按区间重新拉取图表数据 */
const onTradeTab = async (tab: string) => {
  if (activeTradeTab.value === tab) return
  activeTradeTab.value = tab
  tradeTrend.value = await dashboardApi.tradeTrend(tradeRangeMap[tab])
}

const viewOrder = (row: Record<string, any>) => {
  go('/order/list', { keyword: row.orderNo })
}

const onRefresh = async () => {
  await loadData()
  ElMessage.success('数据已刷新')
}

const onPublish = () => {
  go('/content/notice', { action: 'create' })
}
</script>

<style scoped>
.breadcrumb {
  margin-bottom: 16px;
}

/* 欢迎行 */
.welcome-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
}

.welcome-title {
  font-size: 20px;
  font-weight: 700;
  color: #1f2d3d;
}

.welcome-date {
  font-size: 13px;
  color: #909399;
  margin-left: 10px;
}

.welcome-actions {
  display: flex;
  align-items: center;
  gap: 10px;
}

.date-range {
  width: 260px;
}

.refresh-btn {
  padding: 8px 12px;
}

/* 核心数据卡片 */
.stat-cards {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 16px;
  margin-bottom: 20px;
}

.stat-card {
  background: #fff;
  border-radius: 8px;
  padding: 18px;
  box-shadow: 0 1px 4px rgba(21, 34, 66, 0.06);
}

.stat-top {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
}

.stat-title {
  font-size: 13px;
  color: #909399;
  margin-bottom: 8px;
}

.stat-value {
  font-size: 24px;
  font-weight: 700;
  color: #1f2d3d;
  white-space: nowrap;
}

.stat-icon {
  width: 42px;
  height: 42px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.stat-bottom {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 14px;
}

.stat-sub {
  font-size: 12px;
  color: #909399;
  white-space: nowrap;
}

.stat-rate {
  font-size: 12px;
  font-weight: 600;
  display: inline-flex;
  align-items: center;
}

.stat-rate.up {
  color: #f04c4c;
}

.stat-rate.down {
  color: #16b777;
}

/* 主体两栏布局 */
.main-grid {
  display: grid;
  grid-template-columns: 1fr 300px;
  gap: 16px;
  align-items: start;
}

.main-left {
  display: flex;
  flex-direction: column;
  gap: 16px;
  min-width: 0;
}

.main-right {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.row-2col {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

/* 交易趋势 tab */
.tab-group {
  display: flex;
  background: #f2f3f7;
  border-radius: 6px;
  padding: 3px;
}

.tab-item {
  font-size: 12px;
  color: #606266;
  padding: 4px 12px;
  border-radius: 4px;
  cursor: pointer;
}

.tab-item.active {
  background: #141d38;
  color: #fff;
}

.panel-more {
  cursor: pointer;
}

.panel-more:hover {
  color: #3b6ef5;
}

/* 热门课程 */
.hot-course-head {
  text-align: right;
  font-size: 12px;
  color: #909399;
  padding-bottom: 10px;
  border-bottom: 1px solid #f0f2f5;
}

.hot-course-list {
  display: flex;
  flex-direction: column;
}

.hot-course-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 13px 0;
  border-bottom: 1px solid #f7f8fa;
}

.hot-course-item:last-child {
  border-bottom: none;
}

.rank-badge {
  width: 20px;
  height: 20px;
  border-radius: 5px;
  font-size: 12px;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  flex-shrink: 0;
}

.rank-1 {
  background: #f04c4c;
}

.rank-2 {
  background: #f59a23;
}

.rank-3 {
  background: #f7c948;
}

.rank-4,
.rank-5 {
  background: #f2f3f7;
  color: #909399;
}

.course-name {
  flex: 1;
  font-size: 13px;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.course-price {
  font-size: 12px;
  color: #f59a23;
  white-space: nowrap;
}

.course-count {
  width: 44px;
  text-align: right;
  font-size: 13px;
  font-weight: 600;
  color: #303133;
}

/* 最新订单表格 */
.status-tag {
  display: inline-block;
  font-size: 12px;
  padding: 3px 10px;
  border-radius: 4px;
  white-space: nowrap;
}

.table-more {
  text-align: center;
  font-size: 13px;
  color: #3b6ef5;
  padding-top: 16px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 4px;
}

/* 系统公告 */
.notice-list {
  display: flex;
  flex-direction: column;
}

.notice-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 9px 0;
}

.notice-top-tag {
  background: #141d38;
  color: #fff;
  font-size: 11px;
  padding: 1px 6px;
  border-radius: 3px;
  flex-shrink: 0;
}

.notice-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  flex-shrink: 0;
}

.notice-title {
  flex: 1;
  font-size: 13px;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  cursor: pointer;
}

.notice-title:hover {
  color: #3b6ef5;
}

.notice-date {
  font-size: 12px;
  color: #c0c4cc;
  white-space: nowrap;
}

.publish-btn {
  width: 100%;
  margin-top: 14px;
  background: #141d38;
  color: #fff;
  border: none;
  height: 38px;
  border-radius: 6px;
}

.publish-btn:hover {
  background: #1c2747;
  color: #fff;
}

/* 快捷操作 */
.quick-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 18px 8px;
}

.quick-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  cursor: pointer;
}

.quick-item:hover .quick-label {
  color: #3b6ef5;
}

.quick-icon {
  width: 44px;
  height: 44px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.quick-label {
  font-size: 12px;
  color: #606266;
  white-space: nowrap;
}

/* 待处理事项 */
.todo-list {
  display: flex;
  flex-direction: column;
}

.todo-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 0;
  cursor: pointer;
}

.todo-label {
  flex: 1;
  font-size: 13px;
  color: #303133;
}

.todo-item:hover .todo-label {
  color: #3b6ef5;
}

.todo-count {
  min-width: 28px;
  height: 20px;
  line-height: 20px;
  text-align: center;
  background: #f04c4c;
  color: #fff;
  font-size: 12px;
  border-radius: 10px;
  padding: 0 7px;
}

/* 平台使用统计 */
.stats-list {
  display: flex;
  flex-direction: column;
}

.stats-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 0;
}

.stats-label {
  flex: 1;
  font-size: 13px;
  color: #606266;
}

.stats-value {
  font-size: 14px;
  font-weight: 700;
  color: #1f2d3d;
}

/* 响应式 */
@media (max-width: 1600px) {
  .stat-cards {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 1280px) {
  .main-grid {
    grid-template-columns: 1fr;
  }

  .row-2col {
    grid-template-columns: 1fr;
  }
}
</style>
