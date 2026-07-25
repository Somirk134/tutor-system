/**
 * 数据概览页 Mock 数据（与原型图数据保持一致）
 */

/** 核心数据卡片 */
export const statCards = [
  {
    title: '学生总数',
    value: '12,586',
    sub: '今日新增 128',
    rate: '8.2%',
    up: true,
    icon: 'User',
    color: '#3b6ef5',
    bg: '#e8f0fe'
  },
  {
    title: '家长总数',
    value: '8,942',
    sub: '今日新增 96',
    rate: '6.5%',
    up: true,
    icon: 'Avatar',
    color: '#f59a23',
    bg: '#fef3e6'
  },
  {
    title: '教师总数',
    value: '3,856',
    sub: '今日新增 48',
    rate: '5.3%',
    up: true,
    icon: 'Reading',
    color: '#8b5cf6',
    bg: '#f1ebfe'
  },
  {
    title: '课程总数',
    value: '6,892',
    sub: '今日新增 72',
    rate: '9.1%',
    up: true,
    icon: 'Notebook',
    color: '#16b777',
    bg: '#e6f8f0'
  },
  {
    title: '订单总数',
    value: '28,594',
    sub: '今日新增 362',
    rate: '12.6%',
    up: true,
    icon: 'Tickets',
    color: '#3b6ef5',
    bg: '#e8f0fe'
  },
  {
    title: '今日交易额',
    value: '¥128,560',
    sub: '昨日 ¥98,750',
    rate: '30.1%',
    up: true,
    icon: 'Money',
    color: '#f59a23',
    bg: '#fef3e6'
  }
]

/** 交易金额趋势 */
export const tradeTrend = {
  dates: ['05-16', '05-17', '05-18', '05-19', '05-20', '05-21', '05-22', '05-23'],
  values: [65000, 59000, 82000, 98000, 121000, 135000, 108000, 128560]
}

/** 订单状态分布 */
export const orderStatus = [
  { name: '待支付', value: 1486, percent: '5.2%', color: '#4053a3' },
  { name: '待确认', value: 2801, percent: '9.8%', color: '#f59a23' },
  { name: '进行中', value: 12089, percent: '42.3%', color: '#3b6ef5' },
  { name: '已完成', value: 10485, percent: '36.7%', color: '#16b777' },
  { name: '已取消', value: 1733, percent: '6.0%', color: '#f04c4c' }
]

/** 系统公告 */
export const notices = [
  { top: true, title: '关于平台服务费调整的通知', date: '2024-05-20' },
  { top: true, title: '五一劳动节放假通知', date: '2024-04-28' },
  { top: false, dot: '#f04c4c', title: '平台新增AI智能推荐功能上线', date: '2024-05-21' },
  { top: false, dot: '#f04c4c', title: '教师端新增直播授课功能', date: '2024-05-19' },
  { top: false, dot: '#c0c4cc', title: '关于加强教师资质审核的公告', date: '2024-05-18' }
]

/** 用户增长趋势 */
export const userGrowth = {
  dates: ['05-16', '05-17', '05-18', '05-19', '05-20', '05-21', '05-22', '05-23'],
  student: [420, 480, 520, 560, 600, 650, 720, 780],
  parent: [60, 85, 100, 120, 135, 150, 170, 190],
  teacher: [300, 330, 350, 380, 400, 430, 460, 500]
}

/** 热门课程 TOP5 */
export const hotCourses = [
  { rank: 1, name: '高中数学一对一辅导', price: '¥150/小时', count: 1568 },
  { rank: 2, name: '初中英语提升班', price: '¥120/小时', count: 1246 },
  { rank: 3, name: '小学数学思维训练', price: '¥100/小时', count: 968 },
  { rank: 4, name: '高中物理竞赛辅导', price: '¥180/小时', count: 856 },
  { rank: 5, name: '初中语文阅读写作', price: '¥110/小时', count: 789 }
]

/** 快捷操作 */
export const quickActions = [
  { label: '添加教师', icon: 'UserFilled', color: '#16b777', bg: '#e6f8f0' },
  { label: '发布课程', icon: 'DocumentAdd', color: '#f59a23', bg: '#fef3e6' },
  { label: '课程审核', icon: 'Checked', color: '#3b6ef5', bg: '#e8f0fe' },
  { label: '订单管理', icon: 'Tickets', color: '#8b5cf6', bg: '#f1ebfe' },
  { label: '用户管理', icon: 'User', color: '#3b6ef5', bg: '#e8f0fe' },
  { label: '评价管理', icon: 'ChatDotSquare', color: '#8b5cf6', bg: '#f1ebfe' },
  { label: '财务统计', icon: 'TrendCharts', color: '#f59a23', bg: '#fef3e6' },
  { label: '系统设置', icon: 'Setting', color: '#8b5cf6', bg: '#f1ebfe' }
]

/** 最新订单 */
export const latestOrders = [
  {
    orderNo: 'DD202405230001',
    student: '张小明',
    teacher: '李老师',
    course: '高中数学一对一辅导',
    amount: '¥150.00',
    status: '待支付',
    time: '2024-05-23 14:30:25'
  },
  {
    orderNo: 'DD202405230002',
    student: '王小红',
    teacher: '王老师',
    course: '初中英语提升班',
    amount: '¥120.00',
    status: '待确认',
    time: '2024-05-23 14:25:18'
  },
  {
    orderNo: 'DD202405230003',
    student: '李小刚',
    teacher: '张老师',
    course: '小学数学思维训练',
    amount: '¥100.00',
    status: '进行中',
    time: '2024-05-23 14:20:15'
  },
  {
    orderNo: 'DD202405230004',
    student: '刘小花',
    teacher: '陈老师',
    course: '高中物理竞赛辅导',
    amount: '¥180.00',
    status: '已完成',
    time: '2024-05-23 14:15:10'
  },
  {
    orderNo: 'DD202405230005',
    student: '赵小强',
    teacher: '刘老师',
    course: '初中语文阅读写作',
    amount: '¥110.00',
    status: '已取消',
    time: '2024-05-23 14:10:05'
  }
]

/** 订单状态标签样式映射 */
export const orderStatusTag: Record<string, { color: string; bg: string }> = {
  待支付: { color: '#f59a23', bg: '#fef3e6' },
  待确认: { color: '#3b6ef5', bg: '#e8f0fe' },
  进行中: { color: '#3b6ef5', bg: '#e8f0fe' },
  已完成: { color: '#16b777', bg: '#e6f8f0' },
  已取消: { color: '#909399', bg: '#f4f4f5' }
}

/** 待处理事项 */
export const todoItems = [
  { label: '教师认证审核', icon: 'UserFilled', count: 23 },
  { label: '课程审核', icon: 'Notebook', count: 15 },
  { label: '退款申请', icon: 'RefreshLeft', count: 8 },
  { label: '投诉处理', icon: 'Warning', count: 5 },
  { label: '提现审核', icon: 'Wallet', count: 12 }
]

/** 平台使用统计 */
export const platformStats = [
  { label: '今日活跃用户', icon: 'User', value: '8,956' },
  { label: '今日访问量', icon: 'View', value: '32,856' },
  { label: '累计访问量', icon: 'DataLine', value: '1,256,856' },
  { label: '系统运行天数', icon: 'Timer', value: '328天' }
]
