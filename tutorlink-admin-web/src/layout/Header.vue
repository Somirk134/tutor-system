<template>
  <header class="header">
    <!-- 左侧：折叠按钮 -->
    <div class="header-left">
      <el-icon class="collapse-btn" :size="20" @click="$emit('toggle')">
        <Fold v-if="!collapsed" />
        <Expand v-else />
      </el-icon>
    </div>

    <!-- 右侧：搜索 / 消息 / 管理员 -->
    <div class="header-right">
      <el-popover placement="bottom" :width="300" trigger="click" :visible="searchVisible" popper-class="header-pop">
        <template #reference>
          <div class="header-search">
            <el-icon :size="15" color="#909399"><Search /></el-icon>
            <input
              v-model="searchText"
              class="search-input"
              type="text"
              placeholder="搜索功能、用户、订单等..."
              @focus="searchVisible = true"
              @blur="onSearchBlur"
              @keyup.enter="onSearchEnter"
            />
          </div>
        </template>
        <div class="pop-panel">
          <div class="pop-title">功能导航</div>
          <div v-if="matchedMenus.length" class="pop-list">
            <div v-for="menu in matchedMenus" :key="menu.path" class="pop-item" @mousedown.prevent="goSearch(menu.path)">
              <span class="pop-item-title">{{ menu.title }}</span>
              <span class="pop-item-sub">{{ menu.parent }}</span>
            </div>
          </div>
          <div v-else class="pop-empty">未找到匹配的功能</div>
        </div>
      </el-popover>

      <!-- 通知（待办提醒） -->
      <el-popover placement="bottom" :width="300" trigger="click" popper-class="header-pop">
        <template #reference>
          <el-badge :value="noti.todoTotal" :max="99" :hidden="!noti.todoTotal" class="header-badge">
            <el-icon class="header-icon" :size="19"><Bell /></el-icon>
          </el-badge>
        </template>
        <div class="pop-panel">
          <div class="pop-title">待办提醒</div>
          <div class="pop-list">
            <div v-for="item in noti.todos" :key="item.label" class="pop-item" @click="go(item.path)">
              <span class="pop-item-title">{{ item.label }}</span>
              <span class="pop-count" :class="{ zero: !item.count }">{{ item.count }}</span>
            </div>
          </div>
        </div>
      </el-popover>

      <!-- 消息（最新评价） -->
      <el-popover placement="bottom" :width="320" trigger="click" popper-class="header-pop">
        <template #reference>
          <el-badge :value="noti.messages.length" :max="99" :hidden="!noti.messages.length" class="header-badge">
            <el-icon class="header-icon" :size="19"><ChatDotRound /></el-icon>
          </el-badge>
        </template>
        <div class="pop-panel">
          <div class="pop-title">最新评价</div>
          <div v-if="noti.messages.length" class="pop-list">
            <div v-for="msg in noti.messages" :key="msg.title + msg.time" class="pop-item column" @click="go('/order/review')">
              <div class="pop-item-row">
                <span class="pop-item-title">{{ msg.title }}</span>
                <span class="pop-item-time">{{ msg.time }}</span>
              </div>
              <div class="pop-item-desc">{{ msg.desc }}</div>
            </div>
          </div>
          <div v-else class="pop-empty">暂无消息</div>
          <div class="pop-footer" @click="go('/order/review')">查看全部评价</div>
        </div>
      </el-popover>

      <!-- 信封（系统公告） -->
      <el-popover placement="bottom" :width="300" trigger="click" popper-class="header-pop">
        <template #reference>
          <el-badge :value="noti.notices.length" :max="99" :hidden="!noti.notices.length" class="header-badge">
            <el-icon class="header-icon" :size="19"><Message /></el-icon>
          </el-badge>
        </template>
        <div class="pop-panel">
          <div class="pop-title">系统公告</div>
          <div v-if="noti.notices.length" class="pop-list">
            <div v-for="n in noti.notices" :key="n.title" class="pop-item" @click="go('/content/notice')">
              <span v-if="n.top" class="pop-top-tag">置顶</span>
              <span class="pop-item-title">{{ n.title }}</span>
              <span class="pop-item-time">{{ n.time }}</span>
            </div>
          </div>
          <div v-else class="pop-empty">暂无公告</div>
          <div class="pop-footer" @click="go('/content/notice')">查看全部公告</div>
        </div>
      </el-popover>

      <el-dropdown trigger="click" @command="onCommand">
        <div class="header-admin">
          <el-avatar :size="36" src="https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png" />
          <div class="admin-info">
            <div class="admin-name">{{ admin?.name || '管理员' }}</div>
            <div class="admin-role">{{ admin?.role || '—' }}</div>
          </div>
          <el-icon :size="12" color="#909399"><ArrowDown /></el-icon>
        </div>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item command="profile">个人中心</el-dropdown-item>
            <el-dropdown-item command="password">修改密码</el-dropdown-item>
            <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
  </header>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { authApi, dashboardApi } from '@/api'
