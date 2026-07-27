-- ============================================================
-- TutorLink 家教平台 数据库初始化脚本（Web 管理端 + 小程序端）
-- MySQL 8.0+ / 字符集 utf8mb4
-- 初始化数据与 tutorlink-admin-web/src/mock 及 tutorlink-miniapp 页面 mock 保持一致
-- 执行方式：mysql -uroot -p < sql/init.sql
-- ============================================================
CREATE DATABASE IF NOT EXISTS tutorlink DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE tutorlink;

SET NAMES utf8mb4;

-- ============================================================
-- 系统管理
-- ============================================================
DROP TABLE IF EXISTS sys_admin;
CREATE TABLE sys_admin (
  id          BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '管理员ID',
  username    VARCHAR(64)  NOT NULL UNIQUE COMMENT '登录账号',
  password    VARCHAR(64)  NOT NULL COMMENT '密码(MD5)',
  name        VARCHAR(64)  NOT NULL COMMENT '姓名',
  role_id     BIGINT       NOT NULL COMMENT '角色ID',
  phone       VARCHAR(32)  DEFAULT '' COMMENT '手机号(脱敏)',
  last_login  VARCHAR(32)  DEFAULT '' COMMENT '最后登录时间',
  status      VARCHAR(16)  DEFAULT '启用' COMMENT '状态:启用/禁用'
) COMMENT '管理员';

-- 初始密码统一为 admin123
INSERT INTO sys_admin (id, username, password, name, role_id, phone, last_login, status) VALUES
(1, 'admin',      '0192023a7bbd73250516f069df18b500', '管理员', 1, '138****0000', '2024-05-23 08:30:15', '启用'),
(2, 'operator01', '0192023a7bbd73250516f069df18b500', '张运营', 2, '139****1122', '2024-05-23 09:12:40', '启用'),
(3, 'auditor01',  '0192023a7bbd73250516f069df18b500', '李审核', 3, '137****3344', '2024-05-22 17:45:22', '启用'),
(4, 'service01',  '0192023a7bbd73250516f069df18b500', '王客服', 4, '136****5566', '2024-05-23 10:05:38', '启用'),
(5, 'finance01',  '0192023a7bbd73250516f069df18b500', '赵财务', 5, '135****7788', '2024-05-22 16:20:11', '启用'),
(6, 'analyst01',  '0192023a7bbd73250516f069df18b500', '钱分析', 6, '188****9900', '2024-05-20 14:33:56', '禁用');

DROP TABLE IF EXISTS sys_role;
CREATE TABLE sys_role (
  id           BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '角色ID',
  name         VARCHAR(64) NOT NULL COMMENT '角色名称',
  code         VARCHAR(64) NOT NULL UNIQUE COMMENT '角色编码',
  `desc`       VARCHAR(255) DEFAULT '' COMMENT '角色描述',
  member_count INT DEFAULT 0 COMMENT '成员数量',
  permissions  JSON COMMENT '权限名称列表(展示用)',
  perms        JSON COMMENT '权限编码列表(鉴权用,*为全部)'
) COMMENT '角色(RBAC)';

INSERT INTO sys_role (id, name, code, `desc`, member_count, permissions, perms) VALUES
(1, '超级管理员', 'SUPER_ADMIN', '拥有全部权限',       1, '["全部权限"]', '["*"]'),
(2, '运营管理员', 'OPERATOR',    '用户、课程、订单运营', 3, '["用户管理","课程管理","订单管理","内容管理"]', '["dashboard","user","course","order","content","teaching"]'),
(3, '教师审核员', 'AUDITOR',     '教师认证审核',        2, '["教师管理","课程审核"]', '["dashboard","user","course"]'),
(4, '客服人员',   'SERVICE',     '投诉处理',            4, '["订单管理","评价管理","退款管理"]', '["dashboard","order"]'),
(5, '财务人员',   'FINANCE',     '资金管理',            2, '["财务管理","提现管理","账单明细"]', '["dashboard","finance"]'),
(6, '数据分析员', 'ANALYST',     '数据查看',            1, '["数据概览"]', '["dashboard"]');

DROP TABLE IF EXISTS sys_menu;
CREATE TABLE sys_menu (
  id        BIGINT PRIMARY KEY COMMENT '菜单ID',
  parent_id BIGINT DEFAULT 0 COMMENT '父级ID(0为顶级)',
  name      VARCHAR(64) NOT NULL COMMENT '菜单名称',
  path      VARCHAR(128) DEFAULT '' COMMENT '路由路径',
  sort      INT DEFAULT 0 COMMENT '排序',
  status    VARCHAR(16) DEFAULT '启用' COMMENT '状态:启用/停用'
) COMMENT '菜单';

INSERT INTO sys_menu (id, parent_id, name, path, sort, status) VALUES
(1, 0, '数据概览', '/dashboard', 1, '启用'),
(2, 0, '用户管理', '/user', 2, '启用'),
(21, 2, '学生管理', '/user/student', 1, '启用'),
(22, 2, '家长管理', '/user/parent', 2, '启用'),
(23, 2, '教师管理', '/user/teacher', 3, '启用'),
(3, 0, '课程管理', '/course', 3, '启用'),
(31, 3, '课程管理', '/course/list', 1, '启用'),
(32, 3, '课程分类', '/course/category', 2, '启用'),
(33, 3, '课程审核', '/course/audit', 3, '启用'),
(4, 0, '订单管理', '/order', 4, '启用'),
(41, 4, '订单管理', '/order/list', 1, '启用'),
(42, 4, '评价管理', '/order/review', 2, '启用'),
(43, 4, '退款管理', '/order/refund', 3, '启用'),
(5, 0, '课堂管理', '/teaching', 5, '启用'),
(51, 5, '课堂管理', '/teaching/lesson', 1, '启用'),
(54, 5, '作业管理', '/teaching/homework', 2, '启用'),
(52, 5, '课表管理', '/teaching/schedule', 3, '启用'),
(53, 5, '学习报告', '/teaching/report', 4, '启用'),
(6, 0, '财务管理', '/finance', 6, '启用'),
(61, 6, '收入管理', '/finance/income', 1, '启用'),
(62, 6, '提现管理', '/finance/withdraw', 2, '启用'),
(63, 6, '账单明细', '/finance/bill', 3, '启用'),
(7, 0, '内容管理', '/content', 7, '启用'),
(71, 7, '公告管理', '/content/notice', 1, '启用'),
(72, 7, '轮播图管理', '/content/banner', 2, '启用'),
(73, 7, '推荐中心', '/content/recommend', 3, '启用'),
(8, 0, '角色权限', '/system/role', 8, '启用'),
(9, 0, '系统设置', '/system/setting', 9, '启用');

DROP TABLE IF EXISTS sys_operation_log;
CREATE TABLE sys_operation_log (
  id       BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '日志ID',
  operator VARCHAR(64)  NOT NULL COMMENT '操作人',
  module   VARCHAR(64)  NOT NULL COMMENT '模块',
  action   VARCHAR(255) NOT NULL COMMENT '操作内容',
  ip       VARCHAR(64)  DEFAULT '' COMMENT 'IP地址',
  time     VARCHAR(32)  DEFAULT '' COMMENT '操作时间'
) COMMENT '操作日志';

INSERT INTO sys_operation_log (id, operator, module, action, ip, time) VALUES
(1, '管理员', '教师管理', '通过教师认证审核（孙老师）', '192.168.1.100', '2024-05-23 10:35:20'),
(2, '李审核', '课程审核', '通过课程审核（初中物理实验专题）', '192.168.1.105', '2024-05-23 10:12:08'),
(3, '赵财务', '提现管理', '审核通过提现申请（TX202405220005）', '192.168.1.110', '2024-05-23 09:48:33'),
(4, '张运营', '公告管理', '发布公告（暑期课程优惠活动预告）', '192.168.1.102', '2024-05-23 09:05:17'),
(5, '王客服', '退款管理', '同意退款申请（TK202405210002）', '192.168.1.108', '2024-05-22 18:22:45'),
(6, '管理员', '角色权限', '编辑角色权限（运营管理员）', '192.168.1.100', '2024-05-22 16:40:52'),
(7, '张运营', '轮播图管理', '下线轮播图（物理竞赛冲刺营）', '192.168.1.102', '2024-05-22 14:15:30'),
(8, '管理员', '系统设置', '修改平台服务费率（18% -> 20%）', '192.168.1.100', '2024-05-20 10:02:11');

DROP TABLE IF EXISTS sys_setting;
CREATE TABLE sys_setting (
  id                   BIGINT PRIMARY KEY COMMENT '固定为1',
  platform_name        VARCHAR(128) DEFAULT '' COMMENT '平台名称',
  platform_logo        VARCHAR(255) DEFAULT '' COMMENT '平台Logo',
  service_phone        VARCHAR(32)  DEFAULT '' COMMENT '客服电话',
  service_time         VARCHAR(64)  DEFAULT '' COMMENT '客服时间',
  service_fee_rate     INT          DEFAULT 0 COMMENT '平台服务费率(%)',
  withdraw_min         INT          DEFAULT 0 COMMENT '最低提现金额(元)',
  withdraw_fee_rate    DECIMAL(5,2) DEFAULT 0 COMMENT '提现手续费率(%)',
  auto_confirm_days    INT          DEFAULT 0 COMMENT '自动确认天数',
  refund_audit_days    INT          DEFAULT 0 COMMENT '退款审核天数',
  teacher_audit_notice TINYINT(1)   DEFAULT 1 COMMENT '教师审核通知',
  course_audit_notice  TINYINT(1)   DEFAULT 1 COMMENT '课程审核通知',
  order_notice         TINYINT(1)   DEFAULT 1 COMMENT '订单通知',
  maintenance_mode     TINYINT(1)   DEFAULT 0 COMMENT '维护模式'
) COMMENT '系统设置';

INSERT INTO sys_setting VALUES
(1, 'TutorLink 家教平台', 'logo.png', '400-888-6666', '9:00-21:00', 20, 100, 0.6, 3, 2, 1, 1, 1, 0);

-- ============================================================
-- 用户管理：学生 / 家长 / 教师 / 教师认证审核
-- ============================================================
DROP TABLE IF EXISTS student;
CREATE TABLE student (
  id               BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '学生ID',
  avatar           VARCHAR(255) DEFAULT '' COMMENT '头像',
  nickname         VARCHAR(64)  DEFAULT '' COMMENT '昵称',
  name             VARCHAR(64)  DEFAULT '' COMMENT '姓名',
  phone            VARCHAR(32)  DEFAULT '' COMMENT '手机号(脱敏)',
  age              INT          DEFAULT 0 COMMENT '年龄',
  school           VARCHAR(128) DEFAULT '' COMMENT '学校',
  grade            VARCHAR(32)  DEFAULT '' COMMENT '年级',
  register_time    VARCHAR(32)  DEFAULT '' COMMENT '注册时间',
  status           VARCHAR(16)  DEFAULT '正常' COMMENT '状态:正常/禁用',
  bought_courses   INT          DEFAULT 0 COMMENT '购买课程数',
  study_hours      INT          DEFAULT 0 COMMENT '学习时长(小时)',
  finished_courses INT          DEFAULT 0 COMMENT '完成课程数',
  order_count      INT          DEFAULT 0 COMMENT '订单数量',
  total_spent      VARCHAR(32)  DEFAULT '¥0.00' COMMENT '消费金额',
  scores           JSON COMMENT '成绩记录',
  recent_orders    JSON COMMENT '最近订单',
  openid           VARCHAR(64)  DEFAULT '' COMMENT '微信openid(小程序预留)'
) COMMENT '学生';

INSERT INTO student (id, avatar, nickname, name, phone, age, school, grade, register_time, status, bought_courses, study_hours, finished_courses, order_count, total_spent, scores, recent_orders) VALUES
(1, '', '张小明', '张小明', '138****1234', 16, '市第一中学', '高一', '2024-01-15 10:23:45', '正常', 6, 128, 4, 8, '¥3,680.00',
 '[{"subject":"数学","score":"92分（第3次月考）"},{"subject":"物理","score":"85分（第3次月考）"}]',
 '[{"orderNo":"DD202405230001","course":"高中数学一对一辅导","amount":"¥150.00","time":"2024-05-23"},{"orderNo":"DD202405180012","course":"高中物理竞赛辅导","amount":"¥180.00","time":"2024-05-18"}]'),
