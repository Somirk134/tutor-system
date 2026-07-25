/**
 * 教学管理模块 Mock 数据（上课记录 / 排课日历 / 学习报告）
 */

/** 上课记录列表 */
export const lessons = [
  {
    id: 1, teacher: '李老师', student: '张小明', course: '高中数学一对一辅导',
    classTime: '2024-05-23 19:00-20:00', signStatus: '已签到', finishStatus: '已完成',
    feedback: '本节课完成导数单调性专题，掌握情况良好，课后需巩固含参讨论题型。'
  },
  {
    id: 2, teacher: '王老师', student: '王小红', course: '初中英语提升班',
    classTime: '2024-05-23 18:00-19:00', signStatus: '已签到', finishStatus: '已完成',
    feedback: '完成宾语从句语法讲解，随堂练习正确率85%，口语表达有进步。'
  },
  {
    id: 3, teacher: '张老师', student: '李小刚', course: '小学数学思维训练',
    classTime: '2024-05-23 17:00-18:00', signStatus: '已签到', finishStatus: '进行中',
    feedback: ''
  },
  {
    id: 4, teacher: '陈老师', student: '刘小花', course: '高中物理竞赛辅导',
    classTime: '2024-05-23 16:00-17:00', signStatus: '已签到', finishStatus: '已完成',
    feedback: '完成动量守恒专题训练，综合题正确率提升，建议加练碰撞模型。'
  },
  {
    id: 5, teacher: '刘老师', student: '赵小强', course: '初中语文阅读写作',
    classTime: '2024-05-23 15:00-16:00', signStatus: '未签到', finishStatus: '已取消',
    feedback: '学生临时请假，课程已取消并协商补课时间。'
  },
  {
    id: 6, teacher: '李老师', student: '吴小兰', course: '高中数学一对一辅导',
    classTime: '2024-05-24 19:00-21:00', signStatus: '待上课', finishStatus: '未开始',
    feedback: ''
  },
  {
    id: 7, teacher: '王老师', student: '陈小美', course: '初中英语提升班',
    classTime: '2024-05-24 18:00-19:00', signStatus: '待上课', finishStatus: '未开始',
    feedback: ''
  }
]

/** 签到/完成状态标签样式 */
export const lessonTagMap: Record<string, { color: string; bg: string }> = {
  已签到: { color: '#16b777', bg: '#e6f8f0' },
  未签到: { color: '#f04c4c', bg: '#fdeaea' },
  待上课: { color: '#f59a23', bg: '#fef3e6' },
  已完成: { color: '#16b777', bg: '#e6f8f0' },
  进行中: { color: '#3b6ef5', bg: '#e8f0fe' },
  未开始: { color: '#909399', bg: '#f4f4f5' },
  已取消: { color: '#909399', bg: '#f4f4f5' }
}

/** 排课数据（2024年5月，按日期 -> 课程数组） */
export const scheduleMap: Record<string, { teacher: string; student: string; course: string; time: string; status: string }[]> = {
  '2024-05-20': [
    { teacher: '李老师', student: '张小明', course: '高中数学一对一辅导', time: '19:00-20:00', status: '已完成' }
  ],
  '2024-05-21': [
    { teacher: '张老师', student: '周小杰', course: '小学数学思维训练', time: '17:00-18:00', status: '已完成' },
    { teacher: '陈老师', student: '刘小花', course: '高中物理竞赛辅导', time: '19:00-20:00', status: '已完成' }
  ],
  '2024-05-22': [
    { teacher: '王老师', student: '陈小美', course: '初中英语提升班', time: '18:00-20:00', status: '已完成' }
  ],
  '2024-05-23': [
    { teacher: '陈老师', student: '刘小花', course: '高中物理竞赛辅导', time: '16:00-17:00', status: '已完成' },
    { teacher: '张老师', student: '李小刚', course: '小学数学思维训练', time: '17:00-18:00', status: '进行中' },
    { teacher: '李老师', student: '张小明', course: '高中数学一对一辅导', time: '19:00-20:00', status: '进行中' }
  ],
  '2024-05-24': [
    { teacher: '王老师', student: '陈小美', course: '初中英语提升班', time: '18:00-19:00', status: '待上课' },
    { teacher: '李老师', student: '吴小兰', course: '高中数学一对一辅导', time: '19:00-21:00', status: '待上课' }
  ],
  '2024-05-25': [
    { teacher: '李老师', student: '张小明', course: '高中数学一对一辅导', time: '19:00-20:00', status: '待上课' }
  ],
  '2024-05-26': [
    { teacher: '王老师', student: '王小红', course: '初中英语提升班', time: '18:00-19:00', status: '待上课' }
  ],
  '2024-05-28': [
    { teacher: '刘老师', student: '赵小强', course: '初中语文阅读写作', time: '15:00-16:00', status: '待上课' }
  ]
}

/** 学习报告列表 */
export const reports = [
  {
    id: 1, student: '张小明', grade: '高一', course: '高中数学一对一辅导', teacher: '李老师',
    period: '2024年5月', progress: 75, finishedLessons: 30, totalLessons: 40,
    scoreTrend: [78, 82, 85, 92],
    scoreLabels: ['第1次月考', '第2次月考', '期中考试', '第3次月考'],
    ability: { 基础知识: 88, 解题能力: 85, 思维逻辑: 90, 学习态度: 95, 应试技巧: 80 },
    comment: '学习态度端正，逻辑思维能力强，导数与圆锥曲线模块进步显著，建议加强选填压轴题限时训练。'
  },
  {
    id: 2, student: '王小红', grade: '初二', course: '初中英语提升班', teacher: '王老师',
    period: '2024年5月', progress: 60, finishedLessons: 18, totalLessons: 30,
    scoreTrend: [82, 86, 90, 95],
    scoreLabels: ['第1次月考', '第2次月考', '期中考试', '第3次月考'],
    ability: { 基础知识: 90, 解题能力: 82, 思维逻辑: 80, 学习态度: 92, 应试技巧: 85 },
    comment: '词汇量积累扎实，听力口语进步明显，阅读理解长难句分析能力有待加强。'
  },
  {
    id: 3, student: '李小刚', grade: '五年级', course: '小学数学思维训练', teacher: '张老师',
    period: '2024年5月', progress: 50, finishedLessons: 12, totalLessons: 24,
    scoreTrend: [88, 90, 95, 98],
    scoreLabels: ['单元测试1', '单元测试2', '期中考试', '单元测试3'],
    ability: { 基础知识: 95, 解题能力: 88, 思维逻辑: 92, 学习态度: 96, 应试技巧: 85 },
    comment: '思维活跃，对数学兴趣浓厚，应用题审题细心度有提升空间。'
  },
  {
    id: 4, student: '刘小花', grade: '高二', course: '高中物理竞赛辅导', teacher: '陈老师',
    period: '2024年5月', progress: 65, finishedLessons: 31, totalLessons: 48,
    scoreTrend: [75, 80, 84, 88],
    scoreLabels: ['第1次月考', '第2次月考', '期中考试', '第3次月考'],
    ability: { 基础知识: 86, 解题能力: 90, 思维逻辑: 92, 学习态度: 88, 应试技巧: 82 },
    comment: '物理建模能力突出，动量与能量综合题掌握良好，电磁感应模块需继续强化。'
  }
]
