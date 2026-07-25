/**
 * 财务管理模块 Mock 数据（收入统计 / 提现 / 账单流水）
 */

/** 收入统计卡片 */
export const incomeCards = [
  { title: '平台收入', value: '¥1,285,600', sub: '本月 ¥285,600', rate: '12.5%', up: true, icon: 'Money', color: '#3b6ef5', bg: '#e8f0fe' },
  { title: '教师收入', value: '¥1,028,480', sub: '本月 ¥228,480', rate: '11.8%', up: true, icon: 'Wallet', color: '#16b777', bg: '#e6f8f0' },
  { title: '平台服务费', value: '¥257,120', sub: '本月 ¥57,120', rate: '15.2%', up: true, icon: 'Coin', color: '#f59a23', bg: '#fef3e6' },
  { title: '订单总金额', value: '¥1,542,720', sub: '本月 ¥342,720', rate: '13.6%', up: true, icon: 'Tickets', color: '#8b5cf6', bg: '#f1ebfe' }
]

/** 收入趋势（近6个月） */
export const incomeTrend = {
  months: ['2023-12', '2024-01', '2024-02', '2024-03', '2024-04', '2024-05'],
  platform: [156000, 172000, 148000, 198000, 236000, 285600],
  teacher: [124800, 137600, 118400, 158400, 188800, 228480]
}

/** 收入来源分布 */
export const incomeSource = [
  { name: '一对一辅导', value: 685600, color: '#3b6ef5' },
  { name: '班课课程', value: 342100, color: '#16b777' },
  { name: '竞赛辅导', value: 156300, color: '#f59a23' },
  { name: '兴趣课程', value: 101600, color: '#8b5cf6' }
]

/** 教师提现申请 */
export const withdrawals = [
  {
    id: 1, withdrawNo: 'TX202405230001', teacher: '李老师', amount: '¥12,500.00',
    bankCard: '招商银行 **** 6688', applyTime: '2024-05-23 10:20:35', status: '待审核'
  },
  {
    id: 2, withdrawNo: 'TX202405230002', teacher: '王老师', amount: '¥8,600.00',
    bankCard: '工商银行 **** 1234', applyTime: '2024-05-23 09:45:12', status: '待审核'
  },
  {
    id: 3, withdrawNo: 'TX202405220005', teacher: '陈老师', amount: '¥15,800.00',
    bankCard: '建设银行 **** 5566', applyTime: '2024-05-22 16:30:48', status: '待打款'
  },
  {
    id: 4, withdrawNo: 'TX202405220003', teacher: '张老师', amount: '¥6,200.00',
    bankCard: '农业银行 **** 8899', applyTime: '2024-05-22 11:15:20', status: '已打款'
  },
  {
    id: 5, withdrawNo: 'TX202405210004', teacher: '刘老师', amount: '¥4,500.00',
    bankCard: '交通银行 **** 3377', applyTime: '2024-05-21 14:52:06', status: '已打款'
  },
  {
    id: 6, withdrawNo: 'TX202405200002', teacher: '黄老师', amount: '¥1,200.00',
    bankCard: '中国银行 **** 2211', applyTime: '2024-05-20 09:08:33', status: '已拒绝'
  }
]

/** 提现状态标签样式 */
export const withdrawTagMap: Record<string, { color: string; bg: string }> = {
  待审核: { color: '#f59a23', bg: '#fef3e6' },
  待打款: { color: '#3b6ef5', bg: '#e8f0fe' },
  已打款: { color: '#16b777', bg: '#e6f8f0' },
  已拒绝: { color: '#909399', bg: '#f4f4f5' }
}

/** 交易流水 */
export const bills = [
  { id: 1, billNo: 'LS202405230012', orderNo: 'DD202405230004', amount: '+¥180.00', type: '课程收入', time: '2024-05-23 14:16:08' },
  { id: 2, billNo: 'LS202405230011', orderNo: 'DD202405230003', amount: '+¥100.00', type: '课程收入', time: '2024-05-23 14:21:33' },
  { id: 3, billNo: 'LS202405230010', orderNo: 'DD202405230002', amount: '+¥120.00', type: '课程收入', time: '2024-05-23 14:26:02' },
  { id: 4, billNo: 'LS202405230009', orderNo: 'TX202405220003', amount: '-¥6,200.00', type: '教师提现', time: '2024-05-23 10:05:44' },
  { id: 5, billNo: 'LS202405220028', orderNo: 'DD202405220089', amount: '+¥240.00', type: '课程收入', time: '2024-05-22 10:36:20' },
  { id: 6, billNo: 'LS202405220026', orderNo: 'TK202405190004', amount: '-¥360.00', type: '订单退款', time: '2024-05-22 09:40:15' },
  { id: 7, billNo: 'LS202405210019', orderNo: 'DD202405210063', amount: '+¥100.00', type: '课程收入', time: '2024-05-21 15:49:14' },
  { id: 8, billNo: 'LS202405210018', orderNo: 'TX202405210004', amount: '-¥4,500.00', type: '教师提现', time: '2024-05-21 15:10:02' },
  { id: 9, billNo: 'LS202405210015', orderNo: 'DD202405210058', amount: '+¥36.00', type: '平台服务费', time: '2024-05-21 12:22:40' },
  { id: 10, billNo: 'LS202405200008', orderNo: 'TK202405210002', amount: '-¥100.00', type: '订单退款', time: '2024-05-20 18:33:51' }
]

/** 交易类型选项 */
export const billTypeOptions = ['全部', '课程收入', '平台服务费', '教师提现', '订单退款']