(2, '', '王小红', '王小红', '139****5678', 14, '实验中学', '初二', '2024-02-03 14:12:30', '正常', 4, 86, 3, 5, '¥2,150.00',
 '[{"subject":"英语","score":"95分（期中考试）"}]',
 '[{"orderNo":"DD202405230002","course":"初中英语提升班","amount":"¥120.00","time":"2024-05-23"}]'),
(3, '', '李小刚', '李小刚', '137****9012', 11, '育才小学', '五年级', '2024-02-18 09:45:12', '正常', 3, 52, 2, 3, '¥1,200.00',
 '[{"subject":"数学","score":"98分（单元测试）"}]',
 '[{"orderNo":"DD202405230003","course":"小学数学思维训练","amount":"¥100.00","time":"2024-05-23"}]'),
(4, '', '刘小花', '刘小花', '136****3456', 17, '市第二中学', '高二', '2024-03-05 16:28:56', '正常', 5, 110, 4, 6, '¥2,940.00',
 '[{"subject":"物理","score":"88分（第2次月考）"}]',
 '[{"orderNo":"DD202405230004","course":"高中物理竞赛辅导","amount":"¥180.00","time":"2024-05-23"}]'),
(5, '', '赵小强', '赵小强', '135****7890', 13, '第三中学', '初一', '2024-03-22 11:05:33', '禁用', 2, 30, 1, 2, '¥880.00',
 '[{"subject":"语文","score":"82分（期中考试）"}]',
 '[{"orderNo":"DD202405230005","course":"初中语文阅读写作","amount":"¥110.00","time":"2024-05-23"}]'),
(6, '', '陈小美', '陈小美', '188****2468', 15, '外国语学校', '初三', '2024-04-01 08:50:20', '正常', 7, 145, 5, 9, '¥4,320.00',
 '[{"subject":"英语","score":"108分（一模考试）"}]',
 '[{"orderNo":"DD202405200018","course":"初中英语提升班","amount":"¥120.00","time":"2024-05-20"}]'),
(7, '', '周小杰', '周小杰', '158****1357', 10, '中心小学', '四年级', '2024-04-16 15:34:08', '正常', 2, 26, 1, 2, '¥760.00',
 '[{"subject":"数学","score":"95分（单元测试）"}]',
 '[{"orderNo":"DD202405150009","course":"小学数学思维训练","amount":"¥100.00","time":"2024-05-15"}]'),
(8, '', '吴小兰', '吴小兰', '176****8642', 18, '市第一中学', '高三', '2024-05-02 19:22:41', '正常', 8, 210, 6, 10, '¥6,800.00',
 '[{"subject":"数学","score":"135分（二模考试）"}]',
 '[{"orderNo":"DD202405210022","course":"高中数学一对一辅导","amount":"¥150.00","time":"2024-05-21"}]'),
(9, '', '李小美', '李小美', '138****1111', 11, '育才小学', '五年级', '2024-05-12 09:30:00', '正常', 1, 12, 0, 1, '¥480.00',
 '[]',
 '[]');

DROP TABLE IF EXISTS parent;
CREATE TABLE parent (
  id             BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '家长ID',
  avatar         VARCHAR(255) DEFAULT '' COMMENT '头像',
  nickname       VARCHAR(64)  DEFAULT '' COMMENT '昵称',
  phone          VARCHAR(32)  DEFAULT '' COMMENT '手机号(脱敏)',
  children_count INT          DEFAULT 0 COMMENT '孩子数量',
  total_spent    VARCHAR(32)  DEFAULT '¥0.00' COMMENT '消费金额',
  register_time  VARCHAR(32)  DEFAULT '' COMMENT '注册时间',
  status         VARCHAR(16)  DEFAULT '正常' COMMENT '状态:正常/禁用',
  children       JSON COMMENT '孩子信息',
  order_count    INT          DEFAULT 0 COMMENT '订单数量',
  bought_courses INT          DEFAULT 0 COMMENT '购买课程数',
  openid         VARCHAR(64)  DEFAULT '' COMMENT '微信openid(小程序预留)'
) COMMENT '家长';

INSERT INTO parent (id, avatar, nickname, phone, children_count, total_spent, register_time, status, children, order_count, bought_courses) VALUES
(1, '', '张爸爸', '138****1111', 1, '¥3,680.00', '2024-01-15 10:30:22', '正常',
 '[{"name":"张小明","age":16,"grade":"高一","study":"在学2门课程，本月学习28小时"}]', 8, 6),
(2, '', '王妈妈', '139****2222', 2, '¥5,470.00', '2024-02-03 14:20:15', '正常',
 '[{"name":"王小红","age":14,"grade":"初二","study":"在学2门课程，本月学习22小时"},{"name":"王小虎","age":9,"grade":"三年级","study":"在学1门课程，本月学习10小时"}]', 12, 9),
(3, '', '李妈妈', '137****3333', 1, '¥1,200.00', '2024-02-18 09:50:40', '正常',
 '[{"name":"李小刚","age":11,"grade":"五年级","study":"在学1门课程，本月学习12小时"}]', 3, 3),
(4, '', '刘爸爸', '136****4444', 1, '¥2,940.00', '2024-03-05 16:35:10', '正常',
 '[{"name":"刘小花","age":17,"grade":"高二","study":"在学2门课程，本月学习25小时"}]', 6, 5),
(5, '', '赵妈妈', '135****5555', 1, '¥880.00', '2024-03-22 11:12:05', '禁用',
 '[{"name":"赵小强","age":13,"grade":"初一","study":"在学1门课程，本月学习6小时"}]', 2, 2),
(6, '', '陈爸爸', '188****6666', 2, '¥7,150.00', '2024-04-01 08:55:33', '正常',
 '[{"name":"陈小美","age":15,"grade":"初三","study":"在学3门课程，本月学习32小时"},{"name":"陈小天","age":7,"grade":"一年级","study":"在学1门课程，本月学习8小时"}]', 14, 10);

DROP TABLE IF EXISTS teacher;
CREATE TABLE teacher (
  id              BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '教师ID',
  avatar          VARCHAR(255) DEFAULT '' COMMENT '头像',
  name            VARCHAR(64)  DEFAULT '' COMMENT '姓名',
  education       VARCHAR(32)  DEFAULT '' COMMENT '学历',
  school          VARCHAR(128) DEFAULT '' COMMENT '毕业院校',
  major           VARCHAR(64)  DEFAULT '' COMMENT '专业',
  subjects        JSON COMMENT '教授科目',
  cert_status     VARCHAR(16)  DEFAULT '待审核' COMMENT '认证状态:已认证/待审核/已拒绝',
  rating          DECIMAL(3,1) DEFAULT 0 COMMENT '评分',
  order_count     INT          DEFAULT 0 COMMENT '订单数量',
  income          VARCHAR(32)  DEFAULT '¥0.00' COMMENT '收入',
  id_card         VARCHAR(64)  DEFAULT '' COMMENT '身份证(脱敏)',
  phone           VARCHAR(32)  DEFAULT '' COMMENT '手机号(脱敏)',
  teach_years     INT          DEFAULT 0 COMMENT '教龄',
  service_area    VARCHAR(255) DEFAULT '' COMMENT '服务区域',
  intro           VARCHAR(500) DEFAULT '' COMMENT '教学简介',
  students        INT          DEFAULT 0 COMMENT '服务学生数',
  finished_orders INT          DEFAULT 0 COMMENT '完成订单数',
  avg_rating      DECIMAL(3,1) DEFAULT 0 COMMENT '平均评分',
  cert_files      JSON COMMENT '认证材料',
  reviews         JSON COMMENT '学生评价',
  rate2           DECIMAL(3,1) DEFAULT 0 COMMENT '近期评分(小程序展示)',
  price           INT          DEFAULT 0 COMMENT '课时价(元/小时,小程序展示)',
  tags            JSON COMMENT '特色标签(小程序展示)',
  openid          VARCHAR(64)  DEFAULT '' COMMENT '微信openid(小程序预留)'
) COMMENT '教师';

INSERT INTO teacher (id, avatar, name, education, school, major, subjects, cert_status, rating, order_count, income, id_card, phone, teach_years, service_area, intro, students, finished_orders, avg_rating, cert_files, reviews, rate2, price, tags) VALUES
(1, '', '李老师', '硕士', '北京师范大学', '数学与应用数学', '["高中数学","竞赛数学"]', '已认证', 4.9, 356, '¥53,400.00', '110***********1234', '138****0001', 8, '海淀区、朝阳区（支持线上）',
 '8年高中数学教学经验，擅长高考冲刺与竞赛辅导，教学理念注重思维训练。', 128, 342, 4.9, '["教师资格证","学历证明","荣誉证书"]',
 '[{"user":"张小明","rating":5,"content":"讲解非常细致，成绩提升明显！","reply":"感谢认可，继续加油！"},{"user":"吴小兰","rating":5,"content":"压轴题思路讲得特别清楚。","reply":""}]',
 4.9, 150, '["经验丰富","耐心细致"]'),
(2, '', '王老师', '本科', '华东师范大学', '英语', '["初中英语","口语提升"]', '已认证', 4.8, 289, '¥34,680.00', '310***********5678', '139****0002', 6, '徐汇区（支持线上）',
 '6年初中英语教学经验，擅长语法体系梳理与听说训练。', 96, 275, 4.8, '["教师资格证","学历证明"]',
 '[{"user":"王小红","rating":5,"content":"课堂气氛活跃，孩子很喜欢。","reply":"谢谢家长支持！"}]',
 4.8, 120, '["口语流利","提分明显"]'),
(3, '', '张老师', '硕士', '华中师范大学', '小学教育', '["小学数学","思维训练"]', '已认证', 4.7, 215, '¥21,500.00', '420***********9012', '137****0003', 5, '武昌区（支持线上）',
 '专注小学数学思维培养，善于用游戏化方式激发学习兴趣。', 82, 203, 4.7, '["教师资格证","学历证明"]',
 '[{"user":"李小刚","rating":5,"content":"老师讲课很有趣，孩子爱上了数学。","reply":""}]',
 4.7, 100, '["趣味教学","思维训练"]'),
(4, '', '陈老师', '博士', '清华大学', '物理学', '["高中物理","物理竞赛"]', '已认证', 4.9, 198, '¥35,640.00', '110***********3456', '136****0004', 10, '海淀区（支持线上）',
 '物理学博士，10年竞赛辅导经验，多名学生获省级以上奖项。', 64, 190, 4.9, '["教师资格证","学历证明","荣誉证书"]',
 '[{"user":"刘小花","rating":5,"content":"竞赛思路讲得透彻，收获很大。","reply":"继续努力！"}]',
 4.9, 180, '["名校毕业","竞赛辅导"]'),
(5, '', '刘老师', '本科', '南京师范大学', '汉语言文学', '["初中语文","阅读写作"]', '待审核', 4.6, 167, '¥18,370.00', '320***********7890', '135****0005', 4, '鼓楼区（支持线上）',
 '4年语文教学经验，擅长阅读理解与作文提升。', 58, 155, 4.6, '["教师资格证","学历证明"]',
 '[{"user":"赵小强","rating":4,"content":"作文批改很认真。","reply":""}]',
 4.6, 110, '["阅读写作","认真负责"]'),
(6, '', '杨老师', '硕士', '复旦大学', '化学', '["高中化学"]', '待审核', 0, 0, '¥0.00', '310***********2468', '188****0006', 3, '杨浦区（支持线上）',
 '3年高中化学教学经验，注重实验思维与知识体系构建。', 0, 0, 0, '["教师资格证","学历证明"]', '[]',
 0, 130, '["思路清晰"]'),
