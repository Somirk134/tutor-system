/**
 * 后端接口封装（路径与 tutorlink-server Controller 一一对应）
 */
import request from './request'

export interface PageData<T = any> {
  list: T[]
  total: number
}

export type Query = Record<string, any>

// ==================== 登录认证 ====================
export const authApi = {
  login: (data: { username: string; password: string }) => request.post<any>('/auth/login', data),
  logout: () => request.post<void>('/auth/logout'),
  info: () => request.get<any>('/auth/info'),
  updateProfile: (data: { name: string; phone?: string }) => request.put<any>('/auth/profile', data),
  updatePassword: (data: { oldPassword: string; newPassword: string }) => request.put<void>('/auth/password', data)
}

// ==================== 数据概览 ====================
export const dashboardApi = {
  overview: () => request.get<any>('/dashboard/overview'),
  tradeTrend: (range: string) => request.get<any>('/dashboard/trade-trend', { params: { range } }),
  notifications: () => request.get<any>('/dashboard/notifications')
}

// ==================== 用户管理 ====================
export const userApi = {
  students: (params: Query) => request.get<PageData>('/users/students', { params }),
  updateStudent: (id: number, data: any) => request.put<void>(`/users/students/${id}`, data),
  studentStatus: (id: number, status: string) => request.put<void>(`/users/students/${id}/status`, { status }),
  deleteStudent: (id: number) => request.delete<void>(`/users/students/${id}`),

  parents: (params: Query) => request.get<PageData>('/users/parents', { params }),
  updateParent: (id: number, data: any) => request.put<void>(`/users/parents/${id}`, data),
  parentStatus: (id: number, status: string) => request.put<void>(`/users/parents/${id}/status`, { status }),
  deleteParent: (id: number) => request.delete<void>(`/users/parents/${id}`),

  teachers: (params: Query) => request.get<PageData>('/users/teachers', { params }),
  createTeacher: (data: any) => request.post<any>('/users/teachers', data),
  updateTeacher: (id: number, data: any) => request.put<void>(`/users/teachers/${id}`, data),
  deleteTeacher: (id: number) => request.delete<void>(`/users/teachers/${id}`),

  teacherAudits: (params: Query) => request.get<PageData>('/users/teacher-audits', { params }),
  approveTeacherAudit: (id: number, remark = '') => request.post<void>(`/users/teacher-audits/${id}/approve`, { remark }),
  rejectTeacherAudit: (id: number, remark = '') => request.post<void>(`/users/teacher-audits/${id}/reject`, { remark }),
  supplementTeacherAudit: (id: number, remark = '') => request.post<void>(`/users/teacher-audits/${id}/supplement`, { remark })
}

// ==================== 课程管理 ====================
export const courseApi = {
  list: (params: Query) => request.get<PageData>('/courses', { params }),
  create: (data: any) => request.post<any>('/courses', data),
  update: (id: number, data: any) => request.put<void>(`/courses/${id}`, data),
  status: (id: number, status: string) => request.put<void>(`/courses/${id}/status`, { status }),
  remove: (id: number) => request.delete<void>(`/courses/${id}`),

  audits: (params: Query) => request.get<PageData>('/courses/audits', { params }),
  approveAudit: (id: number, remark = '') => request.post<void>(`/courses/audits/${id}/approve`, { remark }),
  rejectAudit: (id: number, remark = '') => request.post<void>(`/courses/audits/${id}/reject`, { remark }),

  categories: () => request.get<any[]>('/courses/categories'),
  createCategory: (data: any) => request.post<any>('/courses/categories', data),
  updateCategory: (id: number, data: any) => request.put<void>(`/courses/categories/${id}`, data),
  deleteCategory: (id: number) => request.delete<void>(`/courses/categories/${id}`)
}

// ==================== 订单管理 ====================
export const orderApi = {
  list: (params: Query) => request.get<PageData>('/orders', { params }),
  cancel: (id: number) => request.post<void>(`/orders/${id}/cancel`),

  reviews: (params: Query) => request.get<PageData>('/orders/reviews', { params }),
  reviewStatus: (id: number, status: string) => request.put<void>(`/orders/reviews/${id}/status`, { status }),
  deleteReview: (id: number) => request.delete<void>(`/orders/reviews/${id}`),

  refunds: (params: Query) => request.get<PageData>('/orders/refunds', { params }),
  approveRefund: (id: number, remark = '') => request.post<void>(`/orders/refunds/${id}/approve`, { remark }),
  rejectRefund: (id: number, remark = '') => request.post<void>(`/orders/refunds/${id}/reject`, { remark }),
  completeRefund: (id: number) => request.post<void>(`/orders/refunds/${id}/complete`)
}