import { getAdmin, clearAuth } from '@/api/request'

defineProps<{ collapsed: boolean }>()
defineEmits<{ (e: 'toggle'): void }>()

const router = useRouter()
const admin = ref(getAdmin())

/** 顶栏通知汇总（待办/评价消息/公告），来自后端实时统计 */
const noti = ref<{ todos: any[]; todoTotal: number; messages: any[]; notices: any[] }>({
  todos: [],
  todoTotal: 0,
  messages: [],
  notices: []
})

onMounted(async () => {
  try {
    noti.value = await dashboardApi.notifications()
  } catch {
    // 拉取失败保持空面板，不阻塞页面
  }
})

const go = (path: string) => router.push(path)

// ==================== 功能搜索 ====================
const menuIndex = [
  { title: '数据概览', parent: '首页', path: '/dashboard' },
  { title: '学生管理', parent: '用户管理', path: '/user/student' },
  { title: '家长管理', parent: '用户管理', path: '/user/parent' },
  { title: '教师管理', parent: '用户管理', path: '/user/teacher' },
  { title: '课程管理', parent: '课程管理', path: '/course/list' },
  { title: '课程分类', parent: '课程管理', path: '/course/category' },
  { title: '课程审核', parent: '课程管理', path: '/course/audit' },
  { title: '订单管理', parent: '订单管理', path: '/order/list' },
  { title: '评价管理', parent: '订单管理', path: '/order/review' },
  { title: '退款管理', parent: '订单管理', path: '/order/refund' },
  { title: '课堂管理', parent: '课堂管理', path: '/teaching/lesson' },
  { title: '作业管理', parent: '课堂管理', path: '/teaching/homework' },
  { title: '课表管理', parent: '课堂管理', path: '/teaching/schedule' },
  { title: '学习报告', parent: '课堂管理', path: '/teaching/report' },
  { title: '收入管理', parent: '财务管理', path: '/finance/income' },
  { title: '提现管理', parent: '财务管理', path: '/finance/withdraw' },
  { title: '账单明细', parent: '财务管理', path: '/finance/bill' },
  { title: '公告管理', parent: '内容管理', path: '/content/notice' },
  { title: '轮播图管理', parent: '内容管理', path: '/content/banner' },
  { title: '推荐中心', parent: '内容管理', path: '/content/recommend' },
  { title: '角色权限', parent: '系统', path: '/system/role' },
  { title: '系统设置', parent: '系统', path: '/system/setting' },
  { title: '个人中心', parent: '账号', path: '/profile' }
]

const searchText = ref('')
const searchVisible = ref(false)

const matchedMenus = computed(() => {
  const kw = searchText.value.trim().toLowerCase()
  if (!kw) return menuIndex.slice(0, 8)
  return menuIndex.filter((m) => m.title.toLowerCase().includes(kw) || m.parent.toLowerCase().includes(kw))
})

