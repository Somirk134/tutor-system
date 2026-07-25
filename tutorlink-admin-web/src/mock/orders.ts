/**
 * 订单管理模块 Mock 数据（订单 / 评价 / 退款）
 */

/** 订单列表 */
export const orders = [
  {
    id: 1, orderNo: 'DD202405230001', student: '张小明', parent: '张爸爸', teacher: '李老师',
    course: '高中数学一对一辅导', amount: '¥150.00', status: '待支付', createTime: '2024-05-23 14:30:25',
    hours: 1, classTime: '2024-05-25 19:00-20:00', payWay: '—', payTime: '—'
  },
  {
    id: 2, orderNo: 'DD202405230002', student: '王小红', parent: '王妈妈', teacher: '王老师',
    course: '初中英语提升班', amount: '¥120.00', status: '待确认', createTime: '2024-05-23 14:25:18',
    hours: 1, classTime: '2024-05-26 18:00-19:00', payWay: '微信支付', payTime: '2024-05-23 14:26:02'
  },
  {
    id: 3, orderNo: 'DD202405230003', student: '李小刚', parent: '李妈妈', teacher: '张老师',
    course: '小学数学思维训练', amount: '¥100.00', status: '进行中', createTime: '2024-05-23 14:20:15',
    hours: 1, classTime: '2024-05-24 17:00-18:00', payWay: '微信支付', payTime: '2024-05-23 14:21:33'
  },
  {
    id: 4, orderNo: 'DD202405230004', student: '刘小花', parent: '刘爸爸', teacher: '陈老师',
    course: '高中物理竞赛辅导', amount: '¥180.00', status: '已完成', createTime: '2024-05-23 14:15:10',
    hours: 1, classTime: '2024-05-23 16:00-17:00', payWay: '微信支付', payTime: '2024-05-23 14:16:08'
  },
  {
    id: 5, orderNo: 'DD202405230005', student: '赵小强', parent: '赵妈妈', teacher: '刘老师',
    course: '初中语文阅读写作', amount: '¥110.00', status: '已取消', createTime: '2024-05-23 14:10:05',
    hours: 1, classTime: '—', payWay: '—', payTime: '—'
  },
  {
    id: 6, orderNo: 'DD202405220089', student: '陈小美', parent: '陈爸爸', teacher: '王老师',
    course: '初中英语提升班', amount: '¥240.00', status: '已完成', createTime: '2024-05-22 10:35:42',
    hours: 2, classTime: '2024-05-22 18:00-20:00', payWay: '微信支付', payTime: '2024-05-22 10:36:20'
  },
  {
    id: 7, orderNo: 'DD202405220076', student: '吴小兰', parent: '—', teacher: '李老师',
    course: '高中数学一对一辅导', amount: '¥300.00', status: '退款中', createTime: '2024-05-22 09:12:11',
    hours: 2, classTime: '2024-05-27 19:00-21:00', payWay: '微信支付', payTime: '2024-05-22 09:13:05'
  },
  {
    id: 8, orderNo: 'DD202405210063', student: '周小杰', parent: '—', teacher: '张老师',
    course: '小学数学思维训练', amount: '¥100.00', status: '已完成', createTime: '2024-05-21 15:48:27',
    hours: 1, classTime: '2024-05-21 17:00-18:00', payWay: '微信支付', payTime: '2024-05-21 15:49:14'
  }
]

/** 订单状态选项 */
export const orderStatusOptions = ['全部', '待支付', '待确认', '进行中', '已完成', '退款中', '已取消']

/** 订单状态标签样式 */
export const orderTagMap: Record<string, { color: string; bg: string }> = {
  待支付: { color: '#f59a23', bg: '#fef3e6' },
  待确认: { color: '#3b6ef5', bg: '#e8f0fe' },
  进行中: { color: '#3b6ef5', bg: '#e8f0fe' },
  已完成: { color: '#16b777', bg: '#e6f8f0' },
  退款中: { color: '#f04c4c', bg: '#fdeaea' },
  已取消: { color: '#909399', bg: '#f4f4f5' }
}