// ==================== 课堂管理 ====================
export const teachingApi = {
  lessons: (params: Query) => request.get<PageData>('/teaching/lessons', { params }),
  updateLesson: (id: number, data: any) => request.put<void>(`/teaching/lessons/${id}`, data),

  homeworks: (params: Query) => request.get<PageData>('/teaching/homeworks', { params }),
  reviewHomework: (id: number, remark = '') => request.put<void>(`/teaching/homeworks/${id}`, { remark }),

  schedules: (month?: string) => request.get<Record<string, any[]>>('/teaching/schedules', { params: { month } }),
  createSchedule: (data: any) => request.post<void>('/teaching/schedules', data),

  reports: (params: Query) => request.get<PageData>('/teaching/reports', { params })
}

// ==================== 财务管理 ====================
export const financeApi = {
  incomeOverview: () => request.get<any>('/finance/income/overview'),

  withdrawals: (params: Query) => request.get<PageData>('/finance/withdrawals', { params }),
  approveWithdrawal: (id: number) => request.post<void>(`/finance/withdrawals/${id}/approve`),
  rejectWithdrawal: (id: number, remark = '') => request.post<void>(`/finance/withdrawals/${id}/reject`, { remark }),
  payWithdrawal: (id: number) => request.post<void>(`/finance/withdrawals/${id}/pay`),

  bills: (params: Query) => request.get<PageData>('/finance/bills', { params })
}

// ==================== 内容管理 ====================
export const contentApi = {
  notices: (params: Query) => request.get<PageData>('/content/notices', { params }),
  createNotice: (data: any) => request.post<any>('/content/notices', data),
  updateNotice: (id: number, data: any) => request.put<void>(`/content/notices/${id}`, data),
  publishNotice: (id: number) => request.post<void>(`/content/notices/${id}/publish`),
  topNotice: (id: number, top: boolean) => request.put<void>(`/content/notices/${id}/top`, { top }),
  deleteNotice: (id: number) => request.delete<void>(`/content/notices/${id}`),

  banners: () => request.get<any[]>('/content/banners'),
  createBanner: (data: any) => request.post<any>('/content/banners', data),
  updateBanner: (id: number, data: any) => request.put<void>(`/content/banners/${id}`, data),
  bannerStatus: (id: number, status: string) => request.put<void>(`/content/banners/${id}/status`, { status }),
  deleteBanner: (id: number) => request.delete<void>(`/content/banners/${id}`),

  recommendTeachers: () => request.get<any[]>('/content/recommend/teachers'),
  createRecommendTeacher: (data: any) => request.post<any>('/content/recommend/teachers', data),
  recommendTeacherStatus: (id: number, status: string) => request.put<void>(`/content/recommend/teachers/${id}/status`, { status }),
  deleteRecommendTeacher: (id: number) => request.delete<void>(`/content/recommend/teachers/${id}`),

  recommendCourses: () => request.get<any[]>('/content/recommend/courses'),
  createRecommendCourse: (data: any) => request.post<any>('/content/recommend/courses', data),
  recommendCourseStatus: (id: number, status: string) => request.put<void>(`/content/recommend/courses/${id}/status`, { status }),
  deleteRecommendCourse: (id: number) => request.delete<void>(`/content/recommend/courses/${id}`),

  recommendContents: () => request.get<any[]>('/content/recommend/contents'),
  createRecommendContent: (data: any) => request.post<any>('/content/recommend/contents', data),
  recommendContentStatus: (id: number, status: string) => request.put<void>(`/content/recommend/contents/${id}/status`, { status }),
  deleteRecommendContent: (id: number) => request.delete<void>(`/content/recommend/contents/${id}`)
}

// ==================== 系统管理 ====================
export const systemApi = {
  admins: (params: Query) => request.get<PageData>('/system/admins', { params }),
  createAdmin: (data: any) => request.post<any>('/system/admins', data),
  updateAdmin: (id: number, data: any) => request.put<void>(`/system/admins/${id}`, data),
  adminStatus: (id: number, status: string) => request.put<void>(`/system/admins/${id}/status`, { status }),
  resetAdminPassword: (id: number) => request.post<void>(`/system/admins/${id}/reset-password`),
  deleteAdmin: (id: number) => request.delete<void>(`/system/admins/${id}`),

  roles: () => request.get<any[]>('/system/roles'),
  createRole: (data: any) => request.post<any>('/system/roles', data),
  updateRole: (id: number, data: any) => request.put<void>(`/system/roles/${id}`, data),
  deleteRole: (id: number) => request.delete<void>(`/system/roles/${id}`),

  menus: () => request.get<any[]>('/system/menus'),
  menuStatus: (id: number, status: string) => request.put<void>(`/system/menus/${id}/status`, { status }),

  logs: (params: Query) => request.get<PageData>('/system/logs', { params }),

  settings: () => request.get<any>('/system/settings'),
  updateSettings: (data: any) => request.put<void>('/system/settings', data)
}
