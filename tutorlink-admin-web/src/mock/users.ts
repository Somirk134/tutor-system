/**
 * 用户管理模块 Mock 数据（学生 / 家长 / 教师）
 */

/** 学生列表 */
export const students = [
  {
    id: 1, avatar: '', nickname: '张小明', name: '张小明', phone: '138****1234',
    age: 16, school: '市第一中学', grade: '高一', registerTime: '2024-01-15 10:23:45', status: '正常',
    // 学习数据
    boughtCourses: 6, studyHours: 128, finishedCourses: 4,
    scores: [{ subject: '数学', score: '92分（第3次月考）' }, { subject: '物理', score: '85分（第3次月考）' }],
    // 消费记录
    orderCount: 8, totalSpent: '¥3,680.00',
    recentOrders: [
      { orderNo: 'DD202405230001', course: '高中数学一对一辅导', amount: '¥150.00', time: '2024-05-23' },
      { orderNo: 'DD202405180012', course: '高中物理竞赛辅导', amount: '¥180.00', time: '2024-05-18' }
    ]
  },
  {
    id: 2, avatar: '', nickname: '王小红', name: '王小红', phone: '139****5678',
    age: 14, school: '实验中学', grade: '初二', registerTime: '2024-02-03 14:12:30', status: '正常',
    boughtCourses: 4, studyHours: 86, finishedCourses: 3,
    scores: [{ subject: '英语', score: '95分（期中考试）' }],
    orderCount: 5, totalSpent: '¥2,150.00',
    recentOrders: [{ orderNo: 'DD202405230002', course: '初中英语提升班', amount: '¥120.00', time: '2024-05-23' }]
  },
  {
    id: 3, avatar: '', nickname: '李小刚', name: '李小刚', phone: '137****9012',
    age: 11, school: '育才小学', grade: '五年级', registerTime: '2024-02-18 09:45:12', status: '正常',
    boughtCourses: 3, studyHours: 52, finishedCourses: 2,
    scores: [{ subject: '数学', score: '98分（单元测试）' }],
    orderCount: 3, totalSpent: '¥1,200.00',
    recentOrders: [{ orderNo: 'DD202405230003', course: '小学数学思维训练', amount: '¥100.00', time: '2024-05-23' }]
  },
  {
    id: 4, avatar: '', nickname: '刘小花', name: '刘小花', phone: '136****3456',
    age: 17, school: '市第二中学', grade: '高二', registerTime: '2024-03-05 16:28:56', status: '正常',
    boughtCourses: 5, studyHours: 110, finishedCourses: 4,
    scores: [{ subject: '物理', score: '88分（第2次月考）' }],
    orderCount: 6, totalSpent: '¥2,940.00',
    recentOrders: [{ orderNo: 'DD202405230004', course: '高中物理竞赛辅导', amount: '¥180.00', time: '2024-05-23' }]
  },
  {
    id: 5, avatar: '', nickname: '赵小强', name: '赵小强', phone: '135****7890',
    age: 13, school: '第三中学', grade: '初一', registerTime: '2024-03-22 11:05:33', status: '禁用',
    boughtCourses: 2, studyHours: 30, finishedCourses: 1,
    scores: [{ subject: '语文', score: '82分（期中考试）' }],
    orderCount: 2, totalSpent: '¥880.00',
    recentOrders: [{ orderNo: 'DD202405230005', course: '初中语文阅读写作', amount: '¥110.00', time: '2024-05-23' }]
  },
  {
    id: 6, avatar: '', nickname: '陈小美', name: '陈小美', phone: '188****2468',
    age: 15, school: '外国语学校', grade: '初三', registerTime: '2024-04-01 08:50:20', status: '正常',
    boughtCourses: 7, studyHours: 145, finishedCourses: 5,
    scores: [{ subject: '英语', score: '108分（一模考试）' }],
    orderCount: 9, totalSpent: '¥4,320.00',
    recentOrders: [{ orderNo: 'DD202405200018', course: '初中英语提升班', amount: '¥120.00', time: '2024-05-20' }]
  },
  {
    id: 7, avatar: '', nickname: '周小杰', name: '周小杰', phone: '158****1357',
    age: 10, school: '中心小学', grade: '四年级', registerTime: '2024-04-16 15:34:08', status: '正常',
    boughtCourses: 2, studyHours: 26, finishedCourses: 1,
    scores: [{ subject: '数学', score: '95分（单元测试）' }],
    orderCount: 2, totalSpent: '¥760.00',
    recentOrders: [{ orderNo: 'DD202405150009', course: '小学数学思维训练', amount: '¥100.00', time: '2024-05-15' }]
  },
  {
    id: 8, avatar: '', nickname: '吴小兰', name: '吴小兰', phone: '176****8642',
    age: 18, school: '市第一中学', grade: '高三', registerTime: '2024-05-02 19:22:41', status: '正常',
    boughtCourses: 8, studyHours: 210, finishedCourses: 6,
    scores: [{ subject: '数学', score: '135分（二模考试）' }],
    orderCount: 10, totalSpent: '¥6,800.00',
    recentOrders: [{ orderNo: 'DD202405210022', course: '高中数学一对一辅导', amount: '¥150.00', time: '2024-05-21' }]
  }
]