(7, '', '黄老师', '本科', '广州大学', '计算机科学', '["少儿编程"]', '已拒绝', 0, 0, '¥0.00', '440***********1357', '158****0007', 2, '天河区（仅线上）',
 '2年少儿编程教学经验，Scratch/Python 启蒙。', 0, 0, 0, '["学历证明"]', '[]',
 0, 90, '["编程启蒙"]');

DROP TABLE IF EXISTS teacher_audit;
CREATE TABLE teacher_audit (
  id           BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '审核ID',
  name         VARCHAR(64)  DEFAULT '' COMMENT '教师姓名',
  phone        VARCHAR(32)  DEFAULT '' COMMENT '手机号(脱敏)',
  id_card      VARCHAR(64)  DEFAULT '' COMMENT '身份证(脱敏)',
  school       VARCHAR(128) DEFAULT '' COMMENT '毕业院校',
  education    VARCHAR(32)  DEFAULT '' COMMENT '学历',
  major        VARCHAR(64)  DEFAULT '' COMMENT '专业',
  certificates JSON COMMENT '资质证书',
  experience   VARCHAR(500) DEFAULT '' COMMENT '教学经历',
  honors       JSON COMMENT '荣誉证明',
  submit_time  VARCHAR(32)  DEFAULT '' COMMENT '提交时间',
  status       VARCHAR(16)  DEFAULT '待审核' COMMENT '状态:待审核/已通过/已拒绝/待补充',
  remark       VARCHAR(255) DEFAULT '' COMMENT '审核备注(拒绝原因/补充说明)',
  wx_user_id   BIGINT       DEFAULT NULL COMMENT '提交申请的小程序用户ID(管理后台录入为空)'
) COMMENT '教师认证审核';

INSERT INTO teacher_audit (id, name, phone, id_card, school, education, major, certificates, experience, honors, submit_time, status, remark) VALUES
(101, '刘老师', '135****0005', '320***********7890', '南京师范大学', '本科', '汉语言文学',
 '["教师资格证（高级中学·语文）","学历证明（本科毕业证）"]', '4年初中语文教学经验，曾任某培训机构语文教研组长', '["2023年度优秀教师"]',
 '2024-05-21 10:15:30', '待审核', ''),
(102, '杨老师', '188****0006', '310***********2468', '复旦大学', '硕士', '化学',
 '["教师资格证（高级中学·化学）","学历证明（硕士学位证）"]', '3年高中化学教学经验', '[]',
 '2024-05-22 14:40:12', '待审核', ''),
(103, '黄老师', '158****0007', '440***********1357', '广州大学', '本科', '计算机科学',
 '["学历证明（本科毕业证）"]', '2年少儿编程教学经验', '[]',
 '2024-05-19 09:05:44', '已拒绝', ''),
(104, '孙老师', '177****0008', '370***********8899', '山东师范大学', '硕士', '英语',
 '["教师资格证（初级中学·英语）","学历证明（硕士学位证）","专业八级证书"]', '5年初中英语教学经验', '["市级教学能手"]',
 '2024-05-23 08:30:05', '待审核', '');

-- ============================================================
-- 课程管理：课程 / 课程审核 / 学段-科目分类
-- ============================================================
DROP TABLE IF EXISTS course;
CREATE TABLE course (
  id           BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '课程ID',
  name         VARCHAR(128) DEFAULT '' COMMENT '课程名称',
  teacher      VARCHAR(64)  DEFAULT '' COMMENT '教师',
  subject      VARCHAR(32)  DEFAULT '' COMMENT '科目',
  grade        VARCHAR(32)  DEFAULT '' COMMENT '学段',
  price        VARCHAR(32)  DEFAULT '' COMMENT '价格(展示)',
  price_num    DECIMAL(10,2) DEFAULT 0 COMMENT '价格数值(小程序预留)',
  hours        INT          DEFAULT 0 COMMENT '课时数',
  mode         VARCHAR(32)  DEFAULT '' COMMENT '授课方式',
  status       VARCHAR(16)  DEFAULT '待审核' COMMENT '状态:待审核/已上线/已拒绝/已下架',
  publish_time VARCHAR(32)  DEFAULT '' COMMENT '发布时间',
  intro        VARCHAR(500) DEFAULT '' COMMENT '课程介绍',
  students     INT          DEFAULT 0 COMMENT '购买人数',
  tags         JSON COMMENT '课程标签(小程序展示)',
  outline      JSON COMMENT '课程大纲(小程序展示)',
  cover        VARCHAR(255) DEFAULT '' COMMENT '封面图(小程序预留)'
) COMMENT '课程';

INSERT INTO course (id, name, teacher, subject, grade, price, price_num, hours, mode, status, publish_time, intro, students, tags, outline) VALUES
(1, '高中数学一对一辅导', '李老师', '数学', '高中', '¥150/小时', 150, 40, '线上+线下', '已上线', '2024-01-20 10:00:00', '针对高考数学核心考点进行一对一专项辅导，涵盖函数、导数、圆锥曲线等重点模块。', 1568,
 '["高中","定制教学","随时约课"]', '["函数与导数","三角函数与解三角形","数列与不等式","圆锥曲线"]'),
(2, '初中英语提升班', '王老师', '英语', '初中', '¥120/小时', 120, 30, '线上', '已上线', '2024-02-01 14:30:00', '系统梳理初中语法体系，强化听说读写综合能力。', 1246,
 '["初中","语法体系","听说训练"]', '["时态语法精讲","阅读理解技巧","听力专项训练","口语表达提升"]'),
(3, '小学数学思维训练', '张老师', '数学', '小学', '¥100/小时', 100, 24, '线上', '已上线', '2024-02-15 09:20:00', '通过趣味题目培养孩子数学思维，激发学习兴趣。', 968,
 '["小学","思维训练","趣味教学"]', '["数与运算","图形与空间","逻辑推理","应用题专项"]'),
(4, '高中物理竞赛辅导', '陈老师', '物理', '高中', '¥180/小时', 180, 48, '线下', '已上线', '2024-03-01 16:00:00', '面向物理竞赛的系统训练，力学、电磁学专题突破。', 856,
 '["高中","竞赛冲刺","专题突破"]', '["力学专题","电磁学专题","热学与光学","竞赛真题演练"]'),
(5, '初中语文阅读写作', '刘老师', '语文', '初中', '¥110/小时', 110, 32, '线上', '已上线', '2024-03-10 11:45:00', '阅读理解答题技巧 + 作文素材积累与写作训练。', 789,
 '["初中","阅读理解","作文提升"]', '["记叙文阅读","说明文阅读","作文素材积累","写作技巧训练"]'),
(6, '高中化学基础强化', '杨老师', '化学', '高中', '¥130/小时', 130, 36, '线上', '待审核', '2024-05-22 15:10:00', '化学基础知识体系梳理，实验题专项训练。', 0,
 '["高中","基础强化"]', '["物质结构","化学反应原理","元素化合物","实验题专项"]'),
(7, '少儿编程 Scratch 启蒙', '黄老师', '编程', '小学', '¥90/小时', 90, 20, '线上', '已拒绝', '2024-05-18 10:30:00', 'Scratch 图形化编程入门，培养逻辑思维。', 0,
 '["小学","编程启蒙"]', '["Scratch 入门","角色与舞台","逻辑积木","小游戏制作"]'),
(8, '大学高等数学辅导', '李老师', '数学', '大学', '¥160/小时', 160, 30, '线上', '已下架', '2024-01-05 09:00:00', '高等数学期末冲刺与考研数学基础辅导。', 132,
 '["大学","期末冲刺"]', '["极限与连续","导数与微分","积分学","无穷级数"]');

DROP TABLE IF EXISTS course_audit;
CREATE TABLE course_audit (
  id          BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '审核ID',
  name        VARCHAR(128) DEFAULT '' COMMENT '课程名称',
  teacher     VARCHAR(64)  DEFAULT '' COMMENT '教师',
  subject     VARCHAR(32)  DEFAULT '' COMMENT '科目',
  grade       VARCHAR(32)  DEFAULT '' COMMENT '学段',
  price       VARCHAR(32)  DEFAULT '' COMMENT '价格(展示)',
  hours       INT          DEFAULT 0 COMMENT '课时数',
  intro       VARCHAR(500) DEFAULT '' COMMENT '课程介绍',
  cover       VARCHAR(255) DEFAULT '' COMMENT '课程封面',
  submit_time VARCHAR(32)  DEFAULT '' COMMENT '提交时间',
  status      VARCHAR(16)  DEFAULT '待审核' COMMENT '状态:待审核/已上线/已拒绝',
  remark      VARCHAR(255) DEFAULT '' COMMENT '审核备注'
) COMMENT '课程审核';

INSERT INTO course_audit (id, name, teacher, subject, grade, price, hours, intro, cover, submit_time, status, remark) VALUES
(201, '高中化学基础强化', '杨老师', '化学', '高中', '¥130/小时', 36, '化学基础知识体系梳理，覆盖必修一/必修二核心考点，实验题专项训练。', '课程封面图.jpg', '2024-05-22 15:10:00', '待审核', ''),
(202, '初中数学几何专题', '张老师', '数学', '初中', '¥115/小时', 28, '全等三角形、相似、圆等几何模块专题突破。', '课程封面图.jpg', '2024-05-23 09:25:40', '待审核', ''),
(203, '高考英语冲刺班', '王老师', '英语', '高中', '¥140/小时', 32, '高考英语阅读、完形、写作全题型冲刺训练。', '课程封面图.jpg', '2024-05-23 11:02:18', '待审核', ''),
(204, '少儿编程 Scratch 启蒙', '黄老师', '编程', '小学', '¥90/小时', 20, 'Scratch 图形化编程入门，培养逻辑思维。', '课程封面图.jpg', '2024-05-18 10:30:00', '已拒绝', ''),
(205, '初中物理实验专题', '陈老师', '物理', '初中', '¥125/小时', 24, '中考物理实验题解题方法与实操演示。', '课程封面图.jpg', '2024-05-20 14:55:33', '已上线', '');

DROP TABLE IF EXISTS course_category;
CREATE TABLE course_category (
  id           BIGINT PRIMARY KEY COMMENT '分类ID',
  parent_id    BIGINT DEFAULT 0 COMMENT '父级ID(0为学段)',
  name         VARCHAR(64) DEFAULT '' COMMENT '分类名称',
  sort         INT DEFAULT 0 COMMENT '排序',
  status       VARCHAR(16) DEFAULT '启用' COMMENT '状态:启用/停用',
  course_count INT DEFAULT 0 COMMENT '课程数量'
) COMMENT '课程分类(学段-科目两级)';

INSERT INTO course_category (id, parent_id, name, sort, status, course_count) VALUES
(1, 0, '小学', 1, '启用', 1268),
(11, 1, '数学', 1, '启用', 486),
(12, 1, '语文', 2, '启用', 392),
(13, 1, '英语', 3, '启用', 390),
(2, 0, '初中', 2, '启用', 2156),
(21, 2, '数学', 1, '启用', 612),
(22, 2, '英语', 2, '启用', 578),
(23, 2, '语文', 3, '启用', 420),
(24, 2, '物理', 4, '启用', 356),
(25, 2, '化学', 5, '启用', 190),
(3, 0, '高中', 3, '启用', 2841),
(31, 3, '数学', 1, '启用', 856),
(32, 3, '英语', 2, '启用', 692),
(33, 3, '物理', 3, '启用', 587),
(34, 3, '化学', 4, '启用', 426),
(35, 3, '语文', 5, '启用', 280),
(4, 0, '大学', 4, '启用', 356),
(41, 4, '高等数学', 1, '启用', 198),
(42, 4, '大学英语', 2, '启用', 158),
(5, 0, '兴趣课程', 5, '启用', 271),
(51, 5, '编程', 1, '启用', 156),
(52, 5, '美术', 2, '启用', 68),
(53, 5, '音乐', 3, '停用', 47);

