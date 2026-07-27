<template>
  <aside class="sidebar" :class="{ collapsed }">
    <!-- Logo -->
    <div class="sidebar-logo">
      <div class="logo-icon">
        <svg viewBox="0 0 48 48" width="26" height="26">
          <path
            d="M24 10l16 7-16 7-16-7 16-7zm-10 12v7c0 3 4.5 5.5 10 5.5s10-2.5 10-5.5v-7l-10 4.4L14 22z"
            fill="#1e2a4a"
          />
        </svg>
      </div>
      <div v-show="!collapsed" class="logo-text">
        <div class="logo-name">TutorLink</div>
        <div class="logo-desc">家教平台管理系统</div>
      </div>
    </div>

    <!-- 菜单 -->
    <el-scrollbar class="sidebar-scroll">
      <el-menu
        :default-active="activeMenu"
        :collapse="collapsed"
        :collapse-transition="false"
        background-color="#141d38"
        text-color="#a3adc8"
        active-text-color="#ffffff"
        router
        class="sidebar-menu"
      >
        <el-menu-item v-if="hasPerm('dashboard')" index="/dashboard">
          <el-icon><HomeFilled /></el-icon>
          <template #title>数据概览</template>
        </el-menu-item>

        <el-sub-menu v-for="group in visibleGroups" :key="group.title" :index="group.title">
          <template #title>
            <el-icon><component :is="group.icon" /></el-icon>
            <span>{{ group.title }}</span>
          </template>
          <el-menu-item v-for="item in group.children" :key="item.path" :index="item.path">
            <el-icon><component :is="item.icon" /></el-icon>
            <template #title>{{ item.title }}</template>
          </el-menu-item>
        </el-sub-menu>

        <el-menu-item v-if="hasPerm('system')" index="/system/role">
          <el-icon><Lock /></el-icon>
          <template #title>角色权限</template>
        </el-menu-item>
        <el-menu-item v-if="hasPerm('system')" index="/system/setting">
          <el-icon><Setting /></el-icon>
          <template #title>系统设置</template>
        </el-menu-item>
      </el-menu>
    </el-scrollbar>
  </aside>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { getAdmin } from '@/api/request'

defineProps<{ collapsed: boolean }>()

const route = useRoute()
const activeMenu = computed(() => route.path)

// 当前管理员模块权限（sys_role.perms，"*" 为全部）
const perms = getAdmin()?.perms || []
const hasPerm = (code: string) => perms.includes('*') || perms.includes(code)

const menuGroups = [
  {
    title: '用户管理',
    icon: 'User',
    perm: 'user',
    children: [
      { path: '/user/student', title: '学生管理', icon: 'User' },
      { path: '/user/parent', title: '家长管理', icon: 'Avatar' },
      { path: '/user/teacher', title: '教师管理', icon: 'UserFilled' }
    ]
  },
  {
    title: '课程管理',
    icon: 'Notebook',
    perm: 'course',
    children: [
      { path: '/course/list', title: '课程管理', icon: 'Notebook' },
      { path: '/course/category', title: '课程分类', icon: 'Menu' },
      { path: '/course/audit', title: '课程审核', icon: 'Checked' }
    ]
  },
  {
    title: '订单管理',
    icon: 'Tickets',
    perm: 'order',
    children: [
      { path: '/order/list', title: '订单管理', icon: 'Tickets' },
      { path: '/order/review', title: '评价管理', icon: 'ChatDotSquare' },
      { path: '/order/refund', title: '退款管理', icon: 'RefreshLeft' }
    ]
  },
  {
    title: '课堂管理',
    icon: 'Reading',
    perm: 'teaching',
    children: [
      { path: '/teaching/lesson', title: '课堂管理', icon: 'VideoCamera' },
      { path: '/teaching/homework', title: '作业管理', icon: 'EditPen' },
      { path: '/teaching/schedule', title: '课表管理', icon: 'Calendar' },
      { path: '/teaching/report', title: '学习报告', icon: 'DataAnalysis' }
    ]
  },
  {
    title: '财务管理',
    icon: 'Wallet',
    perm: 'finance',
    children: [
      { path: '/finance/income', title: '收入管理', icon: 'Money' },
      { path: '/finance/withdraw', title: '提现管理', icon: 'CreditCard' },
      { path: '/finance/bill', title: '账单明细', icon: 'Document' }
    ]
  },
  {
    title: '内容管理',
    icon: 'Collection',
    perm: 'content',
    children: [
      { path: '/content/notice', title: '公告管理', icon: 'Bell' },
      { path: '/content/banner', title: '轮播图管理', icon: 'Picture' },
      { path: '/content/recommend', title: '推荐中心', icon: 'Star' }
    ]
  }
]

// 按权限过滤可见菜单组
const visibleGroups = computed(() => menuGroups.filter(g => hasPerm(g.perm)))
</script>

<style scoped>
.sidebar {
  width: 220px;
  height: 100vh;
  background: #141d38;
  display: flex;
  flex-direction: column;
  flex-shrink: 0;
  transition: width 0.25s;
}

.sidebar.collapsed {
  width: 64px;
}

.sidebar-logo {
  height: 64px;
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 0 16px;
  flex-shrink: 0;
}

.logo-icon {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.logo-name {
  color: #fff;
  font-size: 17px;
  font-weight: 700;
  line-height: 22px;
  white-space: nowrap;
}

.logo-desc {
  color: #8a93b5;
  font-size: 12px;
  line-height: 16px;
  white-space: nowrap;
}

.sidebar-scroll {
  flex: 1;
  overflow: hidden;
}

.sidebar-menu {
  border-right: none;
}

.sidebar-menu :deep(.el-menu-item),
.sidebar-menu :deep(.el-sub-menu__title) {
  height: 44px;
  line-height: 44px;
  font-size: 14px;
}

.sidebar-menu :deep(.el-sub-menu .el-menu-item) {
  height: 40px;
  line-height: 40px;
  padding-left: 48px !important;
  background: #10182e;
}

.sidebar-menu :deep(.el-menu-item.is-active) {
  background: #3b6ef5;
  border-radius: 6px;
  margin: 0 8px;
  padding-left: 12px !important;
  width: calc(100% - 16px);
}

.sidebar-menu :deep(.el-menu-item:hover),
.sidebar-menu :deep(.el-sub-menu__title:hover) {
  background: #1c2747;
  color: #fff;
}

.sidebar-menu :deep(.el-menu-item.is-active:hover) {
  background: #3b6ef5;
}
</style>