/** 家长列表 */
export const parents = [
  {
    id: 1, avatar: '', nickname: '张爸爸', phone: '138****1111', childrenCount: 1,
    totalSpent: '¥3,680.00', registerTime: '2024-01-15 10:30:22', status: '正常',
    children: [{ name: '张小明', age: 16, grade: '高一', study: '在学2门课程，本月学习28小时' }],
    orderCount: 8, boughtCourses: 6
  },
  {
    id: 2, avatar: '', nickname: '王妈妈', phone: '139****2222', childrenCount: 2,
    totalSpent: '¥5,470.00', registerTime: '2024-02-03 14:20:15', status: '正常',
    children: [
      { name: '王小红', age: 14, grade: '初二', study: '在学2门课程，本月学习22小时' },
      { name: '王小虎', age: 9, grade: '三年级', study: '在学1门课程，本月学习10小时' }
    ],
    orderCount: 12, boughtCourses: 9
  },
  {
    id: 3, avatar: '', nickname: '李妈妈', phone: '137****3333', childrenCount: 1,
    totalSpent: '¥1,200.00', registerTime: '2024-02-18 09:50:40', status: '正常',
    children: [{ name: '李小刚', age: 11, grade: '五年级', study: '在学1门课程，本月学习12小时' }],
    orderCount: 3, boughtCourses: 3
  },
  {
    id: 4, avatar: '', nickname: '刘爸爸', phone: '136****4444', childrenCount: 1,
    totalSpent: '¥2,940.00', registerTime: '2024-03-05 16:35:10', status: '正常',
    children: [{ name: '刘小花', age: 17, grade: '高二', study: '在学2门课程，本月学习25小时' }],
    orderCount: 6, boughtCourses: 5
  },
  {
    id: 5, avatar: '', nickname: '赵妈妈', phone: '135****5555', childrenCount: 1,
    totalSpent: '¥880.00', registerTime: '2024-03-22 11:12:05', status: '禁用',
    children: [{ name: '赵小强', age: 13, grade: '初一', study: '在学1门课程，本月学习6小时' }],
    orderCount: 2, boughtCourses: 2
  },
  {
    id: 6, avatar: '', nickname: '陈爸爸', phone: '188****6666', childrenCount: 2,
    totalSpent: '¥7,150.00', registerTime: '2024-04-01 08:55:33', status: '正常',
    children: [
      { name: '陈小美', age: 15, grade: '初三', study: '在学3门课程，本月学习32小时' },
      { name: '陈小天', age: 7, grade: '一年级', study: '在学1门课程，本月学习8小时' }
    ],
    orderCount: 14, boughtCourses: 10
  }
]

