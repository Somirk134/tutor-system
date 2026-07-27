import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'
import Layout from '@/layout/index.vue'
import { getToken, getAdmin } from '@/api/request'

const routes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/',
    component: Layout,
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '数据概览' }
      },
      // 用户管理
      { path: 'user/student', name: 'Student', component: () => import('@/views/user/student.vue'), meta: { title: '学生管理', parent: '用户管理' } },
      { path: 'user/parent', name: 'Parent', component: () => import('@/views/user/parent.vue'), meta: { title: '家长管理', parent: '用户管理' } },
      { path: 'user/teacher', name: 'Teacher', component: () => import('@/views/user/teacher.vue'), meta: { title: '教师管理', parent: '用户管理' } },
      // 课程管理
      { path: 'course/list', name: 'CourseList', component: () => import('@/views/course/list.vue'), meta: { title: '课程管理', parent: '课程管理' } },
      { path: 'course/category', name: 'CourseCategory', component: () => import('@/views/course/category.vue'), meta: { title: '课程分类', parent: '课程管理' } },
      { path: 'course/audit', name: 'CourseAudit', component: () => import('@/views/course/audit.vue'), meta: { title: '课程审核', parent: '课程管理' } },
      // 订单管理
      { path: 'order/list', name: 'OrderList', component: () => import('@/views/order/list.vue'), meta: { title: '订单管理', parent: '订单管理' } },
      { path: 'order/review', name: 'OrderReview', component: () => import('@/views/order/review.vue'), meta: { title: '评价管理', parent: '订单管理' } },
      { path: 'order/refund', name: 'OrderRefund', component: () => import('@/views/order/refund.vue'), meta: { title: '退款管理', parent: '订单管理' } },
      // 课堂管理
      { path: 'teaching/lesson', name: 'Lesson', component: () => import('@/views/teaching/lesson.vue'), meta: { title: '课堂管理', parent: '课堂管理' } },
      { path: 'teaching/homework', name: 'Homework', component: () => import('@/views/teaching/homework.vue'), meta: { title: '作业管理', parent: '课堂管理' } },
      { path: 'teaching/schedule', name: 'Schedule', component: () => import('@/views/teaching/schedule.vue'), meta: { title: '课表管理', parent: '课堂管理' } },
      { path: 'teaching/report', name: 'Report', component: () => import('@/views/teaching/report.vue'), meta: { title: '学习报告', parent: '课堂管理' } },
      // 财务管理
      { path: 'finance/income', name: 'Income', component: () => import('@/views/finance/income.vue'), meta: { title: '收入管理', parent: '财务管理' } },
      { path: 'finance/withdraw', name: 'Withdraw', component: () => import('@/views/finance/withdraw.vue'), meta: { title: '提现管理', parent: '财务管理' } },
      { path: 'finance/bill', name: 'Bill', component: () => import('@/views/finance/bill.vue'), meta: { title: '账单明细', parent: '财务管理' } },
      // 内容管理
      { path: 'content/notice', name: 'Notice', component: () => import('@/views/content/notice.vue'), meta: { title: '公告管理', parent: '内容管理' } },
      { path: 'content/banner', name: 'Banner', component: () => import('@/views/content/banner.vue'), meta: { title: '轮播图管理', parent: '内容管理' } },
      { path: 'content/recommend', name: 'Recommend', component: () => import('@/views/content/recommend.vue'), meta: { title: '推荐中心', parent: '内容管理' } },
      // 系统
      { path: 'system/role', name: 'Role', component: () => import('@/views/system/role.vue'), meta: { title: '角色权限' } },
      { path: 'system/setting', name: 'Setting', component: () => import('@/views/system/setting.vue'), meta: { title: '系统设置' } },
      // 账号
      { path: 'profile', name: 'Profile', component: () => import('@/views/profile/index.vue'), meta: { title: '个人中心' } }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路径前缀 -> 模块权限码（与后端 SaTokenConfig 拦截口径一致）
const PERM_PREFIX: Record<string, string> = {
  '/dashboard': 'dashboard',
  '/user': 'user',
  '/course': 'course',
  '/order': 'order',
  '/teaching': 'teaching',
  '/finance': 'finance',
  '/content': 'content',
  '/system': 'system'
}

// 登录守卫：未登录一律去登录页，已登录访问登录页则回首页；无模块权限时重定向个人中心
router.beforeEach((to) => {
  const logged = !!getToken()
  if (!logged && to.path !== '/login') {
    return { path: '/login' }
  }
  if (logged && to.path === '/login') {
    return { path: '/' }
  }
  if (logged) {
    const perms = getAdmin()?.perms || []
    const hasPerm = (code: string) => perms.includes('*') || perms.includes(code)
    const prefix = Object.keys(PERM_PREFIX).find(p => to.path === p || to.path.startsWith(p + '/'))
    if (prefix && !hasPerm(PERM_PREFIX[prefix])) {
      return hasPerm('dashboard') && to.path !== '/dashboard' ? { path: '/dashboard' } : { path: '/profile' }
    }
  }
  return true
})

router.afterEach((to) => {
  const title = (to.meta.title as string) || ''
  document.title = title ? `${title} - TutorLink 家教平台管理系统` : 'TutorLink 家教平台管理系统'
})

export default router
