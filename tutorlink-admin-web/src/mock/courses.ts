/**
 * 课程管理模块 Mock 数据
 */

/** 课程列表 */
export const courses = [
  {
    id: 1, name: '高中数学一对一辅导', teacher: '李老师', subject: '数学', grade: '高中',
    price: '¥150/小时', hours: 40, mode: '线上+线下', status: '已上线', publishTime: '2024-01-20 10:00:00',
    intro: '针对高考数学核心考点进行一对一专项辅导，涵盖函数、导数、圆锥曲线等重点模块。',
    students: 1568
  },
  {
    id: 2, name: '初中英语提升班', teacher: '王老师', subject: '英语', grade: '初中',
    price: '¥120/小时', hours: 30, mode: '线上', status: '已上线', publishTime: '2024-02-01 14:30:00',
    intro: '系统梳理初中语法体系，强化听说读写综合能力。',
    students: 1246
  },
  {
    id: 3, name: '小学数学思维训练', teacher: '张老师', subject: '数学', grade: '小学',
    price: '¥100/小时', hours: 24, mode: '线上', status: '已上线', publishTime: '2024-02-15 09:20:00',
    intro: '通过趣味题目培养孩子数学思维，激发学习兴趣。',
    students: 968
  },
  {
    id: 4, name: '高中物理竞赛辅导', teacher: '陈老师', subject: '物理', grade: '高中',
    price: '¥180/小时', hours: 48, mode: '线下', status: '已上线', publishTime: '2024-03-01 16:00:00',
    intro: '面向物理竞赛的系统训练，力学、电磁学专题突破。',
    students: 856
  },
  {
    id: 5, name: '初中语文阅读写作', teacher: '刘老师', subject: '语文', grade: '初中',
    price: '¥110/小时', hours: 32, mode: '线上', status: '已上线', publishTime: '2024-03-10 11:45:00',
    intro: '阅读理解答题技巧 + 作文素材积累与写作训练。',
    students: 789
  },
  {
    id: 6, name: '高中化学基础强化', teacher: '杨老师', subject: '化学', grade: '高中',
    price: '¥130/小时', hours: 36, mode: '线上', status: '待审核', publishTime: '2024-05-22 15:10:00',
    intro: '化学基础知识体系梳理，实验题专项训练。',
    students: 0
  },
  {
    id: 7, name: '少儿编程 Scratch 启蒙', teacher: '黄老师', subject: '编程', grade: '小学',
    price: '¥90/小时', hours: 20, mode: '线上', status: '已拒绝', publishTime: '2024-05-18 10:30:00',
    intro: 'Scratch 图形化编程入门，培养逻辑思维。',
    students: 0
  },
  {
    id: 8, name: '大学高等数学辅导', teacher: '李老师', subject: '数学', grade: '大学',
    price: '¥160/小时', hours: 30, mode: '线上', status: '已下架', publishTime: '2024-01-05 09:00:00',
    intro: '高等数学期末冲刺与考研数学基础辅导。',
    students: 132
  }
]

/** 课程审核队列 */
export const courseAudits = [
  {
    id: 201, name: '高中化学基础强化', teacher: '杨老师', subject: '化学', grade: '高中',
    price: '¥130/小时', hours: 36,
    intro: '化学基础知识体系梳理，覆盖必修一/必修二核心考点，实验题专项训练。',
    cover: '课程封面图.jpg', submitTime: '2024-05-22 15:10:00', status: '待审核'
  },
  {
    id: 202, name: '初中数学几何专题', teacher: '张老师', subject: '数学', grade: '初中',
    price: '¥115/小时', hours: 28,
    intro: '全等三角形、相似、圆等几何模块专题突破。',
    cover: '课程封面图.jpg', submitTime: '2024-05-23 09:25:40', status: '待审核'
  },
  {
    id: 203, name: '高考英语冲刺班', teacher: '王老师', subject: '英语', grade: '高中',
    price: '¥140/小时', hours: 32,
    intro: '高考英语阅读、完形、写作全题型冲刺训练。',
    cover: '课程封面图.jpg', submitTime: '2024-05-23 11:02:18', status: '待审核'
  },
  {
    id: 204, name: '少儿编程 Scratch 启蒙', teacher: '黄老师', subject: '编程', grade: '小学',
    price: '¥90/小时', hours: 20,
    intro: 'Scratch 图形化编程入门，培养逻辑思维。',
    cover: '课程封面图.jpg', submitTime: '2024-05-18 10:30:00', status: '已拒绝'
  },
  {
    id: 205, name: '初中物理实验专题', teacher: '陈老师', subject: '物理', grade: '初中',
    price: '¥125/小时', hours: 24,
    intro: '中考物理实验题解题方法与实操演示。',
    cover: '课程封面图.jpg', submitTime: '2024-05-20 14:55:33', status: '已上线'
  }
]

/** 科目分类（学段 -> 科目） */
export const categories = [
  {
    id: 1, name: '小学', sort: 1, status: '启用', courseCount: 1268,
    children: [
      { id: 11, name: '数学', sort: 1, status: '启用', courseCount: 486 },
      { id: 12, name: '语文', sort: 2, status: '启用', courseCount: 392 },
      { id: 13, name: '英语', sort: 3, status: '启用', courseCount: 390 }
    ]
  },
  {
    id: 2, name: '初中', sort: 2, status: '启用', courseCount: 2156,
    children: [
      { id: 21, name: '数学', sort: 1, status: '启用', courseCount: 612 },
      { id: 22, name: '英语', sort: 2, status: '启用', courseCount: 578 },
      { id: 23, name: '语文', sort: 3, status: '启用', courseCount: 420 },
      { id: 24, name: '物理', sort: 4, status: '启用', courseCount: 356 },
      { id: 25, name: '化学', sort: 5, status: '启用', courseCount: 190 }
    ]
  },
  {
    id: 3, name: '高中', sort: 3, status: '启用', courseCount: 2841,
    children: [
      { id: 31, name: '数学', sort: 1, status: '启用', courseCount: 856 },
      { id: 32, name: '英语', sort: 2, status: '启用', courseCount: 692 },
      { id: 33, name: '物理', sort: 3, status: '启用', courseCount: 587 },
      { id: 34, name: '化学', sort: 4, status: '启用', courseCount: 426 },
      { id: 35, name: '语文', sort: 5, status: '启用', courseCount: 280 }
    ]
  },
  {
    id: 4, name: '大学', sort: 4, status: '启用', courseCount: 356,
    children: [
      { id: 41, name: '高等数学', sort: 1, status: '启用', courseCount: 198 },
      { id: 42, name: '大学英语', sort: 2, status: '启用', courseCount: 158 }
    ]
  },
  {
    id: 5, name: '兴趣课程', sort: 5, status: '启用', courseCount: 271,
    children: [
      { id: 51, name: '编程', sort: 1, status: '启用', courseCount: 156 },
      { id: 52, name: '美术', sort: 2, status: '启用', courseCount: 68 },
      { id: 53, name: '音乐', sort: 3, status: '停用', courseCount: 47 }
    ]
  }
]
