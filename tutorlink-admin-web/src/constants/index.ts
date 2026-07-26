/**
 * 纯展示型 UI 常量（标签配色、下拉选项、快捷入口配置等）
 * 业务数据一律来自后端接口，此处仅保留与后端状态值对应的样式映射
 */

/** 数据概览-快捷操作入口 */
export const quickActions = [
  { label: '添加教师', icon: 'UserFilled', color: '#16b777', bg: '#e6f8f0', path: '/user/teacher' },
  { label: '发布课程', icon: 'DocumentAdd', color: '#f59a23', bg: '#fef3e6', path: '/course/list' },
  { label: '课程审核', icon: 'Checked', color: '#3b6ef5', bg: '#e8f0fe', path: '/course/audit' },
  { label: '订单管理', icon: 'Tickets', color: '#8b5cf6', bg: '#f1ebfe', path: '/order/list' },
  { label: '用户管理', icon: 'User', color: '#3b6ef5', bg: '#e8f0fe', path: '/user/student' },
  { label: '评价管理', icon: 'ChatDotSquare', color: '#8b5cf6', bg: '#f1ebfe', path: '/order/review' },
  { label: '财务统计', icon: 'TrendCharts', color: '#f59a23', bg: '#fef3e6', path: '/finance/income' },
  { label: '系统设置', icon: 'Setting', color: '#8b5cf6', bg: '#f1ebfe', path: '/system/setting' }
]

/** 订单状态标签样式（数据概览-最新订单） */
export const orderStatusTag: Record<string, { color: string; bg: string }> = {
  待支付: { color: '#f59a23', bg: '#fef3e6' },
  待确认: { color: '#3b6ef5', bg: '#e8f0fe' },
  进行中: { color: '#3b6ef5', bg: '#e8f0fe' },
  已完成: { color: '#16b777', bg: '#e6f8f0' },
  已取消: { color: '#909399', bg: '#f4f4f5' }
}

/** 订单状态筛选选项 */
export const orderStatusOptions = ['全部', '待支付', '待确认', '进行中', '已完成', '退款中', '已取消']

/** 订单状态标签样式（订单列表） */
export const orderTagMap: Record<string, { color: string; bg: string }> = {
  待支付: { color: '#f59a23', bg: '#fef3e6' },
  待确认: { color: '#3b6ef5', bg: '#e8f0fe' },
  进行中: { color: '#3b6ef5', bg: '#e8f0fe' },
  已完成: { color: '#16b777', bg: '#e6f8f0' },
  退款中: { color: '#f04c4c', bg: '#fdeaea' },
  已取消: { color: '#909399', bg: '#f4f4f5' }
}

/** 退款状态标签样式 */
export const refundTagMap: Record<string, { color: string; bg: string }> = {
  待审核: { color: '#f59a23', bg: '#fef3e6' },
  已同意: { color: '#3b6ef5', bg: '#e8f0fe' },
  已退款: { color: '#16b777', bg: '#e6f8f0' },
  已拒绝: { color: '#909399', bg: '#f4f4f5' }
}

/** 签到/完成状态标签样式（课堂/课表） */
export const lessonTagMap: Record<string, { color: string; bg: string }> = {
  已签到: { color: '#16b777', bg: '#e6f8f0' },
  未签到: { color: '#f04c4c', bg: '#fdeaea' },
  待上课: { color: '#f59a23', bg: '#fef3e6' },
  已完成: { color: '#16b777', bg: '#e6f8f0' },
  进行中: { color: '#3b6ef5', bg: '#e8f0fe' },
  未开始: { color: '#909399', bg: '#f4f4f5' },
  已取消: { color: '#909399', bg: '#f4f4f5' }
}

/** 作业状态标签样式 */
export const homeworkTagMap: Record<string, { color: string; bg: string }> = {
  已提交: { color: '#16b777', bg: '#e6f8f0' },
  未提交: { color: '#f59a23', bg: '#fef3e6' },
  已批改: { color: '#3b6ef5', bg: '#e8f0fe' },
  待批改: { color: '#909399', bg: '#f4f4f5' }
}

/** 提现状态标签样式 */
export const withdrawTagMap: Record<string, { color: string; bg: string }> = {
  待审核: { color: '#f59a23', bg: '#fef3e6' },
  待打款: { color: '#3b6ef5', bg: '#e8f0fe' },
  已打款: { color: '#16b777', bg: '#e6f8f0' },
  已拒绝: { color: '#909399', bg: '#f4f4f5' }
}

/** 交易类型筛选选项 */
export const billTypeOptions = ['全部', '课程收入', '平台服务费', '教师提现', '订单退款']

/** 公告类型选项 */
export const noticeTypeOptions = ['平台公告', '活动通知', '系统消息']