const goSearch = (path: string) => {
  searchVisible.value = false
  searchText.value = ''
  go(path)
}

const onSearchEnter = () => {
  if (matchedMenus.value.length) {
    goSearch(matchedMenus.value[0].path)
  } else {
    ElMessage.warning('未找到匹配的功能')
  }
}

const onSearchBlur = () => {
  // 延迟收起，保证点击选项先触发
  setTimeout(() => (searchVisible.value = false), 150)
}

// ==================== 账号操作 ====================
const onCommand = async (command: string) => {
  if (command === 'profile') {
    router.push('/profile')
    return
  }
  if (command === 'password') {
    router.push({ path: '/profile', query: { tab: 'password' } })
    return
  }
  await ElMessageBox.confirm('确定退出登录吗？', '提示', { type: 'warning' })
  try {
    await authApi.logout()
  } catch {
    // token 已失效也照常清理本地登录态
  }
  clearAuth()
  ElMessage.success('已退出登录')
  router.push('/login')
}
</script>

<style scoped>
.header {
  height: 64px;
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  box-shadow: 0 1px 4px rgba(21, 34, 66, 0.06);
  position: relative;
  z-index: 10;
}

.collapse-btn {
  cursor: pointer;
  color: #303133;
}

.collapse-btn:hover {
  color: #3b6ef5;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 22px;
}

.header-search {
  display: flex;
  align-items: center;
  gap: 8px;
  width: 280px;
  height: 36px;
  background: #f2f3f7;
  border-radius: 18px;
  padding: 0 14px;
}

.search-input {
  flex: 1;
  border: none;
  outline: none;
  background: transparent;
  font-size: 13px;
  color: #303133;
}

.search-input::placeholder {
  color: #a8abb2;
}

.header-badge :deep(.el-badge__content) {
  font-size: 11px;
  height: 16px;
  line-height: 16px;
  padding: 0 4px;
}

.header-icon {
  color: #606266;
  cursor: pointer;
}

.header-icon:hover {
  color: #3b6ef5;
}

.header-admin {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
}

.admin-info {
  line-height: 1.3;
}

.admin-name {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
}

.admin-role {
  font-size: 12px;
  color: #909399;
}

/* 下拉面板 */
.pop-title {
  font-size: 14px;
  font-weight: 600;
  color: #1f2d3d;
  padding-bottom: 8px;
  border-bottom: 1px solid #f0f2f5;
}

.pop-list {
  max-height: 320px;
  overflow-y: auto;
}

.pop-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 9px 4px;
  border-bottom: 1px solid #f7f8fa;
  cursor: pointer;
  border-radius: 4px;
}

.pop-item:hover {
  background: #f5f7fb;
}

.pop-item.column {
  flex-direction: column;
  align-items: stretch;
  gap: 4px;
}

.pop-item-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
}

.pop-item-title {
  flex: 1;
  font-size: 13px;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.pop-item-sub {
  font-size: 12px;
  color: #c0c4cc;
}

.pop-item-time {
  font-size: 12px;
  color: #c0c4cc;
  white-space: nowrap;
}

.pop-item-desc {
  font-size: 12px;
  color: #909399;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.pop-count {
  min-width: 24px;
  height: 18px;
  line-height: 18px;
  text-align: center;
  background: #f04c4c;
  color: #fff;
  font-size: 11px;
  border-radius: 9px;
  padding: 0 6px;
}

.pop-count.zero {
  background: #e4e7ed;
  color: #909399;
}

.pop-top-tag {
  background: #141d38;
  color: #fff;
  font-size: 11px;
  padding: 1px 6px;
  border-radius: 3px;
  flex-shrink: 0;
}

.pop-footer {
  text-align: center;
  font-size: 13px;
  color: #3b6ef5;
  padding-top: 10px;
  cursor: pointer;
}

.pop-empty {
  text-align: center;
  font-size: 13px;
  color: #909399;
  padding: 24px 0;
}
</style>