-- ============================================================
-- 订单管理：订单 / 评价 / 退款
-- ============================================================
DROP TABLE IF EXISTS t_order;
CREATE TABLE t_order (
  id          BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '订单ID',
  order_no    VARCHAR(64) NOT NULL UNIQUE COMMENT '订单编号',
  student     VARCHAR(64) DEFAULT '' COMMENT '学生',
  parent      VARCHAR(64) DEFAULT '' COMMENT '家长',
  teacher     VARCHAR(64) DEFAULT '' COMMENT '教师',
  course      VARCHAR(128) DEFAULT '' COMMENT '课程',
  amount      VARCHAR(32) DEFAULT '' COMMENT '金额(展示)',
  amount_num  DECIMAL(10,2) DEFAULT 0 COMMENT '金额数值(小程序预留)',
  status      VARCHAR(16) DEFAULT '待支付' COMMENT '状态:待支付/待确认/进行中/已完成/退款中/已取消',
  create_time VARCHAR(32) DEFAULT '' COMMENT '创建时间',
  hours       INT DEFAULT 0 COMMENT '课时',
  class_time  VARCHAR(64) DEFAULT '—' COMMENT '授课时间',
  pay_way     VARCHAR(32) DEFAULT '—' COMMENT '支付方式',
  pay_time    VARCHAR(32) DEFAULT '—' COMMENT '支付时间'
) COMMENT '订单';

INSERT INTO t_order (id, order_no, student, parent, teacher, course, amount, amount_num, status, create_time, hours, class_time, pay_way, pay_time) VALUES
(1, 'DD202405230001', '张小明', '张爸爸', '李老师', '高中数学一对一辅导', '¥150.00', 150, '待支付', '2024-05-23 14:30:25', 1, '2024-05-25 19:00-20:00', '—', '—'),
(2, 'DD202405230002', '王小红', '王妈妈', '王老师', '初中英语提升班', '¥120.00', 120, '待确认', '2024-05-23 14:25:18', 1, '2024-05-26 18:00-19:00', '微信支付', '2024-05-23 14:26:02'),
(3, 'DD202405230003', '李小刚', '李妈妈', '张老师', '小学数学思维训练', '¥100.00', 100, '进行中', '2024-05-23 14:20:15', 1, '2024-05-24 17:00-18:00', '微信支付', '2024-05-23 14:21:33'),
(4, 'DD202405230004', '刘小花', '刘爸爸', '陈老师', '高中物理竞赛辅导', '¥180.00', 180, '已完成', '2024-05-23 14:15:10', 1, '2024-05-23 16:00-17:00', '微信支付', '2024-05-23 14:16:08'),
(5, 'DD202405230005', '赵小强', '赵妈妈', '刘老师', '初中语文阅读写作', '¥110.00', 110, '已取消', '2024-05-23 14:10:05', 1, '—', '—', '—'),
(6, 'DD202405220089', '陈小美', '陈爸爸', '王老师', '初中英语提升班', '¥240.00', 240, '已完成', '2024-05-22 10:35:42', 2, '2024-05-22 18:00-20:00', '微信支付', '2024-05-22 10:36:20'),
(7, 'DD202405220076', '吴小兰', '—', '李老师', '高中数学一对一辅导', '¥300.00', 300, '退款中', '2024-05-22 09:12:11', 2, '2024-05-27 19:00-21:00', '微信支付', '2024-05-22 09:13:05'),
(8, 'DD202405210063', '周小杰', '—', '张老师', '小学数学思维训练', '¥100.00', 100, '已完成', '2024-05-21 15:48:27', 1, '2024-05-21 17:00-18:00', '微信支付', '2024-05-21 15:49:14'),
(9, 'DD202405240011', '王小红', '王妈妈', '李老师', '高中数学一对一辅导', '¥150.00', 150, '待确认', '2024-05-24 10:12:30', 1, '2024-05-26 19:00-20:00', '微信支付', '2024-05-24 10:13:05'),
(10, 'DD202405240012', '李小刚', '李妈妈', '李老师', '高中数学一对一辅导', '¥150.00', 150, '进行中', '2024-05-24 09:40:11', 1, '2024-05-24 19:00-20:00', '微信支付', '2024-05-24 09:41:02'),
(11, 'DD202405210058', '张小明', '张爸爸', '李老师', '高中数学一对一辅导', '¥150.00', 150, '已完成', '2024-05-21 15:20:40', 1, '2024-05-23 19:00-20:00', '微信支付', '2024-05-21 15:21:18');

DROP TABLE IF EXISTS review;
CREATE TABLE review (
  id        BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '评价ID',
  user_name VARCHAR(64)  DEFAULT '' COMMENT '评价用户',
  role      VARCHAR(16)  DEFAULT '' COMMENT '用户角色:学生/家长',
  teacher   VARCHAR(64)  DEFAULT '' COMMENT '教师',
  course    VARCHAR(128) DEFAULT '' COMMENT '课程',
  rating    INT          DEFAULT 5 COMMENT '评分',
  content   VARCHAR(500) DEFAULT '' COMMENT '评价内容',
  time      VARCHAR(32)  DEFAULT '' COMMENT '评价时间',
  status    VARCHAR(16)  DEFAULT '正常' COMMENT '状态:正常/已标记',
  reply     VARCHAR(500) DEFAULT '' COMMENT '教师回复'
) COMMENT '评价';

INSERT INTO review (id, user_name, role, teacher, course, rating, content, time, status, reply) VALUES
(1, '张小明', '学生', '李老师', '高中数学一对一辅导', 5, '李老师讲解非常细致，导数专题的解题思路特别清晰，这次月考数学提升了15分！', '2024-05-22 20:15:30', '正常', '感谢认可，继续加油！'),
(2, '王妈妈', '家长', '王老师', '初中英语提升班', 5, '王老师课堂气氛活跃，孩子每次上课都很积极，口语进步明显。', '2024-05-22 18:40:12', '正常', '谢谢家长支持！'),
(3, '李小刚', '学生', '张老师', '小学数学思维训练', 5, '张老师讲课很有趣，用游戏的方式教数学，我现在特别喜欢数学课。', '2024-05-21 19:05:44', '正常', ''),
(4, '刘小花', '学生', '陈老师', '高中物理竞赛辅导', 5, '陈老师竞赛思路讲得透彻，力学专题收获很大。', '2024-05-21 17:22:08', '正常', '继续努力！'),
(5, '赵小强', '学生', '刘老师', '初中语文阅读写作', 4, '作文批改很认真，就是课后作业有点多。', '2024-05-20 21:10:36', '正常', ''),
(6, '匿名用户', '学生', '刘老师', '初中语文阅读写作', 1, '含不当言论内容（已被系统标记）', '2024-05-20 22:35:19', '已标记', ''),
(7, '陈爸爸', '家长', '王老师', '初中英语提升班', 5, '老师很负责，每节课后都有详细的学习反馈。', '2024-05-19 20:55:27', '正常', ''),
(8, '吴小兰', '学生', '李老师', '高中数学一对一辅导', 5, '压轴题解题思路讲得特别清楚，老师很有耐心。', '2024-05-21 20:40:15', '正常', ''),
(9, '张爸爸', '家长', '李老师', '高中数学一对一辅导', 4, '老师很负责，每节课后都有详细反馈，孩子进步明显。', '2024-05-20 19:32:08', '正常', '');

DROP TABLE IF EXISTS refund;
CREATE TABLE refund (
  id         BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '退款ID',
  refund_no  VARCHAR(64) NOT NULL UNIQUE COMMENT '退款编号',
  order_no   VARCHAR(64) DEFAULT '' COMMENT '订单编号',
  user_name  VARCHAR(64) DEFAULT '' COMMENT '申请用户',
  teacher    VARCHAR(64) DEFAULT '' COMMENT '教师',
  course     VARCHAR(128) DEFAULT '' COMMENT '课程',
  amount     VARCHAR(32) DEFAULT '' COMMENT '退款金额(展示)',
  reason     VARCHAR(500) DEFAULT '' COMMENT '退款原因',
  apply_time VARCHAR(32) DEFAULT '' COMMENT '申请时间',
  status     VARCHAR(16) DEFAULT '待审核' COMMENT '状态:待审核/已同意/已退款/已拒绝',
  remark     VARCHAR(255) DEFAULT '' COMMENT '处理备注'
) COMMENT '退款申请';

INSERT INTO refund (id, refund_no, order_no, user_name, teacher, course, amount, reason, apply_time, status, remark) VALUES
(1, 'TK202405230001', 'DD202405220076', '吴小兰', '李老师', '高中数学一对一辅导', '¥300.00', '临近高考，学校安排晚自习，时间冲突无法上课', '2024-05-23 09:30:15', '待审核', ''),
(2, 'TK202405220003', 'DD202405200045', '王妈妈', '王老师', '初中英语提升班', '¥120.00', '孩子生病，需要休养两周', '2024-05-22 16:20:40', '待审核', ''),
(3, 'TK202405210002', 'DD202405190032', '周小杰', '张老师', '小学数学思维训练', '¥100.00', '误操作重复下单', '2024-05-21 11:05:22', '已同意', ''),
(4, 'TK202405200001', 'DD202405180027', '赵妈妈', '刘老师', '初中语文阅读写作', '¥110.00', '对课程内容不满意', '2024-05-20 14:42:18', '已拒绝', ''),
(5, 'TK202405190004', 'DD202405170015', '陈爸爸', '陈老师', '高中物理竞赛辅导', '¥360.00', '教师临时有事无法授课，协商退款', '2024-05-19 10:15:50', '已退款', '');

-- ============================================================
-- 课堂管理：课堂记录 / 作业 / 排课 / 学习报告
-- ============================================================
DROP TABLE IF EXISTS lesson;
CREATE TABLE lesson (
  id            BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
  lesson_no     VARCHAR(32)  DEFAULT '' COMMENT '课堂编号',
  teacher       VARCHAR(64)  DEFAULT '' COMMENT '教师',
  student       VARCHAR(64)  DEFAULT '' COMMENT '学生',
  course        VARCHAR(128) DEFAULT '' COMMENT '课程',
  class_time    VARCHAR(64)  DEFAULT '' COMMENT '课程时间',
  method        VARCHAR(32)  DEFAULT '腾讯会议' COMMENT '授课方式',
  meeting_id    VARCHAR(32)  DEFAULT '' COMMENT '腾讯会议号',
  sign_status   VARCHAR(16)  DEFAULT '待上课' COMMENT '签到状态:已签到/未签到/待上课',
  finish_status VARCHAR(16)  DEFAULT '未开始' COMMENT '完成情况:已完成/进行中/未开始/已取消',
  feedback      VARCHAR(500) DEFAULT '' COMMENT '教学反馈',
  record        JSON COMMENT '课堂记录{content,rating,comment,homework}',
  materials     JSON COMMENT '课堂资料文件名列表',
  report_status VARCHAR(16)  DEFAULT '未生成' COMMENT '学习报告状态:已生成/未生成'
) COMMENT '课堂记录';

INSERT INTO lesson (id, lesson_no, teacher, student, course, class_time, method, meeting_id, sign_status, finish_status, feedback, record, materials, report_status) VALUES
(1, 'LS20240523001', '李老师', '张小明', '高中数学一对一辅导', '2024-05-23 19:00-20:00', '腾讯会议', '826 3391 5027', '已签到', '已完成', '本节课完成导数单调性专题，掌握情况良好，课后需巩固含参讨论题型。',
 '{"content":"导数单调性专题","rating":5,"comment":"掌握：导数单调性；需加强：含参讨论","homework":"完成P45 第1~8题"}', '["导数专题讲义.pdf","课堂练习.doc"]', '已生成'),
(2, 'LS20240523002', '王老师', '王小红', '初中英语提升班', '2024-05-23 18:00-19:00', '腾讯会议', '511 8027 4436', '已签到', '已完成', '完成宾语从句语法讲解，随堂练习正确率85%，口语表达有进步。',
 '{"content":"宾语从句语法","rating":4,"comment":"掌握：宾语从句；需加强：长难句分析","homework":"背诵单元词汇并完成练习册P12"}', '["宾语从句讲义.pdf"]', '已生成'),
