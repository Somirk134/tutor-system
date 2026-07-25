/**
 * 内容运营管理模块 Mock 数据（公告 / 轮播图 / 推荐中心）
 */

/** 公告列表 */
export const noticeList = [
  {
    id: 1, title: '关于平台服务费调整的通知', type: '平台公告', top: true,
    content: '为了持续提升平台服务质量，自2024年6月1日起，平台服务费率由18%调整为20%，感谢广大用户的理解与支持。',
    publisher: '管理员', publishTime: '2024-05-20 10:00:00', status: '已发布'
  },
  {
    id: 2, title: '五一劳动节放假通知', type: '平台公告', top: true,
    content: '五一劳动节期间（5月1日-5月5日），平台客服服务时间调整为 9:00-18:00，祝大家节日快乐。',
    publisher: '管理员', publishTime: '2024-04-28 09:30:00', status: '已发布'
  },
  {
    id: 3, title: '平台新增AI智能推荐功能上线', type: '系统消息', top: false,
    content: '平台已上线AI智能推荐功能，将根据学生年级、科目和学习情况智能推荐合适的教师。',
    publisher: '管理员', publishTime: '2024-05-21 15:20:00', status: '已发布'
  },
  {
    id: 4, title: '教师端新增直播授课功能', type: '系统消息', top: false,
    content: '教师端小程序新增直播授课功能，支持视频直播、白板、文件共享，欢迎教师体验使用。',
    publisher: '管理员', publishTime: '2024-05-19 14:00:00', status: '已发布'
  },
  {
    id: 5, title: '关于加强教师资质审核的公告', type: '平台公告', top: false,
    content: '为保障教学质量，平台将进一步加强教师资质审核，新入驻教师须提供完整的学历证明与教学资质材料。',
    publisher: '管理员', publishTime: '2024-05-18 11:10:00', status: '已发布'
  },
  {
    id: 6, title: '暑期课程优惠活动预告', type: '活动通知', top: false,
    content: '暑期将至，平台将于6月10日开启暑期课程优惠活动，多门精品课程限时折扣，敬请期待。',
    publisher: '运营专员', publishTime: '2024-05-23 09:00:00', status: '草稿'
  }
]

/** 公告类型选项 */
export const noticeTypeOptions = ['平台公告', '活动通知', '系统消息']

/** 轮播图列表 */
export const banners = [
  {
    id: 1, title: '暑期精品课程专场', image: '暑期课程Banner.jpg', linkType: '活动页面',
    link: '/pages/activity/summer', sort: 1, status: '已上线',
    startTime: '2024-05-15', endTime: '2024-06-30'
  },
  {
    id: 2, title: '金牌教师推荐', image: '金牌教师Banner.jpg', linkType: '教师列表',
    link: '/pages/teacher/list?tag=gold', sort: 2, status: '已上线',
    startTime: '2024-05-01', endTime: '2024-08-31'
  },
  {
    id: 3, title: '新人专享优惠券', image: '新人优惠Banner.jpg', linkType: '活动页面',
    link: '/pages/activity/newuser', sort: 3, status: '已上线',
    startTime: '2024-01-01', endTime: '2024-12-31'
  },
  {
    id: 4, title: '物理竞赛冲刺营', image: '竞赛冲刺Banner.jpg', linkType: '课程详情',
    link: '/pages/course/detail?id=4', sort: 4, status: '已下线',
    startTime: '2024-03-01', endTime: '2024-05-10'
  }
]

/** 推荐教师配置 */
export const recommendTeachers = [
  { id: 1, name: '李老师', subjects: '高中数学、竞赛数学', rating: 4.9, orderCount: 356, sort: 1, status: '推荐中' },
  { id: 2, name: '陈老师', subjects: '高中物理、物理竞赛', rating: 4.9, orderCount: 198, sort: 2, status: '推荐中' },
  { id: 3, name: '王老师', subjects: '初中英语、口语提升', rating: 4.8, orderCount: 289, sort: 3, status: '推荐中' },
  { id: 4, name: '张老师', subjects: '小学数学、思维训练', rating: 4.7, orderCount: 215, sort: 4, status: '已暂停' }
]

/** 热门课程配置 */
export const recommendCourses = [
  { id: 1, name: '高中数学一对一辅导', teacher: '李老师', price: '¥150/小时', students: 1568, sort: 1, status: '推荐中' },
  { id: 2, name: '初中英语提升班', teacher: '王老师', price: '¥120/小时', students: 1246, sort: 2, status: '推荐中' },
  { id: 3, name: '小学数学思维训练', teacher: '张老师', price: '¥100/小时', students: 968, sort: 3, status: '推荐中' },
  { id: 4, name: '高中物理竞赛辅导', teacher: '陈老师', price: '¥180/小时', students: 856, sort: 4, status: '已暂停' }
]

/** 精选内容配置 */
export const recommendContents = [
  { id: 1, title: '高考数学冲刺备考攻略', type: '学习攻略', views: 12856, sort: 1, status: '推荐中' },
  { id: 2, title: '如何帮助孩子培养学习习惯', type: '家庭教育', views: 9642, sort: 2, status: '推荐中' },
  { id: 3, title: '中考英语高频考点汇总', type: '学习攻略', views: 8321, sort: 3, status: '已暂停' }
]