/** 评价列表 */
export const reviews = [
  {
    id: 1, user: '张小明', role: '学生', teacher: '李老师', course: '高中数学一对一辅导',
    rating: 5, content: '李老师讲解非常细致，导数专题的解题思路特别清晰，这次月考数学提升了15分！',
    time: '2024-05-22 20:15:30', status: '正常', reply: '感谢认可，继续加油！'
  },
  {
    id: 2, user: '王妈妈', role: '家长', teacher: '王老师', course: '初中英语提升班',
    rating: 5, content: '王老师课堂气氛活跃，孩子每次上课都很积极，口语进步明显。',
    time: '2024-05-22 18:40:12', status: '正常', reply: '谢谢家长支持！'
  },
  {
    id: 3, user: '李小刚', role: '学生', teacher: '张老师', course: '小学数学思维训练',
    rating: 5, content: '张老师讲课很有趣，用游戏的方式教数学，我现在特别喜欢数学课。',
    time: '2024-05-21 19:05:44', status: '正常', reply: ''
  },
  {
    id: 4, user: '刘小花', role: '学生', teacher: '陈老师', course: '高中物理竞赛辅导',
    rating: 5, content: '陈老师竞赛思路讲得透彻，力学专题收获很大。',
    time: '2024-05-21 17:22:08', status: '正常', reply: '继续努力！'
  },
  {
    id: 5, user: '赵小强', role: '学生', teacher: '刘老师', course: '初中语文阅读写作',
    rating: 4, content: '作文批改很认真，就是课后作业有点多。',
    time: '2024-05-20 21:10:36', status: '正常', reply: ''
  },
  {
    id: 6, user: '匿名用户', role: '学生', teacher: '刘老师', course: '初中语文阅读写作',
    rating: 1, content: '含不当言论内容（已被系统标记）',
    time: '2024-05-20 22:35:19', status: '已标记', reply: ''
  },
  {
    id: 7, user: '陈爸爸', role: '家长', teacher: '王老师', course: '初中英语提升班',
    rating: 5, content: '老师很负责，每节课后都有详细的学习反馈。',
    time: '2024-05-19 20:55:27', status: '正常', reply: ''
  }
]

/** 退款申请列表 */
export const refunds = [
  {
    id: 1, refundNo: 'TK202405230001', orderNo: 'DD202405220076', user: '吴小兰', teacher: '李老师',
    course: '高中数学一对一辅导', amount: '¥300.00', reason: '临近高考，学校安排晚自习，时间冲突无法上课',
    applyTime: '2024-05-23 09:30:15', status: '待审核'
  },
  {
    id: 2, refundNo: 'TK202405220003', orderNo: 'DD202405200045', user: '王妈妈', teacher: '王老师',
    course: '初中英语提升班', amount: '¥120.00', reason: '孩子生病，需要休养两周',
    applyTime: '2024-05-22 16:20:40', status: '待审核'
  },
  {
    id: 3, refundNo: 'TK202405210002', orderNo: 'DD202405190032', user: '周小杰', teacher: '张老师',
    course: '小学数学思维训练', amount: '¥100.00', reason: '误操作重复下单',
    applyTime: '2024-05-21 11:05:22', status: '已同意'
  },
  {
    id: 4, refundNo: 'TK202405200001', orderNo: 'DD202405180027', user: '赵妈妈', teacher: '刘老师',
    course: '初中语文阅读写作', amount: '¥110.00', reason: '对课程内容不满意',
    applyTime: '2024-05-20 14:42:18', status: '已拒绝'
  },
  {
    id: 5, refundNo: 'TK202405190004', orderNo: 'DD202405170015', user: '陈爸爸', teacher: '陈老师',
    course: '高中物理竞赛辅导', amount: '¥360.00', reason: '教师临时有事无法授课，协商退款',
    applyTime: '2024-05-19 10:15:50', status: '已退款'
  }
]

/** 退款状态标签样式 */
export const refundTagMap: Record<string, { color: string; bg: string }> = {
  待审核: { color: '#f59a23', bg: '#fef3e6' },
  已同意: { color: '#3b6ef5', bg: '#e8f0fe' },
  已退款: { color: '#16b777', bg: '#e6f8f0' },
  已拒绝: { color: '#909399', bg: '#f4f4f5' }
}
