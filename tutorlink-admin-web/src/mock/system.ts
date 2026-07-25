/**
 * 系统管理模块 Mock 数据（管理员 / 角色权限 / 菜单 / 操作日志）
 */

/** 管理员列表 */
export const admins = [
  { id: 1, username: 'admin', name: '管理员', role: '超级管理员', phone: '138****0000', lastLogin: '2024-05-23 08:30:15', status: '启用' },
  { id: 2, username: 'operator01', name: '张运营', role: '运营管理员', phone: '139****1122', lastLogin: '2024-05-23 09:12:40', status: '启用' },
  { id: 3, username: 'auditor01', name: '李审核', role: '教师审核员', phone: '137****3344', lastLogin: '2024-05-22 17:45:22', status: '启用' },
  { id: 4, username: 'service01', name: '王客服', role: '客服人员', phone: '136****5566', lastLogin: '2024-05-23 10:05:38', status: '启用' },
  { id: 5, username: 'finance01', name: '赵财务', role: '财务人员', phone: '135****7788', lastLogin: '2024-05-22 16:20:11', status: '启用' },
  { id: 6, username: 'analyst01', name: '钱分析', role: '数据分析员', phone: '188****9900', lastLogin: '2024-05-20 14:33:56', status: '禁用' }
]

/** 角色列表（RBAC） */
export const roles = [
  { id: 1, name: '超级管理员', code: 'SUPER_ADMIN', desc: '拥有全部权限', memberCount: 1, permissions: ['全部权限'] },
  { id: 2, name: '运营管理员', code: 'OPERATOR', desc: '用户、课程、订单运营', memberCount: 3, permissions: ['用户管理', '课程管理', '订单管理', '内容管理'] },
  { id: 3, name: '教师审核员', code: 'AUDITOR', desc: '教师认证审核', memberCount: 2, permissions: ['教师管理', '课程审核'] },
  { id: 4, name: '客服人员', code: 'SERVICE', desc: '投诉处理', memberCount: 4, permissions: ['订单管理', '评价管理', '退款管理'] },
  { id: 5, name: '财务人员', code: 'FINANCE', desc: '资金管理', memberCount: 2, permissions: ['财务管理', '提现管理', '账单明细'] },
  { id: 6, name: '数据分析员', code: 'ANALYST', desc: '数据查看', memberCount: 1, permissions: ['数据概览'] }
]

/** 菜单树（动态菜单） */
export const menuTree = [
  { id: 1, name: '数据概览', path: '/dashboard', sort: 1, status: '启用' },
  {
    id: 2, name: '用户管理', path: '/user', sort: 2, status: '启用',
    children: [
      { id: 21, name: '学生管理', path: '/user/student', sort: 1, status: '启用' },
      { id: 22, name: '家长管理', path: '/user/parent', sort: 2, status: '启用' },
      { id: 23, name: '教师管理', path: '/user/teacher', sort: 3, status: '启用' }
    ]
  },
  {
    id: 3, name: '课程管理', path: '/course', sort: 3, status: '启用',
    children: [
      { id: 31, name: '课程管理', path: '/course/list', sort: 1, status: '启用' },
      { id: 32, name: '课程分类', path: '/course/category', sort: 2, status: '启用' },
      { id: 33, name: '课程审核', path: '/course/audit', sort: 3, status: '启用' }
    ]
  },
  {
    id: 4, name: '订单管理', path: '/order', sort: 4, status: '启用',
    children: [
      { id: 41, name: '订单管理', path: '/order/list', sort: 1, status: '启用' },
      { id: 42, name: '评价管理', path: '/order/review', sort: 2, status: '启用' },
      { id: 43, name: '退款管理', path: '/order/refund', sort: 3, status: '启用' }
    ]
  },
  {
    id: 5, name: '教学管理', path: '/teaching', sort: 5, status: '启用',
    children: [
      { id: 51, name: '上课管理', path: '/teaching/lesson', sort: 1, status: '启用' },
      { id: 52, name: '课表管理', path: '/teaching/schedule', sort: 2, status: '启用' },
      { id: 53, name: '学习报告', path: '/teaching/report', sort: 3, status: '启用' }
    ]
  },
  {
    id: 6, name: '财务管理', path: '/finance', sort: 6, status: '启用',
    children: [
      { id: 61, name: '收入管理', path: '/finance/income', sort: 1, status: '启用' },
      { id: 62, name: '提现管理', path: '/finance/withdraw', sort: 2, status: '启用' },
      { id: 63, name: '账单明细', path: '/finance/bill', sort: 3, status: '启用' }
    ]
  },
  {
    id: 7, name: '内容管理', path: '/content', sort: 7, status: '启用',
    children: [
      { id: 71, name: '公告管理', path: '/content/notice', sort: 1, status: '启用' },
      { id: 72, name: '轮播图管理', path: '/content/banner', sort: 2, status: '启用' },
      { id: 73, name: '推荐中心', path: '/content/recommend', sort: 3, status: '启用' }
    ]
  },
  { id: 8, name: '角色权限', path: '/system/role', sort: 8, status: '启用' },
  { id: 9, name: '系统设置', path: '/system/setting', sort: 9, status: '启用' }
]

/** 操作日志 */
export const operationLogs = [
  { id: 1, operator: '管理员', module: '教师管理', action: '通过教师认证审核（孙老师）', ip: '192.168.1.100', time: '2024-05-23 10:35:20' },
  { id: 2, operator: '李审核', module: '课程审核', action: '通过课程审核（初中物理实验专题）', ip: '192.168.1.105', time: '2024-05-23 10:12:08' },
  { id: 3, operator: '赵财务', module: '提现管理', action: '审核通过提现申请（TX202405220005）', ip: '192.168.1.110', time: '2024-05-23 09:48:33' },
  { id: 4, operator: '张运营', module: '公告管理', action: '发布公告（暑期课程优惠活动预告）', ip: '192.168.1.102', time: '2024-05-23 09:05:17' },
  { id: 5, operator: '王客服', module: '退款管理', action: '同意退款申请（TK202405210002）', ip: '192.168.1.108', time: '2024-05-22 18:22:45' },
  { id: 6, operator: '管理员', module: '角色权限', action: '编辑角色权限（运营管理员）', ip: '192.168.1.100', time: '2024-05-22 16:40:52' },
  { id: 7, operator: '张运营', module: '轮播图管理', action: '下线轮播图（物理竞赛冲刺营）', ip: '192.168.1.102', time: '2024-05-22 14:15:30' },
  { id: 8, operator: '管理员', module: '系统设置', action: '修改平台服务费率（18% -> 20%）', ip: '192.168.1.100', time: '2024-05-20 10:02:11' }
]

/** 系统设置（基础配置） */
export const systemSettings = {
  platformName: 'TutorLink 家教平台',
  platformLogo: 'logo.png',
  servicePhone: '400-888-6666',
  serviceTime: '9:00-21:00',
  serviceFeeRate: 20,
  withdrawMin: 100,
  withdrawFeeRate: 0.6,
  autoConfirmDays: 3,
  refundAuditDays: 2,
  teacherAuditNotice: true,
  courseAuditNotice: true,
  orderNotice: true,
  maintenanceMode: false
}