(3, 'LS20240523003', '张老师', '李小刚', '小学数学思维训练', '2024-05-23 17:00-18:00', '腾讯会议', '905 2214 8873', '已签到', '进行中', '', NULL, '["思维训练题卡.pdf"]', '未生成'),
(4, 'LS20240523004', '陈老师', '刘小花', '高中物理竞赛辅导', '2024-05-23 16:00-17:00', '腾讯会议', '337 6650 1298', '已签到', '已完成', '完成动量守恒专题训练，综合题正确率提升，建议加练碰撞模型。',
 '{"content":"动量守恒专题","rating":5,"comment":"掌握：动量守恒；需加强：碰撞模型","homework":"完成竞赛真题卷第三套"}', '["动量专题讲义.pdf","竞赛真题卷.pdf"]', '已生成'),
(5, 'LS20240523005', '刘老师', '赵小强', '初中语文阅读写作', '2024-05-23 15:00-16:00', '腾讯会议', '442 9083 7712', '未签到', '已取消', '学生临时请假，课程已取消并协商补课时间。', NULL, '[]', '未生成'),
(6, 'LS20240524001', '李老师', '吴小兰', '高中数学一对一辅导', '2024-05-24 19:00-21:00', '腾讯会议', '618 5520 9034', '待上课', '未开始', '', NULL, '["函数讲义.pdf"]', '未生成'),
(7, 'LS20240524002', '王老师', '陈小美', '初中英语提升班', '2024-05-24 18:00-19:00', '腾讯会议', '750 1146 2289', '待上课', '未开始', '', NULL, '[]', '未生成'),
(8, 'LS20240525001', '李老师', '张小明', '高中数学一对一辅导', '2024-05-25 19:00-20:00', '腾讯会议', '811 2244 5566', '待上课', '未开始', '', NULL, '["函数讲义.pdf","课堂练习.doc"]', '未生成');

DROP TABLE IF EXISTS homework;
CREATE TABLE homework (
  id            BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '作业ID',
  lesson_no     VARCHAR(32)  DEFAULT '' COMMENT '关联课堂编号',
  course        VARCHAR(128) DEFAULT '' COMMENT '课程',
  student       VARCHAR(64)  DEFAULT '' COMMENT '学生',
  teacher       VARCHAR(64)  DEFAULT '' COMMENT '教师',
  requirement   VARCHAR(500) DEFAULT '' COMMENT '作业要求',
  submit_time   VARCHAR(32)  DEFAULT '' COMMENT '提交时间',
  submit_status VARCHAR(16)  DEFAULT '未提交' COMMENT '提交状态:已提交/未提交',
  review_status VARCHAR(16)  DEFAULT '待批改' COMMENT '批改状态:已批改/待批改',
  attachments   JSON COMMENT '提交附件文件名列表',
  remark        VARCHAR(500) DEFAULT '' COMMENT '批改批语'
) COMMENT '课后作业';

INSERT INTO homework (id, lesson_no, course, student, teacher, requirement, submit_time, submit_status, review_status, attachments, remark) VALUES
(1, 'LS20240523001', '高中数学一对一辅导', '张小明', '李老师', '完成P45 第1~8题，拍照上传', '2024-05-23 21:40', '已提交', '已批改', '["作业照片_1.jpg","作业照片_2.jpg"]', '整体完成质量高，第6题解法可以更简洁，已标注。'),
(2, 'LS20240523002', '初中英语提升班', '王小红', '王老师', '背诵单元词汇并完成练习册P12', '2024-05-23 22:05', '已提交', '待批改', '["练习册P12.pdf"]', ''),
(3, 'LS20240523004', '高中物理竞赛辅导', '刘小花', '陈老师', '完成竞赛真题卷第三套', '', '未提交', '待批改', '[]', ''),
(4, 'LS20240522001', '初中英语提升班', '陈小美', '王老师', '完成阅读理解专项练习A、B篇', '2024-05-22 21:15', '已提交', '已批改', '["阅读练习.pdf"]', 'A篇全对，B篇长难句理解有偏差，已附详解。'),
(5, 'LS20240521001', '小学数学思维训练', '周小杰', '张老师', '完成思维训练题卡第5组', '2024-05-21 20:30', '已提交', '已批改', '["题卡第5组.jpg"]', '全部正确，思路清晰，继续保持。'),
(6, 'LS20240525001', '高中数学一对一辅导', '张小明', '李老师', '完成 P23 第 1~10 题，书写工整并拍照上传，注意应用题的解题步骤。', '', '未提交', '待批改', '[]', '');

DROP TABLE IF EXISTS schedule;
CREATE TABLE schedule (
  id          BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '排课ID',
  lesson_date VARCHAR(16)  DEFAULT '' COMMENT '上课日期(yyyy-MM-dd)',
  teacher     VARCHAR(64)  DEFAULT '' COMMENT '教师',
  student     VARCHAR(64)  DEFAULT '' COMMENT '学生',
  course      VARCHAR(128) DEFAULT '' COMMENT '课程',
  time        VARCHAR(32)  DEFAULT '' COMMENT '时间段',
  status      VARCHAR(16)  DEFAULT '待上课' COMMENT '状态:已完成/进行中/待上课'
) COMMENT '排课';

INSERT INTO schedule (lesson_date, teacher, student, course, time, status) VALUES
('2024-05-20', '李老师', '张小明', '高中数学一对一辅导', '19:00-20:00', '已完成'),
('2024-05-21', '张老师', '周小杰', '小学数学思维训练', '17:00-18:00', '已完成'),
('2024-05-21', '陈老师', '刘小花', '高中物理竞赛辅导', '19:00-20:00', '已完成'),
('2024-05-22', '王老师', '陈小美', '初中英语提升班', '18:00-20:00', '已完成'),
('2024-05-23', '陈老师', '刘小花', '高中物理竞赛辅导', '16:00-17:00', '已完成'),
('2024-05-23', '张老师', '李小刚', '小学数学思维训练', '17:00-18:00', '进行中'),
('2024-05-23', '李老师', '张小明', '高中数学一对一辅导', '19:00-20:00', '进行中'),
('2024-05-24', '王老师', '陈小美', '初中英语提升班', '18:00-19:00', '待上课'),
('2024-05-24', '李老师', '吴小兰', '高中数学一对一辅导', '19:00-21:00', '待上课'),
('2024-05-25', '李老师', '张小明', '高中数学一对一辅导', '19:00-20:00', '待上课'),
('2024-05-26', '王老师', '王小红', '初中英语提升班', '18:00-19:00', '待上课'),
('2024-05-28', '刘老师', '赵小强', '初中语文阅读写作', '15:00-16:00', '待上课');

DROP TABLE IF EXISTS report;
CREATE TABLE report (
  id               BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '报告ID',
  student          VARCHAR(64)  DEFAULT '' COMMENT '学生',
  grade            VARCHAR(32)  DEFAULT '' COMMENT '年级',
  course           VARCHAR(128) DEFAULT '' COMMENT '课程',
  teacher          VARCHAR(64)  DEFAULT '' COMMENT '教师',
  period           VARCHAR(32)  DEFAULT '' COMMENT '报告周期',
  progress         INT DEFAULT 0 COMMENT '学习进度(%)',
  finished_lessons INT DEFAULT 0 COMMENT '已完成课时',
  total_lessons    INT DEFAULT 0 COMMENT '总课时',
  score_trend      JSON COMMENT '成绩变化',
  score_labels     JSON COMMENT '成绩标签',
  ability          JSON COMMENT '能力分析',
  comment          VARCHAR(500) DEFAULT '' COMMENT '教师评价'
) COMMENT '学习报告';

INSERT INTO report (id, student, grade, course, teacher, period, progress, finished_lessons, total_lessons, score_trend, score_labels, ability, comment) VALUES
(1, '张小明', '高一', '高中数学一对一辅导', '李老师', '2024年5月', 75, 30, 40, '[78,82,85,92]',
 '["第1次月考","第2次月考","期中考试","第3次月考"]',
 '{"基础知识":88,"解题能力":85,"思维逻辑":90,"学习态度":95,"应试技巧":80}',
 '学习态度端正，逻辑思维能力强，导数与圆锥曲线模块进步显著，建议加强选填压轴题限时训练。'),
(2, '王小红', '初二', '初中英语提升班', '王老师', '2024年5月', 60, 18, 30, '[82,86,90,95]',
 '["第1次月考","第2次月考","期中考试","第3次月考"]',
 '{"基础知识":90,"解题能力":82,"思维逻辑":80,"学习态度":92,"应试技巧":85}',
 '词汇量积累扎实，听力口语进步明显，阅读理解长难句分析能力有待加强。'),
(3, '李小刚', '五年级', '小学数学思维训练', '张老师', '2024年5月', 50, 12, 24, '[88,90,95,98]',
 '["单元测试1","单元测试2","期中考试","单元测试3"]',
 '{"基础知识":95,"解题能力":88,"思维逻辑":92,"学习态度":96,"应试技巧":85}',
 '思维活跃，对数学兴趣浓厚，应用题审题细心度有提升空间。'),
(4, '刘小花', '高二', '高中物理竞赛辅导', '陈老师', '2024年5月', 65, 31, 48, '[75,80,84,88]',
 '["第1次月考","第2次月考","期中考试","第3次月考"]',
 '{"基础知识":86,"解题能力":90,"思维逻辑":92,"学习态度":88,"应试技巧":82}',
 '物理建模能力突出，动量与能量综合题掌握良好，电磁感应模块需继续强化。');

-- ============================================================
-- 财务管理：提现 / 账单
-- ============================================================
DROP TABLE IF EXISTS withdrawal;
CREATE TABLE withdrawal (
  id          BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '提现ID',
  withdraw_no VARCHAR(64) NOT NULL UNIQUE COMMENT '提现编号',
  teacher     VARCHAR(64) DEFAULT '' COMMENT '教师',
  amount      VARCHAR(32) DEFAULT '' COMMENT '提现金额(展示)',
  amount_num  DECIMAL(12,2) DEFAULT 0 COMMENT '金额数值(小程序预留)',
  bank_card   VARCHAR(64) DEFAULT '' COMMENT '银行卡(脱敏)',
  apply_time  VARCHAR(32) DEFAULT '' COMMENT '申请时间',
  status      VARCHAR(16) DEFAULT '待审核' COMMENT '状态:待审核/待打款/已打款/已拒绝',
  remark      VARCHAR(255) DEFAULT '' COMMENT '处理备注'
) COMMENT '教师提现';

INSERT INTO withdrawal (id, withdraw_no, teacher, amount, amount_num, bank_card, apply_time, status, remark) VALUES
(1, 'TX202405230001', '李老师', '¥12,500.00', 12500, '招商银行 **** 6688', '2024-05-23 10:20:35', '待审核', ''),
(2, 'TX202405230002', '王老师', '¥8,600.00', 8600, '工商银行 **** 1234', '2024-05-23 09:45:12', '待审核', ''),
(3, 'TX202405220005', '陈老师', '¥15,800.00', 15800, '建设银行 **** 5566', '2024-05-22 16:30:48', '待打款', ''),
(4, 'TX202405220003', '张老师', '¥6,200.00', 6200, '农业银行 **** 8899', '2024-05-22 11:15:20', '已打款', ''),
(5, 'TX202405210004', '刘老师', '¥4,500.00', 4500, '交通银行 **** 3377', '2024-05-21 14:52:06', '已打款', ''),
(6, 'TX202405200002', '黄老师', '¥1,200.00', 1200, '中国银行 **** 2211', '2024-05-20 09:08:33', '已拒绝', '');

DROP TABLE IF EXISTS bill;
CREATE TABLE bill (
  id       BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '流水ID',
  bill_no  VARCHAR(64) NOT NULL UNIQUE COMMENT '流水编号',
  order_no VARCHAR(64) DEFAULT '' COMMENT '关联单号',
  amount   VARCHAR(32) DEFAULT '' COMMENT '金额(带正负号)',
  type     VARCHAR(32) DEFAULT '' COMMENT '交易类型:课程收入/平台服务费/教师提现/订单退款',
  time     VARCHAR(32) DEFAULT '' COMMENT '交易时间'
) COMMENT '交易流水';

