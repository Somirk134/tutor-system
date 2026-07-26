/**
 * 课堂管理模块 Mock 数据（课堂档案 / 作业 / 排课日历 / 学习报告）
 */

/** 课堂记录列表 */
export const lessons = [
  {
    id: 1, lessonNo: 'LS20240523001', teacher: '李老师', student: '张小明', course: '高中数学一对一辅导',
    classTime: '2024-05-23 19:00-20:00', method: '腾讯会议', meetingId: '826 3391 5027',
    signStatus: '已签到', finishStatus: '已完成',
    feedback: '本节课完成导数单调性专题，掌握情况良好，课后需巩固含参讨论题型。',
    record: { content: '导数单调性专题', rating: 5, comment: '掌握：导数单调性；需加强：含参讨论', homework: '完成P45 第1~8题' },
    materials: ['导数专题讲义.pdf', '课堂练习.doc'],
    reportStatus: '已生成'
  },
  {
    id: 2, lessonNo: 'LS20240523002', teacher: '王老师', student: '王小红', course: '初中英语提升班',
    classTime: '2024-05-23 18:00-19:00', method: '腾讯会议', meetingId: '511 8027 4436',
    signStatus: '已签到', finishStatus: '已完成',
    feedback: '完成宾语从句语法讲解，随堂练习正确率85%，口语表达有进步。',
    record: { content: '宾语从句语法', rating: 4, comment: '掌握：宾语从句；需加强：长难句分析', homework: '背诵单元词汇并完成练习册P12' },
    materials: ['宾语从句讲义.pdf'],
    reportStatus: '已生成'
  },
  {
    id: 3, lessonNo: 'LS20240523003', teacher: '张老师', student: '李小刚', course: '小学数学思维训练',
    classTime: '2024-05-23 17:00-18:00', method: '腾讯会议', meetingId: '905 2214 8873',
    signStatus: '已签到', finishStatus: '进行中',
    feedback: '',
    record: null,
    materials: ['思维训练题卡.pdf'],
    reportStatus: '未生成'
  },
  {
    id: 4, lessonNo: 'LS20240523004', teacher: '陈老师', student: '刘小花', course: '高中物理竞赛辅导',
    classTime: '2024-05-23 16:00-17:00', method: '腾讯会议', meetingId: '337 6650 1298',
    signStatus: '已签到', finishStatus: '已完成',
    feedback: '完成动量守恒专题训练，综合题正确率提升，建议加练碰撞模型。',
    record: { content: '动量守恒专题', rating: 5, comment: '掌握：动量守恒；需加强：碰撞模型', homework: '完成竞赛真题卷第三套' },
    materials: ['动量专题讲义.pdf', '竞赛真题卷.pdf'],
    reportStatus: '已生成'
  },
  {
    id: 5, lessonNo: 'LS20240523005', teacher: '刘老师', student: '赵小强', course: '初中语文阅读写作',
    classTime: '2024-05-23 15:00-16:00', method: '腾讯会议', meetingId: '442 9083 7712',
    signStatus: '未签到', finishStatus: '已取消',
    feedback: '学生临时请假，课程已取消并协商补课时间。',
    record: null,
    materials: [],
    reportStatus: '未生成'
  },
  {
    id: 6, lessonNo: 'LS20240524001', teacher: '李老师', student: '吴小兰', course: '高中数学一对一辅导',
    classTime: '2024-05-24 19:00-21:00', method: '腾讯会议', meetingId: '618 5520 9034',
    signStatus: '待上课', finishStatus: '未开始',
    feedback: '',
    record: null,
    materials: ['函数讲义.pdf'],
    reportStatus: '未生成'
  },
  {
    id: 7, lessonNo: 'LS20240524002', teacher: '王老师', student: '陈小美', course: '初中英语提升班',
    classTime: '2024-05-24 18:00-19:00', method: '腾讯会议', meetingId: '750 1146 2289',
    signStatus: '待上课', finishStatus: '未开始',
    feedback: '',
    record: null,
    materials: [],
    reportStatus: '未生成'
  }
]

/** 作业列表 */
export const homeworks = [
  {
    id: 1, lessonNo: 'LS20240523001', course: '高中数学一对一辅导', student: '张小明', teacher: '李老师',
    requirement: '完成P45 第1~8题，拍照上传', submitTime: '2024-05-23 21:40',
    submitStatus: '已提交', reviewStatus: '已批改', attachments: ['作业照片_1.jpg', '作业照片_2.jpg'],
    remark: '整体完成质量高，第6题解法可以更简洁，已标注。'
  },
  {
    id: 2, lessonNo: 'LS20240523002', course: '初中英语提升班', student: '王小红', teacher: '王老师',
    requirement: '背诵单元词汇并完成练习册P12', submitTime: '2024-05-23 22:05',
    submitStatus: '已提交', reviewStatus: '待批改', attachments: ['练习册P12.pdf'],
    remark: ''
  },
  {
    id: 3, lessonNo: 'LS20240523004', course: '高中物理竞赛辅导', student: '刘小花', teacher: '陈老师',
    requirement: '完成竞赛真题卷第三套', submitTime: '',
    submitStatus: '未提交', reviewStatus: '待批改', attachments: [],
    remark: ''
  },
  {
    id: 4, lessonNo: 'LS20240522001', course: '初中英语提升班', student: '陈小美', teacher: '王老师',
    requirement: '完成阅读理解专项练习A、B篇', submitTime: '2024-05-22 21:15',
    submitStatus: '已提交', reviewStatus: '已批改', attachments: ['阅读练习.pdf'],
    remark: 'A篇全对，B篇长难句理解有偏差，已附详解。'
  },
  {
    id: 5, lessonNo: 'LS20240521001', course: '小学数学思维训练', student: '周小杰', teacher: '张老师',
    requirement: '完成思维训练题卡第5组', submitTime: '2024-05-21 20:30',
    submitStatus: '已提交', reviewStatus: '已批改', attachments: ['题卡第5组.jpg'],
    remark: '全部正确，思路清晰，继续保持。'
  }
]

/** 作业状态标签样式 */
export const homeworkTagMap: Record<string, { color: string; bg: string }> = {
  已提交: { color: '#16b777', bg: '#e6f8f0' },
  未提交: { color: '#f59a23', bg: '#fef3e6' },
  已批改: { color: '#3b6ef5', bg: '#e8f0fe' },
  待批改: { color: '#909399', bg: '#f4f4f5' }
}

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
