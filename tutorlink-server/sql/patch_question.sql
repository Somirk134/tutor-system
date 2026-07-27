-- 补丁：练习题库表（已初始化过的库执行本补丁即可，新库直接跑 init.sql）
USE tutorlink;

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