INSERT INTO bill (id, bill_no, order_no, amount, type, time) VALUES
(1, 'LS202405230012', 'DD202405230004', '+¥180.00', '课程收入', '2024-05-23 14:16:08'),
(2, 'LS202405230011', 'DD202405230003', '+¥100.00', '课程收入', '2024-05-23 14:21:33'),
(3, 'LS202405230010', 'DD202405230002', '+¥120.00', '课程收入', '2024-05-23 14:26:02'),
(4, 'LS202405230009', 'TX202405220003', '-¥6,200.00', '教师提现', '2024-05-23 10:05:44'),
(5, 'LS202405220028', 'DD202405220089', '+¥240.00', '课程收入', '2024-05-22 10:36:20'),
(6, 'LS202405220026', 'TK202405190004', '-¥360.00', '订单退款', '2024-05-22 09:40:15'),
(7, 'LS202405210019', 'DD202405210063', '+¥100.00', '课程收入', '2024-05-21 15:49:14'),
(8, 'LS202405210018', 'TX202405210004', '-¥4,500.00', '教师提现', '2024-05-21 15:10:02'),
(9, 'LS202405210015', 'DD202405210058', '+¥36.00', '平台服务费', '2024-05-21 12:22:40'),
(10, 'LS202405200008', 'TK202405210002', '-¥100.00', '订单退款', '2024-05-20 18:33:51');

-- ============================================================
-- 内容管理：公告 / 轮播图 / 推荐位
-- ============================================================
DROP TABLE IF EXISTS notice;
CREATE TABLE notice (
  id           BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '公告ID',
  title        VARCHAR(128) DEFAULT '' COMMENT '标题',
  type         VARCHAR(32)  DEFAULT '平台公告' COMMENT '类型:平台公告/活动通知/系统消息',
  is_top       TINYINT(1)   DEFAULT 0 COMMENT '是否置顶',
  content      VARCHAR(2000) DEFAULT '' COMMENT '公告内容',
  publisher    VARCHAR(64)  DEFAULT '' COMMENT '发布人',
  publish_time VARCHAR(32)  DEFAULT '' COMMENT '发布时间',
  status       VARCHAR(16)  DEFAULT '草稿' COMMENT '状态:已发布/草稿'
) COMMENT '公告';

INSERT INTO notice (id, title, type, is_top, content, publisher, publish_time, status) VALUES
(1, '关于平台服务费调整的通知', '平台公告', 1, '为了持续提升平台服务质量，自2024年6月1日起，平台服务费率由18%调整为20%，感谢广大用户的理解与支持。', '管理员', '2024-05-20 10:00:00', '已发布'),
(2, '五一劳动节放假通知', '平台公告', 1, '五一劳动节期间（5月1日-5月5日），平台客服服务时间调整为 9:00-18:00，祝大家节日快乐。', '管理员', '2024-04-28 09:30:00', '已发布'),
(3, '平台新增AI智能推荐功能上线', '系统消息', 0, '平台已上线AI智能推荐功能，将根据学生年级、科目和学习情况智能推荐合适的教师。', '管理员', '2024-05-21 15:20:00', '已发布'),
(4, '教师端新增直播授课功能', '系统消息', 0, '教师端小程序新增直播授课功能，支持视频直播、白板、文件共享，欢迎教师体验使用。', '管理员', '2024-05-19 14:00:00', '已发布'),
(5, '关于加强教师资质审核的公告', '平台公告', 0, '为保障教学质量，平台将进一步加强教师资质审核，新入驻教师须提供完整的学历证明与教学资质材料。', '管理员', '2024-05-18 11:10:00', '已发布'),
(6, '暑期课程优惠活动预告', '活动通知', 0, '暑期将至，平台将于6月10日开启暑期课程优惠活动，多门精品课程限时折扣，敬请期待。', '运营专员', '2024-05-23 09:00:00', '草稿');

DROP TABLE IF EXISTS banner;
CREATE TABLE banner (
  id         BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '轮播图ID',
  title      VARCHAR(128) DEFAULT '' COMMENT '标题',
  image      VARCHAR(255) DEFAULT '' COMMENT '图片',
  link_type  VARCHAR(32)  DEFAULT '' COMMENT '跳转类型:活动页面/教师列表/课程详情',
  link       VARCHAR(255) DEFAULT '' COMMENT '跳转链接',
  sort       INT          DEFAULT 0 COMMENT '排序',
  status     VARCHAR(16)  DEFAULT '已上线' COMMENT '状态:已上线/已下线',
  start_time VARCHAR(32)  DEFAULT '' COMMENT '开始时间',
  end_time   VARCHAR(32)  DEFAULT '' COMMENT '结束时间'
) COMMENT '轮播图';

INSERT INTO banner (id, title, image, link_type, link, sort, status, start_time, end_time) VALUES
(1, '暑期精品课程专场', '暑期课程Banner.jpg', '活动页面', '/pages/activity/summer', 1, '已上线', '2024-05-15', '2024-06-30'),
(2, '金牌教师推荐', '金牌教师Banner.jpg', '教师列表', '/pages/teacher/list?tag=gold', 2, '已上线', '2024-05-01', '2024-08-31'),
(3, '新人专享优惠券', '新人优惠Banner.jpg', '活动页面', '/pages/activity/newuser', 3, '已上线', '2024-01-01', '2024-12-31'),
(4, '物理竞赛冲刺营', '竞赛冲刺Banner.jpg', '课程详情', '/pages/course/detail?id=4', 4, '已下线', '2024-03-01', '2024-05-10');

DROP TABLE IF EXISTS recommend_teacher;
CREATE TABLE recommend_teacher (
  id          BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
  name        VARCHAR(64)  DEFAULT '' COMMENT '教师姓名',
  subjects    VARCHAR(128) DEFAULT '' COMMENT '教授科目',
  rating      DECIMAL(3,1) DEFAULT 0 COMMENT '评分',
  order_count INT          DEFAULT 0 COMMENT '订单数量',
  sort        INT          DEFAULT 0 COMMENT '排序',
  status      VARCHAR(16)  DEFAULT '推荐中' COMMENT '状态:推荐中/已暂停'
) COMMENT '推荐教师';

INSERT INTO recommend_teacher (id, name, subjects, rating, order_count, sort, status) VALUES
(1, '李老师', '高中数学、竞赛数学', 4.9, 356, 1, '推荐中'),
(2, '陈老师', '高中物理、物理竞赛', 4.9, 198, 2, '推荐中'),
(3, '王老师', '初中英语、口语提升', 4.8, 289, 3, '推荐中'),
(4, '张老师', '小学数学、思维训练', 4.7, 215, 4, '已暂停');

DROP TABLE IF EXISTS recommend_course;
CREATE TABLE recommend_course (
  id       BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
  name     VARCHAR(128) DEFAULT '' COMMENT '课程名称',
  teacher  VARCHAR(64)  DEFAULT '' COMMENT '教师',
  price    VARCHAR(32)  DEFAULT '' COMMENT '价格(展示)',
  students INT          DEFAULT 0 COMMENT '购买人数',
  sort     INT          DEFAULT 0 COMMENT '排序',
  status   VARCHAR(16)  DEFAULT '推荐中' COMMENT '状态:推荐中/已暂停'
) COMMENT '热门课程推荐';

INSERT INTO recommend_course (id, name, teacher, price, students, sort, status) VALUES
(1, '高中数学一对一辅导', '李老师', '¥150/小时', 1568, 1, '推荐中'),
(2, '初中英语提升班', '王老师', '¥120/小时', 1246, 2, '推荐中'),
(3, '小学数学思维训练', '张老师', '¥100/小时', 968, 3, '推荐中'),
(4, '高中物理竞赛辅导', '陈老师', '¥180/小时', 856, 4, '已暂停');

DROP TABLE IF EXISTS recommend_content;
CREATE TABLE recommend_content (
  id         BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
  title      VARCHAR(128) DEFAULT '' COMMENT '内容标题',
  type       VARCHAR(32)  DEFAULT '' COMMENT '内容类型:学习攻略/家庭教育',
  view_count INT          DEFAULT 0 COMMENT '浏览量',
  sort       INT          DEFAULT 0 COMMENT '排序',
  status     VARCHAR(16)  DEFAULT '推荐中' COMMENT '状态:推荐中/已暂停'
) COMMENT '精选内容推荐';

INSERT INTO recommend_content (id, title, type, view_count, sort, status) VALUES
(1, '高考数学冲刺备考攻略', '学习攻略', 12856, 1, '推荐中'),
(2, '如何帮助孩子培养学习习惯', '家庭教育', 9642, 2, '推荐中'),
(3, '中考英语高频考点汇总', '学习攻略', 8321, 3, '已暂停');

-- ============================================================
-- 统计快照（数据概览/财务统计的聚合数据，与前端 mock 一致）
-- ============================================================
DROP TABLE IF EXISTS stat_snapshot;
CREATE TABLE stat_snapshot (
  data_key  VARCHAR(64) PRIMARY KEY COMMENT '数据键',
  data_json JSON COMMENT '数据内容'
) COMMENT '统计快照';

INSERT INTO stat_snapshot (data_key, data_json) VALUES
('dashboard_stat_cards', '[
  {"title":"学生总数","value":"12,586","sub":"今日新增 128","rate":"8.2%","up":true,"icon":"User","color":"#3b6ef5","bg":"#e8f0fe"},
  {"title":"家长总数","value":"8,942","sub":"今日新增 96","rate":"6.5%","up":true,"icon":"Avatar","color":"#f59a23","bg":"#fef3e6"},
  {"title":"教师总数","value":"3,856","sub":"今日新增 48","rate":"5.3%","up":true,"icon":"Reading","color":"#8b5cf6","bg":"#f1ebfe"},
  {"title":"课程总数","value":"6,892","sub":"今日新增 72","rate":"9.1%","up":true,"icon":"Notebook","color":"#16b777","bg":"#e6f8f0"},
  {"title":"订单总数","value":"28,594","sub":"今日新增 362","rate":"12.6%","up":true,"icon":"Tickets","color":"#3b6ef5","bg":"#e8f0fe"},
  {"title":"今日交易额","value":"¥128,560","sub":"昨日 ¥98,750","rate":"30.1%","up":true,"icon":"Money","color":"#f59a23","bg":"#fef3e6"}
]'),
('dashboard_trade_trend', '{"dates":["05-16","05-17","05-18","05-19","05-20","05-21","05-22","05-23"],"values":[65000,59000,82000,98000,121000,135000,108000,128560]}'),
('dashboard_trade_trend_today', '{"dates":["00:00","02:00","04:00","06:00","08:00","10:00","12:00","14:00","16:00","18:00","20:00","22:00"],"values":[3200,8600,12400,15800,24600,38200,52400,68900,83600,99200,114800,128560]}'),
('dashboard_trade_trend_30d', '{"dates":["04-24","04-25","04-26","04-27","04-28","04-29","04-30","05-01","05-02","05-03","05-04","05-05","05-06","05-07","05-08","05-09","05-10","05-11","05-12","05-13","05-14","05-15","05-16","05-17","05-18","05-19","05-20","05-21","05-22","05-23"],"values":[52000,48600,55400,61200,58300,64800,70100,66500,72300,78900,74200,69800,76400,82600,88100,84300,91500,86200,93400,99800,96300,88700,65000,59000,82000,98000,121000,135000,108000,128560]}'),
('dashboard_order_status', '[
  {"name":"待支付","value":1486,"percent":"5.2%","color":"#4053a3"},
  {"name":"待确认","value":2801,"percent":"9.8%","color":"#f59a23"},
  {"name":"进行中","value":12089,"percent":"42.3%","color":"#3b6ef5"},
  {"name":"已完成","value":10485,"percent":"36.7%","color":"#16b777"},
  {"name":"已取消","value":1733,"percent":"6.0%","color":"#f04c4c"}
]'),
('dashboard_user_growth', '{"dates":["05-16","05-17","05-18","05-19","05-20","05-21","05-22","05-23"],"student":[420,480,520,560,600,650,720,780],"parent":[60,85,100,120,135,150,170,190],"teacher":[300,330,350,380,400,430,460,500]}'),
('dashboard_hot_courses', '[
  {"rank":1,"name":"高中数学一对一辅导","price":"¥150/小时","count":1568},
  {"rank":2,"name":"初中英语提升班","price":"¥120/小时","count":1246},
  {"rank":3,"name":"小学数学思维训练","price":"¥100/小时","count":968},
  {"rank":4,"name":"高中物理竞赛辅导","price":"¥180/小时","count":856},
  {"rank":5,"name":"初中语文阅读写作","price":"¥110/小时","count":789}
]'),
('dashboard_todo_items', '[
  {"label":"教师认证审核","icon":"UserFilled","count":23},
  {"label":"课程审核","icon":"Notebook","count":15},
  {"label":"退款申请","icon":"RefreshLeft","count":8},
  {"label":"投诉处理","icon":"Warning","count":5},
  {"label":"提现审核","icon":"Wallet","count":12}
]'),
('dashboard_platform_stats', '[
  {"label":"今日活跃用户","icon":"User","value":"8,956"},
  {"label":"今日访问量","icon":"View","value":"32,856"},
  {"label":"累计访问量","icon":"DataLine","value":"1,256,856"},
  {"label":"系统运行天数","icon":"Timer","value":"328天"}
]'),
('finance_income_cards', '[
  {"title":"平台收入","value":"¥1,285,600","sub":"本月 ¥285,600","rate":"12.5%","up":true,"icon":"Money","color":"#3b6ef5","bg":"#e8f0fe"},
  {"title":"教师收入","value":"¥1,028,480","sub":"本月 ¥228,480","rate":"11.8%","up":true,"icon":"Wallet","color":"#16b777","bg":"#e6f8f0"},
  {"title":"平台服务费","value":"¥257,120","sub":"本月 ¥57,120","rate":"15.2%","up":true,"icon":"Coin","color":"#f59a23","bg":"#fef3e6"},
  {"title":"订单总金额","value":"¥1,542,720","sub":"本月 ¥342,720","rate":"13.6%","up":true,"icon":"Tickets","color":"#8b5cf6","bg":"#f1ebfe"}
]'),
('finance_income_trend', '{"months":["2023-12","2024-01","2024-02","2024-03","2024-04","2024-05"],"platform":[156000,172000,148000,198000,236000,285600],"teacher":[124800,137600,118400,158400,188800,228480]}'),
('finance_income_source', '[
  {"name":"一对一辅导","value":685600,"color":"#3b6ef5"},
  {"name":"班课课程","value":342100,"color":"#16b777"},
  {"name":"竞赛辅导","value":156300,"color":"#f59a23"},
  {"name":"兴趣课程","value":101600,"color":"#8b5cf6"}
]');