/** 教师列表（含认证审核状态） */
export const teachers = [
  {
    id: 1, avatar: '', name: '李老师', education: '硕士', school: '北京师范大学', major: '数学与应用数学',
    subjects: ['高中数学', '竞赛数学'], certStatus: '已认证', rating: 4.9, orderCount: 356, income: '¥53,400.00',
    idCard: '110***********1234', phone: '138****0001', teachYears: 8, serviceArea: '海淀区、朝阳区（支持线上）',
    intro: '8年高中数学教学经验，擅长高考冲刺与竞赛辅导，教学理念注重思维训练。',
    students: 128, finishedOrders: 342, avgRating: 4.9,
    certFiles: ['教师资格证', '学历证明', '荣誉证书'],
    reviews: [
      { user: '张小明', rating: 5, content: '讲解非常细致，成绩提升明显！', reply: '感谢认可，继续加油！' },
      { user: '吴小兰', rating: 5, content: '压轴题思路讲得特别清楚。', reply: '' }
    ]
  },
  {
    id: 2, avatar: '', name: '王老师', education: '本科', school: '华东师范大学', major: '英语',
    subjects: ['初中英语', '口语提升'], certStatus: '已认证', rating: 4.8, orderCount: 289, income: '¥34,680.00',
    idCard: '310***********5678', phone: '139****0002', teachYears: 6, serviceArea: '徐汇区（支持线上）',
    intro: '6年初中英语教学经验，擅长语法体系梳理与听说训练。',
    students: 96, finishedOrders: 275, avgRating: 4.8,
    certFiles: ['教师资格证', '学历证明'],
    reviews: [{ user: '王小红', rating: 5, content: '课堂气氛活跃，孩子很喜欢。', reply: '谢谢家长支持！' }]
  },
  {
    id: 3, avatar: '', name: '张老师', education: '硕士', school: '华中师范大学', major: '小学教育',
    subjects: ['小学数学', '思维训练'], certStatus: '已认证', rating: 4.7, orderCount: 215, income: '¥21,500.00',
    idCard: '420***********9012', phone: '137****0003', teachYears: 5, serviceArea: '武昌区（支持线上）',
    intro: '专注小学数学思维培养，善于用游戏化方式激发学习兴趣。',
    students: 82, finishedOrders: 203, avgRating: 4.7,
    certFiles: ['教师资格证', '学历证明'],
    reviews: [{ user: '李小刚', rating: 5, content: '老师讲课很有趣，孩子爱上了数学。', reply: '' }]
  },
  {
    id: 4, avatar: '', name: '陈老师', education: '博士', school: '清华大学', major: '物理学',
    subjects: ['高中物理', '物理竞赛'], certStatus: '已认证', rating: 4.9, orderCount: 198, income: '¥35,640.00',
    idCard: '110***********3456', phone: '136****0004', teachYears: 10, serviceArea: '海淀区（支持线上）',
    intro: '物理学博士，10年竞赛辅导经验，多名学生获省级以上奖项。',
    students: 64, finishedOrders: 190, avgRating: 4.9,
    certFiles: ['教师资格证', '学历证明', '荣誉证书'],
    reviews: [{ user: '刘小花', rating: 5, content: '竞赛思路讲得透彻，收获很大。', reply: '继续努力！' }]
  },
  {
    id: 5, avatar: '', name: '刘老师', education: '本科', school: '南京师范大学', major: '汉语言文学',
    subjects: ['初中语文', '阅读写作'], certStatus: '待审核', rating: 4.6, orderCount: 167, income: '¥18,370.00',
    idCard: '320***********7890', phone: '135****0005', teachYears: 4, serviceArea: '鼓楼区（支持线上）',
    intro: '4年语文教学经验，擅长阅读理解与作文提升。',
    students: 58, finishedOrders: 155, avgRating: 4.6,
    certFiles: ['教师资格证', '学历证明'],
    reviews: [{ user: '赵小强', rating: 4, content: '作文批改很认真。', reply: '' }]
  },
  {
    id: 6, avatar: '', name: '杨老师', education: '硕士', school: '复旦大学', major: '化学',
    subjects: ['高中化学'], certStatus: '待审核', rating: 0, orderCount: 0, income: '¥0.00',
    idCard: '310***********2468', phone: '188****0006', teachYears: 3, serviceArea: '杨浦区（支持线上）',
    intro: '3年高中化学教学经验，注重实验思维与知识体系构建。',
    students: 0, finishedOrders: 0, avgRating: 0,
    certFiles: ['教师资格证', '学历证明'],
    reviews: []
  },
  {
    id: 7, avatar: '', name: '黄老师', education: '本科', school: '广州大学', major: '计算机科学',
    subjects: ['少儿编程'], certStatus: '已拒绝', rating: 0, orderCount: 0, income: '¥0.00',
    idCard: '440***********1357', phone: '158****0007', teachYears: 2, serviceArea: '天河区（仅线上）',
    intro: '2年少儿编程教学经验，Scratch/Python 启蒙。',
    students: 0, finishedOrders: 0, avgRating: 0,
    certFiles: ['学历证明'],
    reviews: []
  }
]

/** 教师认证审核队列 */
export const teacherAudits = [
  {
    id: 101, name: '刘老师', phone: '135****0005', idCard: '320***********7890',
    school: '南京师范大学', education: '本科', major: '汉语言文学',
    certificates: ['教师资格证（高级中学·语文）', '学历证明（本科毕业证）'],
    experience: '4年初中语文教学经验，曾任某培训机构语文教研组长',
    honors: ['2023年度优秀教师'],
    submitTime: '2024-05-21 10:15:30', status: '待审核'
  },
  {
    id: 102, name: '杨老师', phone: '188****0006', idCard: '310***********2468',
    school: '复旦大学', education: '硕士', major: '化学',
    certificates: ['教师资格证（高级中学·化学）', '学历证明（硕士学位证）'],
    experience: '3年高中化学教学经验',
    honors: [],
    submitTime: '2024-05-22 14:40:12', status: '待审核'
  },
  {
    id: 103, name: '黄老师', phone: '158****0007', idCard: '440***********1357',
    school: '广州大学', education: '本科', major: '计算机科学',
    certificates: ['学历证明（本科毕业证）'],
    experience: '2年少儿编程教学经验',
    honors: [],
    submitTime: '2024-05-19 09:05:44', status: '已拒绝'
  },
  {
    id: 104, name: '孙老师', phone: '177****0008', idCard: '370***********8899',
    school: '山东师范大学', education: '硕士', major: '英语',
    certificates: ['教师资格证（初级中学·英语）', '学历证明（硕士学位证）', '专业八级证书'],
    experience: '5年初中英语教学经验',
    honors: ['市级教学能手'],
    submitTime: '2024-05-23 08:30:05', status: '待审核'
  }
]