-- ============================================================
-- 小程序端：用户 / 身份绑定 / 收藏 / 消息 / 错题本 / 练习记录
-- 种子数据与 tutorlink-miniapp 页面 mock 保持一致
-- ============================================================
DROP TABLE IF EXISTS wx_user;
CREATE TABLE wx_user (
  id          BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
  openid      VARCHAR(64)  NOT NULL UNIQUE COMMENT '微信openid(mock)',
  nickname    VARCHAR(64)  DEFAULT '' COMMENT '昵称',
  avatar      VARCHAR(255) DEFAULT '' COMMENT '头像',
  phone       VARCHAR(32)  DEFAULT '' COMMENT '手机号(脱敏)',
  role        VARCHAR(16)  DEFAULT '' COMMENT '当前身份:parent/teacher/student',
  create_time VARCHAR(32)  DEFAULT '' COMMENT '注册时间'
) COMMENT '小程序用户';

-- 演示账号：已绑定家长/学生/教师三种身份
INSERT INTO wx_user (id, openid, nickname, avatar, phone, role, create_time) VALUES
(1, 'mock-openid-demo', '张爸爸', '', '138****1111', 'parent', '2024-01-15 10:30:22');

DROP TABLE IF EXISTS wx_user_identity;
CREATE TABLE wx_user_identity (
  id                 BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '绑定ID',
  user_id            BIGINT      NOT NULL COMMENT '小程序用户ID',
  role               VARCHAR(16) NOT NULL COMMENT '身份:parent/teacher/student',
  ref_id             BIGINT      DEFAULT NULL COMMENT '关联业务主键:parent.id/teacher.id/student.id',
  children           JSON COMMENT '家长身份的孩子列表[{studentId,name,grade}]',
  current_student_id BIGINT      DEFAULT NULL COMMENT '家长当前选中孩子student.id',
  create_time        VARCHAR(32) DEFAULT '' COMMENT '开通时间'
) COMMENT '小程序用户身份绑定';

INSERT INTO wx_user_identity (id, user_id, role, ref_id, children, current_student_id, create_time) VALUES
(1, 1, 'parent', 1, '[{"studentId":1,"name":"张小明","grade":"初中二年级"},{"studentId":9,"name":"李小美","grade":"小学五年级"}]', 1, '2024-01-15 10:30:22'),
(2, 1, 'student', 1, NULL, NULL, '2024-01-15 10:30:22'),
(3, 1, 'teacher', 1, NULL, NULL, '2024-01-15 10:30:22');

DROP TABLE IF EXISTS favorite;
CREATE TABLE favorite (
  id          BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '收藏ID',
  parent_id   BIGINT       NOT NULL COMMENT '家长parent.id',
  teacher_id  BIGINT       DEFAULT NULL COMMENT '教师teacher.id',
  name        VARCHAR(64)  DEFAULT '' COMMENT '教师姓名',
  school      VARCHAR(128) DEFAULT '' COMMENT '毕业院校',
  subject     VARCHAR(32)  DEFAULT '' COMMENT '科目',
  rate        DECIMAL(3,1) DEFAULT 0 COMMENT '综合评分',
  rate2       DECIMAL(3,1) DEFAULT 0 COMMENT '近期评分',
  exp         INT          DEFAULT 0 COMMENT '教龄(年)',
  students    INT          DEFAULT 0 COMMENT '学生数',
  price       INT          DEFAULT 0 COMMENT '课时价(元/小时)',
  create_time VARCHAR(32)  DEFAULT '' COMMENT '收藏时间'
) COMMENT '家长收藏的老师';

INSERT INTO favorite (id, parent_id, teacher_id, name, school, subject, rate, rate2, exp, students, price, create_time) VALUES
(1, 1, 1, '李老师', '清华大学', '数学', 4.9, 4.9, 5, 156, 150, '2024-05-10 10:20:00'),
(2, 1, 2, '王老师', '北京大学', '物理', 5.0, 4.0, 6, 208, 160, '2024-05-08 15:40:00'),
(3, 1, 3, '张老师', '北京师范大学', '英语', 4.8, 4.9, 4, 122, 140, '2024-05-05 09:10:00');

DROP TABLE IF EXISTS message;
CREATE TABLE message (
  id      BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '消息ID',
  role    VARCHAR(16)  NOT NULL COMMENT '接收身份:parent/teacher/student',
  ref_id  BIGINT       NOT NULL COMMENT '接收方业务主键:parent.id/teacher.id/student.id',
  type    VARCHAR(16)  DEFAULT '系统' COMMENT '分类:系统/订单/课程/互动',
  icon    VARCHAR(32)  DEFAULT 'horn' COMMENT '展示图标(tl-icon名称)',
  title   VARCHAR(64)  DEFAULT '' COMMENT '标题',
  content VARCHAR(255) DEFAULT '' COMMENT '内容',
  time    VARCHAR(32)  DEFAULT '' COMMENT '展示时间',
  is_read TINYINT(1)   DEFAULT 0 COMMENT '是否已读'
) COMMENT '站内消息(三端通用)';

-- 家长端消息：前5条为页面可见列表，后2条仅参与角标统计(系统2/订单1/课程3/互动1)
INSERT INTO message (id, role, ref_id, type, icon, title, content, time, is_read) VALUES
(1, 'parent', 1, '课程', 'book', '课程提醒', '距开课还有30分钟，请提醒孩子准备上课', '18:30', 0),
(2, 'parent', 1, '课程', 'list', '作业提醒', '李老师布置了新的作业', '昨天', 0),
(3, 'parent', 1, '系统', 'horn', '系统通知', '您的订单已支付成功', '05-20', 0),
(4, 'parent', 1, '互动', 'chat', '互动消息', '李老师回复了您的问题', '05-18', 0),
(5, 'parent', 1, '系统', 'gift', '优惠活动', '限时优惠活动开始啦', '05-16', 0),
(6, 'parent', 1, '课程', 'book', '课程提醒', '明天 19:00 数学课请准时参加', '05-15', 0),
(7, 'parent', 1, '订单', 'list', '订单消息', '您有一笔订单待支付，请尽快完成支付', '05-14', 0),
(8, 'student', 1, '课程', 'book', '课程提醒', '明天 19:00 数学课请准时参加', '05-15', 0),
(9, 'student', 1, '系统', 'gift', '优惠活动', '暑期课程限时优惠开始啦', '05-16', 0),
(10, 'student', 1, '互动', 'chat', '互动消息', '王老师回复了您的提问', '05-18', 0),
(11, 'student', 1, '系统', 'horn', '系统通知', '您的课程预约已确认', '05-20', 0),
(12, 'student', 1, '课程', 'edit', '作业提醒', '王老师布置了新的课后作业', '昨天', 0),
(13, 'student', 1, '课程', 'book', '课程提醒', '您的数学课将于今天14:00开始', '13:30', 0),
(14, 'teacher', 1, '订单', 'list', '订单通知', '有新的课程预约，请及时处理', '10:30', 0),
(15, 'teacher', 1, '课程', 'book', '课程预约', '张小明预约了您的课程', '昨天', 0),
(16, 'teacher', 1, '互动', 'star', '学生评价', '张小明对您的课程进行了评价', '05-22', 0),
(17, 'teacher', 1, '系统', 'horn', '系统通知', '平台规则更新提醒', '05-20', 0),
(18, 'teacher', 1, '系统', 'gift', '活动通知', '教师节活动即将开始', '05-18', 0),
(19, 'teacher', 1, '学生', 'users', '学生动态', '张小明提交了课后作业', '05-23', 0);

DROP TABLE IF EXISTS mistake;
CREATE TABLE mistake (
  id         BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '错题ID',
  student_id BIGINT        NOT NULL COMMENT '学生student.id',
  subject    VARCHAR(32)   DEFAULT '' COMMENT '科目',
  question   VARCHAR(500)  DEFAULT '' COMMENT '题目',
  options    JSON COMMENT '选项[{key,text,right,wrong}]',
  date       VARCHAR(32)   DEFAULT '' COMMENT '收录日期',
  analysis   VARCHAR(1000) DEFAULT '' COMMENT '解析'
) COMMENT '学生错题本';

INSERT INTO mistake (id, student_id, subject, question, options, date, analysis) VALUES
(1, 1, '数学', '已知函数 f(x) = x² - 2x + 3，则 f(x) 的最小值为（ ）',
 '[{"key":"A","text":"1","wrong":true},{"key":"B","text":"2","right":true},{"key":"C","text":"3"},{"key":"D","text":"4"}]',
 '2024.05.20', '配方得 f(x)=(x-1)²+2，当 x=1 时取最小值 2。'),
(2, 1, '物理', '一物体做匀加速直线运动，初速度为 2m/s，加速度为 1m/s²，3s 末的速度为（ ）',
 '[{"key":"A","text":"3m/s"},{"key":"B","text":"4m/s","wrong":true},{"key":"C","text":"5m/s","right":true},{"key":"D","text":"6m/s"}]',
 '2024.05.18', '由 v = v0 + at = 2 + 1 x 3 = 5m/s。');

DROP TABLE IF EXISTS practice_record;
CREATE TABLE practice_record (
  id             BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
  student_id     BIGINT      NOT NULL COMMENT '学生student.id',
  name           VARCHAR(64) DEFAULT '' COMMENT '练习名称',
  subject        VARCHAR(32) DEFAULT '' COMMENT '科目',
  question_count INT         DEFAULT 0 COMMENT '题目数',
  correct_count  INT         DEFAULT 0 COMMENT '正确数',
  duration       VARCHAR(32) DEFAULT '' COMMENT '用时',
  practice_time  VARCHAR(32) DEFAULT '' COMMENT '练习时间'
) COMMENT '学生练习记录';

INSERT INTO practice_record (id, student_id, name, subject, question_count, correct_count, duration, practice_time) VALUES
(1, 1, '每日一练', '数学', 10, 8, '12分钟', '2024-05-20 19:30:00'),
(2, 1, '高频考点专练', '数学', 20, 16, '35分钟', '2024-05-18 20:10:00');

DROP TABLE IF EXISTS question;
CREATE TABLE question (
  id       BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '题目ID',
  subject  VARCHAR(32)   DEFAULT '' COMMENT '科目',
  topic    VARCHAR(64)   DEFAULT '' COMMENT '知识点',
  stem     VARCHAR(500)  DEFAULT '' COMMENT '题干',
  options  JSON COMMENT '选项[{key,text}]',
  answer   VARCHAR(8)    DEFAULT '' COMMENT '正确选项key',
  analysis VARCHAR(1000) DEFAULT '' COMMENT '解析'
) COMMENT '练习题库';

INSERT INTO question (id, subject, topic, stem, options, answer, analysis) VALUES
(1, '数学', '二次函数', '已知函数 f(x) = x² - 4x + 5，则 f(x) 的最小值为（ ）',
 '[{"key":"A","text":"0"},{"key":"B","text":"1"},{"key":"C","text":"2"},{"key":"D","text":"5"}]',
 'B', '配方得 f(x)=(x-2)²+1，当 x=2 时取最小值 1。'),
(2, '数学', '不等式', '不等式 2x - 6 > 0 的解集为（ ）',
 '[{"key":"A","text":"x > 3"},{"key":"B","text":"x < 3"},{"key":"C","text":"x > -3"},{"key":"D","text":"x < -3"}]',
 'A', '移项得 2x > 6，两边除以 2 得 x > 3。'),
(3, '数学', '数列', '等差数列 3, 7, 11, … 的第 10 项为（ ）',
 '[{"key":"A","text":"35"},{"key":"B","text":"37"},{"key":"C","text":"39"},{"key":"D","text":"41"}]',
 'C', '首项 3，公差 4，a10 = 3 + 9×4 = 39。'),
(4, '数学', '概率', '抛掷一枚均匀硬币两次，两次都是正面的概率为（ ）',
 '[{"key":"A","text":"1/2"},{"key":"B","text":"1/3"},{"key":"C","text":"1/4"},{"key":"D","text":"1/8"}]',
 'C', '两次独立事件，概率为 1/2 × 1/2 = 1/4。'),
(5, '数学', '对数', '若 log₂x = 3，则 x =（ ）',
 '[{"key":"A","text":"6"},{"key":"B","text":"8"},{"key":"C","text":"9"},{"key":"D","text":"27"}]',
 'B', '由对数定义 x = 2³ = 8。'),
(6, '英语', '词汇', 'I have _____ apple and _____ banana.（ ）',
 '[{"key":"A","text":"a, a"},{"key":"B","text":"an, a"},{"key":"C","text":"a, an"},{"key":"D","text":"an, an"}]',
 'B', 'apple 以元音开头用 an，banana 以辅音开头用 a。'),
(7, '英语', '时态', 'She _____ to school by bus every day.（ ）',
 '[{"key":"A","text":"go"},{"key":"B","text":"goes"},{"key":"C","text":"going"},{"key":"D","text":"went"}]',
 'B', '一般现在时主语第三人称单数，动词用 goes。'),
(8, '英语', '比较级', 'This book is _____ than that one.（ ）',
 '[{"key":"A","text":"interesting"},{"key":"B","text":"more interesting"},{"key":"C","text":"most interesting"},{"key":"D","text":"the most interesting"}]',
 'B', 'than 表比较，多音节形容词比较级用 more + 原级。'),
(9, '物理', '运动学', '物体做匀速直线运动，速度 5m/s，则 4s 内位移为（ ）',
 '[{"key":"A","text":"10m"},{"key":"B","text":"15m"},{"key":"C","text":"20m"},{"key":"D","text":"25m"}]',
 'C', '匀速直线运动 s = vt = 5 × 4 = 20m。'),
(10, '物理', '力学', '质量 2kg 的物体受 10N 水平拉力，地面光滑，则加速度为（ ）',
 '[{"key":"A","text":"2m/s²"},{"key":"B","text":"5m/s²"},{"key":"C","text":"10m/s²"},{"key":"D","text":"20m/s²"}]',
 'B', '由牛顿第二定律 a = F/m = 10/2 = 5m/s²。'),
(11, '物理', '电学', '电阻 10Ω 的导体两端电压为 5V，则通过的电流为（ ）',
 '[{"key":"A","text":"0.5A"},{"key":"B","text":"1A"},{"key":"C","text":"2A"},{"key":"D","text":"50A"}]',
 'A', '由欧姆定律 I = U/R = 5/10 = 0.5A。'),
(12, '化学', '化学式', '水的化学式是（ ）',
 '[{"key":"A","text":"H₂O"},{"key":"B","text":"CO₂"},{"key":"C","text":"O₂"},{"key":"D","text":"H₂O₂"}]',
 'A', '水由两个氢原子和一个氧原子构成，化学式 H₂O。'),
(13, '化学', '酸碱', '下列物质中属于酸的是（ ）',
 '[{"key":"A","text":"NaOH"},{"key":"B","text":"NaCl"},{"key":"C","text":"H₂SO₄"},{"key":"D","text":"CaO"}]',
 'C', 'H₂SO₄（硫酸）电离时阳离子全部是氢离子，属于酸。');

-- 题库扩充：数学/语文/英语/物理/化学 共 17 题（id 14-30）
INSERT INTO question (id, subject, topic, stem, options, answer, analysis) VALUES
(14, '数学', '集合', '已知集合 A = {1, 2, 3}，B = {2, 3, 4}，则 A ∩ B =（ ）',
 '[{"key":"A","text":"{1, 2, 3, 4}"},{"key":"B","text":"{2, 3}"},{"key":"C","text":"{1, 4}"},{"key":"D","text":"{1}"}]',
 'B', '交集取两集合的公共元素，公共元素为 2 和 3。'),
(15, '数学', '三角函数', 'sin30° 的值为（ ）',
 '[{"key":"A","text":"1/2"},{"key":"B","text":"√2/2"},{"key":"C","text":"√3/2"},{"key":"D","text":"1"}]',
 'A', '特殊角三角函数值：sin30° = 1/2。'),
(16, '数学', '指数运算', '若 2ˣ = 16，则 x =（ ）',
 '[{"key":"A","text":"2"},{"key":"B","text":"3"},{"key":"C","text":"4"},{"key":"D","text":"8"}]',
 'C', '16 = 2⁴，同底数指数相等，故 x = 4。'),
(17, '数学', '平面向量', '向量 a = (1, 2)，b = (3, -1)，则 a · b =（ ）',
 '[{"key":"A","text":"1"},{"key":"B","text":"2"},{"key":"C","text":"5"},{"key":"D","text":"-1"}]',
 'A', '数量积 a·b = 1×3 + 2×(-1) = 3 - 2 = 1。'),
(18, '语文', '成语运用', '下列句子中成语使用正确的一项是（ ）',
 '[{"key":"A","text":"他做事一向未雨绸缪，从不打无准备之仗"},{"key":"B","text":"这道题很简单，大家都守株待兔地等着答案"},{"key":"C","text":"他俩关系很好，总是互相尔虞我诈"},{"key":"D","text":"运动会上同学们趋之若鹜地报名参赛"}]',
 'A', '未雨绸缪指事先做好准备，符合语境；B 守株待兔、C 尔虞我诈、D 趋之若鹜均含贬义或语义不符。'),
(19, '语文', '文学常识', '《静夜思》的作者是（ ）',
 '[{"key":"A","text":"杜甫"},{"key":"B","text":"李白"},{"key":"C","text":"白居易"},{"key":"D","text":"王维"}]',
 'B', '《静夜思》是唐代诗人李白的代表作之一。'),
(20, '语文', '病句辨析', '下列句子没有语病的一项是（ ）',
 '[{"key":"A","text":"通过这次活动，使我受到了深刻教育"},{"key":"B","text":"他的写作水平明显改进了"},{"key":"C","text":"我们要养成爱读书的习惯"},{"key":"D","text":"能否取得好成绩，关键在于努力"}]',
 'C', 'A 缺主语；B 搭配不当，应为提高；D 两面对一面；C 表达完整无误。'),
(21, '英语', '介词', 'The book is _____ the desk.（ ）',
 '[{"key":"A","text":"on"},{"key":"B","text":"in"},{"key":"C","text":"at"},{"key":"D","text":"of"}]',
 'A', '表示在物体表面上用介词 on。'),
(22, '英语', '被动语态', 'English _____ by many people around the world.（ ）',
 '[{"key":"A","text":"speaks"},{"key":"B","text":"is spoken"},{"key":"C","text":"is speaking"},{"key":"D","text":"spoke"}]',
 'B', '主语 English 是动作承受者，用一般现在时被动语态 is spoken。'),
(23, '英语', '情态动词', 'You _____ finish your homework before watching TV.（ ）',
 '[{"key":"A","text":"can"},{"key":"B","text":"may"},{"key":"C","text":"must"},{"key":"D","text":"could"}]',
 'C', '表示必须、义务用情态动词 must。'),
(24, '英语', '宾语从句', 'I don''t know _____ he will come tomorrow.（ ）',
 '[{"key":"A","text":"that"},{"key":"B","text":"whether"},{"key":"C","text":"what"},{"key":"D","text":"which"}]',
 'B', '表示是否，宾语从句用 whether 引导。'),
(25, '物理', '功率', '功率 100W 的电器工作 10s，消耗的电能为（ ）',
 '[{"key":"A","text":"10J"},{"key":"B","text":"100J"},{"key":"C","text":"1000J"},{"key":"D","text":"10000J"}]',
 'C', 'W = Pt = 100 × 10 = 1000J。'),
(26, '物理', '压强', '重 100N 的物体放在 0.5m² 的水平面上，对地面的压强为（ ）',
 '[{"key":"A","text":"50Pa"},{"key":"B","text":"100Pa"},{"key":"C","text":"200Pa"},{"key":"D","text":"500Pa"}]',
 'C', 'p = F/S = 100 / 0.5 = 200Pa。'),
(27, '物理', '光学', '光在真空中的传播速度约为（ ）',
 '[{"key":"A","text":"3×10⁶m/s"},{"key":"B","text":"3×10⁸m/s"},{"key":"C","text":"3×10⁵km/h"},{"key":"D","text":"340m/s"}]',
 'B', '光在真空中的传播速度约为 3×10⁸m/s，340m/s 是声速。'),
(28, '化学', '质量守恒', '化学反应前后，一定不变的是（ ）',
 '[{"key":"A","text":"分子种类"},{"key":"B","text":"物质种类"},{"key":"C","text":"原子种类和数目"},{"key":"D","text":"分子数目"}]',
 'C', '质量守恒定律：反应前后原子的种类和数目都不改变。'),
(29, '化学', '金属活动性', '下列金属中活动性最强的是（ ）',
 '[{"key":"A","text":"铜"},{"key":"B","text":"铁"},{"key":"C","text":"铝"},{"key":"D","text":"钾"}]',
 'D', '金属活动性顺序：钾 > 铝 > 铁 > 铜。'),
(30, '化学', '溶液', '将 20g 食盐完全溶解于 80g 水中，所得溶液的溶质质量分数为（ ）',
 '[{"key":"A","text":"20%"},{"key":"B","text":"25%"},{"key":"C","text":"40%"},{"key":"D","text":"80%"}]',
 'A', '溶质质量分数 = 20 / (20 + 80) × 100% = 20%。');
