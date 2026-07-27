package com.tutorlink.controller.mini;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tutorlink.common.BizException;
import com.tutorlink.common.Result;
import com.tutorlink.entity.Course;
import com.tutorlink.entity.Homework;
import com.tutorlink.entity.Lesson;
import com.tutorlink.entity.Message;
import com.tutorlink.entity.Mistake;
import com.tutorlink.entity.OrderInfo;
import com.tutorlink.entity.Parent;
import com.tutorlink.entity.PracticeRecord;
import com.tutorlink.entity.Question;
import com.tutorlink.entity.Schedule;
import com.tutorlink.entity.Student;
import com.tutorlink.entity.Teacher;
import com.tutorlink.entity.WxUserIdentity;
import com.tutorlink.mapper.CourseMapper;
import com.tutorlink.mapper.HomeworkMapper;
import com.tutorlink.mapper.LessonMapper;
import com.tutorlink.mapper.MessageMapper;
import com.tutorlink.mapper.MistakeMapper;
import com.tutorlink.mapper.OrderInfoMapper;
import com.tutorlink.mapper.ParentMapper;
import com.tutorlink.mapper.PracticeRecordMapper;
import com.tutorlink.mapper.QuestionMapper;
import com.tutorlink.mapper.ScheduleMapper;
import com.tutorlink.mapper.StudentMapper;
import com.tutorlink.mapper.TeacherMapper;
import com.tutorlink.mapper.WxUserIdentityMapper;
import com.tutorlink.service.MiniIdentityService;
import jakarta.annotation.Resource;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 小程序端 学生身份接口：首页/找老师/课程/课堂空间/作业/错题本/学习中心/消息
 */
@RestController
@RequestMapping("/mini/student")
public class MiniStudentController {

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /** 预约可选时段模板（每段 1 课时） */
    private static final List<String> SLOT_TIMES = List.of(
            "09:00-10:00", "10:00-11:00", "14:00-15:00", "15:00-16:00",
            "16:00-17:00", "19:00-20:00", "20:00-21:00");

    @Resource
    private MiniIdentityService identityService;
    @Resource
    private StudentMapper studentMapper;
    @Resource
    private TeacherMapper teacherMapper;
    @Resource
    private CourseMapper courseMapper;
    @Resource
    private LessonMapper lessonMapper;
    @Resource
    private HomeworkMapper homeworkMapper;
    @Resource
    private MistakeMapper mistakeMapper;
    @Resource
    private MessageMapper messageMapper;
    @Resource
    private OrderInfoMapper orderInfoMapper;
    @Resource
    private ScheduleMapper scheduleMapper;
    @Resource
    private ParentMapper parentMapper;
    @Resource
    private WxUserIdentityMapper wxUserIdentityMapper;
    @Resource
    private QuestionMapper questionMapper;
    @Resource
    private PracticeRecordMapper practiceRecordMapper;

    // ==================== 首页 ====================

    /** 学生首页：进行中的课程卡片 + 推荐课程 */
    @GetMapping("/home")
    public Result<Map<String, Object>> home() {
        Student student = currentStudent();
        Map<String, Object> data = new LinkedHashMap<>();

        // 进行中的课程：最近一节未完成课堂
        Lesson next = lessonMapper.selectOne(new LambdaQueryWrapper<Lesson>()
                .eq(Lesson::getStudent, student.getName())
                .in(Lesson::getFinishStatus, "未开始", "进行中")
                .orderByAsc(Lesson::getClassTime).last("LIMIT 1"));
        if (next != null) {
            Map<String, Object> ongoing = new LinkedHashMap<>();
            ongoing.put("lessonNo", next.getLessonNo());
            ongoing.put("name", next.getCourse());
            ongoing.put("teacher", next.getTeacher());
            ongoing.put("time", shortTime(next.getClassTime()) + " 上课");
            data.put("ongoing", ongoing);
        }

        // 推荐课程：已上线且报名人数最多
        List<Course> tops = courseMapper.selectList(new LambdaQueryWrapper<Course>()
                .eq(Course::getStatus, "已上线").orderByDesc(Course::getStudents).last("LIMIT 2"));
        List<Map<String, Object>> courses = new ArrayList<>();
        for (Course c : tops) {
            Teacher t = teacherMapper.selectOne(new LambdaQueryWrapper<Teacher>()
                    .eq(Teacher::getName, c.getTeacher()).last("LIMIT 1"));
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", c.getId());
            item.put("name", c.getName());
            item.put("desc", c.getTeacher() + " · " + c.getMode());
            item.put("rate", t != null ? t.getRating() : null);
            item.put("sold", c.getStudents());
            item.put("price", c.getPriceNum());
            courses.add(item);
        }
        data.put("courses", courses);
        return Result.ok(data);
    }

    // ==================== 找老师 ====================

    /** 老师列表（已认证），支持关键字搜索 */
    @GetMapping("/teachers")
    public Result<List<Map<String, Object>>> teachers(@RequestParam(required = false) String keyword) {
        List<Teacher> list = teacherMapper.selectList(new LambdaQueryWrapper<Teacher>()
                .eq(Teacher::getCertStatus, "已认证")
                .and(StringUtils.hasText(keyword), w -> w.like(Teacher::getName, keyword)
                        .or().like(Teacher::getSchool, keyword).or().like(Teacher::getSubjects, keyword))
                .orderByDesc(Teacher::getRating));
        List<Map<String, Object>> result = new ArrayList<>();
        for (Teacher t : list) {
            result.add(teacherCard(t));
        }
        return Result.ok(result);
    }

    /** 老师详情：基础信息 + 学生评价 + 在售课程（学生端不含收藏状态） */
    @GetMapping("/teachers/{id}")
    public Result<Map<String, Object>> teacherDetail(@PathVariable Long id) {
        Teacher t = teacherMapper.selectById(id);
        if (t == null) {
            throw new BizException("老师不存在");
        }
        Map<String, Object> data = teacherCard(t);
        data.put("intro", t.getIntro());
        data.put("subjects", t.getSubjects());
        data.put("goodRate", goodRate(t));
        data.put("reviews", t.getReviews());

        List<Course> courses = courseMapper.selectList(new LambdaQueryWrapper<Course>()
                .eq(Course::getTeacher, t.getName()).eq(Course::getStatus, "已上线"));
        List<Map<String, Object>> courseList = new ArrayList<>();
        for (Course c : courses) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", c.getId());
            item.put("name", c.getName());
            item.put("hours", c.getHours());
            item.put("students", c.getStudents());
            item.put("price", c.getPriceNum());
            courseList.add(item);
        }
        data.put("courses", courseList);
        return Result.ok(data);
    }

    // ==================== 课程 ====================

    /** 课程详情：课程要素 + 大纲 + 授课老师卡片 */
    @GetMapping("/courses/{id}")
    public Result<Map<String, Object>> courseDetail(@PathVariable Long id) {
        Course c = courseMapper.selectById(id);
        if (c == null) {
            throw new BizException("课程不存在");
        }
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", c.getId());
        data.put("name", c.getName());
        data.put("tags", c.getTags());
        data.put("price", c.getPriceNum());
        data.put("students", c.getStudents());
        data.put("grade", c.getGrade());
        data.put("mode", c.getMode());
        data.put("intro", c.getIntro());
        data.put("hours", c.getHours());
        data.put("outline", c.getOutline());

        Teacher t = teacherMapper.selectOne(new LambdaQueryWrapper<Teacher>()
                .eq(Teacher::getName, c.getTeacher()).last("LIMIT 1"));
        Map<String, Object> teacher = new LinkedHashMap<>();
        teacher.put("id", t != null ? t.getId() : null);
        teacher.put("name", c.getTeacher());
        teacher.put("desc", t != null ? t.getTeachYears() + "年教龄 · " + t.getSchool() : "");
        teacher.put("rate", t != null ? t.getRating() : null);
        data.put("teacher", teacher);
        return Result.ok(data);
    }

    /** 我的课程：基于课堂记录，tab“待上课/上课中”对应库中“未开始/进行中” */
    @GetMapping("/courses")
    public Result<List<Map<String, Object>>> myCourses(@RequestParam(required = false) String status) {
        Student student = currentStudent();
        String dbStatus = switch (status == null ? "全部" : status) {
            case "待上课" -> "未开始";
            case "上课中" -> "进行中";
            default -> status;
        };
        List<Lesson> list = lessonMapper.selectList(new LambdaQueryWrapper<Lesson>()
                .eq(Lesson::getStudent, student.getName())
                .eq(StringUtils.hasText(dbStatus) && !"全部".equals(dbStatus), Lesson::getFinishStatus, dbStatus)
                .orderByDesc(Lesson::getId));
        List<Map<String, Object>> result = new ArrayList<>();
        for (Lesson l : list) {
            String show = switch (l.getFinishStatus()) {
                case "未开始" -> "待上课";
                case "进行中" -> "上课中";
                default -> l.getFinishStatus();
            };
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("lessonNo", l.getLessonNo());
            item.put("name", l.getCourse());
            item.put("teacher", l.getTeacher());
            item.put("subject", subjectOf(l.getCourse()));
            item.put("time", shortClassTime(l.getClassTime()));
            item.put("place", "线上授课");
            item.put("status", show);
            item.put("statusColor", statusColor(show));
            item.put("action", switch (l.getFinishStatus()) {
                case "未开始" -> "进入课程";
                case "进行中" -> "继续上课";
                default -> "查看记录";
            });
            item.put("done", "已完成".equals(l.getFinishStatus()));
            result.add(item);
        }
        return Result.ok(result);
    }

    // ==================== 课堂空间 ====================

    /** 课堂空间：按课堂编号加载，两态由 finishStatus 推导；不传编号取最近一节 */
    @GetMapping("/lesson-space")
    public Result<Map<String, Object>> lessonSpace(@RequestParam(required = false) String lessonNo) {
        Student student = currentStudent();
        Lesson lesson;
        if (StringUtils.hasText(lessonNo)) {
            lesson = lessonMapper.selectOne(new LambdaQueryWrapper<Lesson>()
                    .eq(Lesson::getLessonNo, lessonNo).last("LIMIT 1"));
        } else {
            lesson = lessonMapper.selectOne(new LambdaQueryWrapper<Lesson>()
                    .eq(Lesson::getStudent, student.getName())
                    .orderByDesc(Lesson::getId).last("LIMIT 1"));
        }
        if (lesson == null) {
            throw new BizException("暂无课堂记录");
        }
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("lessonNo", lesson.getLessonNo());
        data.put("state", switch (lesson.getFinishStatus()) {
            case "已完成" -> "finished";
            case "进行中" -> "ongoing";
            default -> "upcoming";
        });
        data.put("course", lesson.getCourse());
        data.put("teacher", lesson.getTeacher());
        data.put("classTime", lesson.getClassTime());
        data.put("method", lesson.getMethod());
        data.put("meetingId", lesson.getMeetingId());
        data.put("password", "193728");
        data.put("record", lesson.getRecord());

        // 课堂资料：文件名列表补充演示用文件大小
        String[] sizes = {"2.4MB", "860KB", "1.2MB"};
        List<Map<String, Object>> files = new ArrayList<>();
        if (lesson.getMaterials() != null) {
            for (int i = 0; i < lesson.getMaterials().size(); i++) {
                Map<String, Object> f = new LinkedHashMap<>();
                f.put("name", lesson.getMaterials().get(i));
                f.put("size", sizes[i % sizes.length]);
                files.add(f);
            }
        }
        data.put("files", files);

        // 老师点评：解析 record.comment “掌握：X；需加强：Y”
        Map<String, Object> review = new LinkedHashMap<>();
        if (lesson.getRecord() != null && lesson.getRecord().get("comment") != null) {
            for (String part : String.valueOf(lesson.getRecord().get("comment")).split("；")) {
                String[] kv = part.split("：", 2);
                if (kv.length == 2 && kv[0].contains("掌握")) {
                    review.put("mastered", kv[1]);
                } else if (kv.length == 2) {
                    review.put("weak", kv[1]);
                }
            }
        }
        data.put("review", review);
        return Result.ok(data);
    }

    /** 学生评价课堂：写入课堂记录 record.studentRating */
    @PostMapping("/lesson-space/{lessonNo}/rate")
    public Result<Void> rateLesson(@PathVariable String lessonNo, @RequestBody Map<String, Object> body) {
        Lesson lesson = lessonMapper.selectOne(new LambdaQueryWrapper<Lesson>()
                .eq(Lesson::getLessonNo, lessonNo).last("LIMIT 1"));
        if (lesson == null) {
            throw new BizException("课堂不存在");
        }
        LinkedHashMap<String, Object> record = lesson.getRecord() == null ? new LinkedHashMap<>() : lesson.getRecord();
        record.put("studentRating", body.get("rating"));
        lesson.setRecord(record);
        lessonMapper.updateById(lesson);
        return Result.ok(null);
    }

    // ==================== 作业 ====================

    /** 作业详情：按课堂编号查看，不传取最新一份 */
    @GetMapping("/homework")
    public Result<Map<String, Object>> homework(@RequestParam(required = false) String lessonNo) {
        Student student = currentStudent();
        Homework hw;
        if (StringUtils.hasText(lessonNo)) {
            hw = homeworkMapper.selectOne(new LambdaQueryWrapper<Homework>()
                    .eq(Homework::getStudent, student.getName())
                    .eq(Homework::getLessonNo, lessonNo).last("LIMIT 1"));
        } else {
            hw = homeworkMapper.selectOne(new LambdaQueryWrapper<Homework>()
                    .eq(Homework::getStudent, student.getName())
                    .orderByDesc(Homework::getId).last("LIMIT 1"));
        }
        if (hw == null) {
            throw new BizException("暂无作业");
        }
        String subject = subjectOf(hw.getCourse());
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", hw.getId());
        data.put("title", subject + "练习");
        data.put("desc", subject + " · " + hw.getTeacher() + "布置");
        data.put("requirement", hw.getRequirement());
        data.put("deadline", "明天 20:00");
        data.put("submitStatus", hw.getSubmitStatus());
        data.put("reviewStatus", hw.getReviewStatus());
        data.put("attachments", hw.getAttachments());
        data.put("remark", hw.getRemark());
        return Result.ok(data);
    }

    /** 提交作业：附件入库，状态改为已提交/待批改（管理后台同步可见） */
    @PostMapping("/homework/{id}/submit")
    public Result<Void> submitHomework(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Homework hw = homeworkMapper.selectById(id);
        if (hw == null) {
            throw new BizException("作业不存在");
        }
        Object attachments = body.get("attachments");
        List<String> files = new ArrayList<>();
        if (attachments instanceof List<?> list) {
            for (Object o : list) {
                files.add(String.valueOf(o));
            }
        }
        hw.setAttachments(files);
        hw.setSubmitStatus("已提交");
        hw.setReviewStatus("待批改");
        hw.setSubmitTime(LocalDateTime.now().format(TIME_FMT));
        homeworkMapper.updateById(hw);
        return Result.ok(null);
    }

    // ==================== 错题本 ====================

    /** 错题本：按科目筛选，“全部”或空不过滤 */
    @GetMapping("/mistakes")
    public Result<List<Mistake>> mistakes(@RequestParam(required = false) String subject) {
        Long studentId = currentStudentId();
        return Result.ok(mistakeMapper.selectList(new LambdaQueryWrapper<Mistake>()
                .eq(Mistake::getStudentId, studentId)
                .eq(StringUtils.hasText(subject) && !"全部".equals(subject), Mistake::getSubject, subject)
                .orderByDesc(Mistake::getId)));
    }

    // ==================== 学习中心 ====================

    /** 学习中心：今日/累计学习时长 + 完成课程 + 本周目标 */
    @GetMapping("/study-center")
    public Result<Map<String, Object>> studyCenter() {
        Student student = currentStudent();
        Long finished = lessonMapper.selectCount(new LambdaQueryWrapper<Lesson>()
                .eq(Lesson::getStudent, student.getName()).eq(Lesson::getFinishStatus, "已完成"));
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("today", BigDecimal.valueOf(finished).multiply(BigDecimal.valueOf(1.0)));
        data.put("total", student.getStudyHours());
        data.put("finished", student.getFinishedCourses());
        Map<String, Object> weekGoal = new LinkedHashMap<>();
        weekGoal.put("done", finished);
        weekGoal.put("total", 5);
        data.put("weekGoal", weekGoal);
        return Result.ok(data);
    }

    // ==================== 消息 ====================

    /** 消息中心：学生端固定四分类（系统/课程/互动/通知）+ 消息列表 */
    @GetMapping("/messages")
    public Result<Map<String, Object>> messages() {
        Long studentId = currentStudentId();
        List<Message> list = messageMapper.selectList(new LambdaQueryWrapper<Message>()
                .eq(Message::getRole, "student").eq(Message::getRefId, studentId)
                .orderByAsc(Message::getId));
        String[][] catDefs = {{"horn", "系统消息", "系统"}, {"book", "课程消息", "课程"},
                {"chat", "互动消息", "互动"}, {"bell", "通知消息", "通知"}};
        List<Map<String, Object>> cats = new ArrayList<>();
        for (String[] def : catDefs) {
            long count = list.stream()
                    .filter(m -> def[2].equals(m.getType()) && Integer.valueOf(0).equals(m.getIsRead()))
                    .count();
            Map<String, Object> cat = new LinkedHashMap<>();
            cat.put("icon", def[0]);
            cat.put("label", def[1]);
            cat.put("count", count);
            cats.add(cat);
        }
        List<Map<String, Object>> messages = new ArrayList<>();
        for (int i = list.size() - 1; i >= 0; i--) {
            Message m = list.get(i);
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", m.getId());
            item.put("icon", m.getIcon());
            item.put("title", m.getTitle());
            item.put("desc", m.getContent());
            item.put("time", m.getTime());
            item.put("unread", Integer.valueOf(0).equals(m.getIsRead()));
            messages.add(item);
        }
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("cats", cats);
        data.put("messages", messages);
        data.put("unread", list.stream().filter(m -> Integer.valueOf(0).equals(m.getIsRead())).count());
        return Result.ok(data);
    }

    /** 标记消息已读：传 id 单条，不传全部已读（仅限本人消息） */
    @PostMapping("/messages/read")
    public Result<Void> readMessages(@RequestBody(required = false) Map<String, Object> body) {
        Long studentId = currentStudentId();
        LambdaUpdateWrapper<Message> wrapper = new LambdaUpdateWrapper<Message>()
                .eq(Message::getRole, "student")
                .eq(Message::getRefId, studentId)
                .eq(Message::getIsRead, 0)
                .set(Message::getIsRead, 1);
        Object id = body == null ? null : body.get("id");
        if (id != null) {
            wrapper.eq(Message::getId, Long.valueOf(id.toString()));
        }
        messageMapper.update(null, wrapper);
        return Result.ok(null);
    }

    // ==================== 我的 ====================

    /** 学生个人信息 */
    @GetMapping("/profile")
    public Result<Map<String, Object>> profile() {
        Student student = currentStudent();
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("name", student.getName());
        data.put("desc", student.getGrade() + " · 学生");
        return Result.ok(data);
    }

    // ==================== 练习 ====================

    /** 练习首页：题库科目分布 + 错题数 + 最近练习记录 */
    @GetMapping("/practice/home")
    public Result<Map<String, Object>> practiceHome() {
        Long studentId = currentStudentId();
        List<Question> all = questionMapper.selectList(null);
        Map<String, Long> bySubject = new LinkedHashMap<>();
        for (Question q : all) {
            bySubject.merge(q.getSubject(), 1L, Long::sum);
        }
        List<Map<String, Object>> subjects = new ArrayList<>();
        for (Map.Entry<String, Long> e : bySubject.entrySet()) {
            Map<String, Object> s = new LinkedHashMap<>();
            s.put("label", e.getKey());
            s.put("count", e.getValue());
            subjects.add(s);
        }
        Long mistakeCount = mistakeMapper.selectCount(new LambdaQueryWrapper<Mistake>()
                .eq(Mistake::getStudentId, studentId));
        List<PracticeRecord> records = practiceRecordMapper.selectList(new LambdaQueryWrapper<PracticeRecord>()
                .eq(PracticeRecord::getStudentId, studentId)
                .orderByDesc(PracticeRecord::getId).last("LIMIT 5"));
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("subjects", subjects);
        data.put("mistakeCount", mistakeCount);
        data.put("records", records);
        return Result.ok(data);
    }

    /** 练习记录列表：全量分页 + 汇总统计（次数/题数/正确率） */
    @GetMapping("/practice/records")
    public Result<Map<String, Object>> practiceRecords(@RequestParam(defaultValue = "1") long page,
                                                       @RequestParam(defaultValue = "20") long pageSize) {
        Long studentId = currentStudentId();
        Page<PracticeRecord> p = practiceRecordMapper.selectPage(new Page<>(page, pageSize),
                new LambdaQueryWrapper<PracticeRecord>()
                        .eq(PracticeRecord::getStudentId, studentId)
                        .orderByDesc(PracticeRecord::getId));
        List<PracticeRecord> all = practiceRecordMapper.selectList(new LambdaQueryWrapper<PracticeRecord>()
                .eq(PracticeRecord::getStudentId, studentId));
        int questionTotal = 0;
        int correctTotal = 0;
        for (PracticeRecord r : all) {
            questionTotal += r.getQuestionCount() == null ? 0 : r.getQuestionCount();
            correctTotal += r.getCorrectCount() == null ? 0 : r.getCorrectCount();
        }
        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("count", all.size());
        summary.put("questionCount", questionTotal);
        summary.put("correctCount", correctTotal);
        summary.put("accuracy", questionTotal == 0 ? 0 : Math.round(correctTotal * 100.0 / questionTotal));
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("records", p.getRecords());
        data.put("total", p.getTotal());
        data.put("summary", summary);
        return Result.ok(data);
    }

    /** 抽题：mode=mistake 从本人错题本重练，否则从题库随机组卷；答案不下发 */
    @GetMapping("/practice/questions")
    public Result<List<Map<String, Object>>> practiceQuestions(@RequestParam(required = false) String subject,
                                                               @RequestParam(required = false) String mode,
                                                               @RequestParam(defaultValue = "5") int count) {
        List<Map<String, Object>> items = new ArrayList<>();
        boolean filter = StringUtils.hasText(subject) && !"全部".equals(subject);
        if ("mistake".equals(mode)) {
            List<Mistake> mistakes = mistakeMapper.selectList(new LambdaQueryWrapper<Mistake>()
                    .eq(Mistake::getStudentId, currentStudentId())
                    .eq(filter, Mistake::getSubject, subject));
            if (mistakes.isEmpty()) {
                throw new BizException("错题本是空的，先去练习吧");
            }
            Collections.shuffle(mistakes);
            for (Mistake m : mistakes.subList(0, Math.min(count, mistakes.size()))) {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("mistakeId", m.getId());
                item.put("subject", m.getSubject());
                item.put("topic", "错题重练");
                item.put("stem", m.getQuestion());
                item.put("options", plainOptions(m.getOptions()));
                items.add(item);
            }
        } else {
            List<Question> questions = questionMapper.selectList(new LambdaQueryWrapper<Question>()
                    .eq(filter, Question::getSubject, subject));
            if (questions.isEmpty()) {
                throw new BizException("该科目暂无题目");
            }
            Collections.shuffle(questions);
            for (Question q : questions.subList(0, Math.min(count, questions.size()))) {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("questionId", q.getId());
                item.put("subject", q.getSubject());
                item.put("topic", q.getTopic());
                item.put("stem", q.getStem());
                item.put("options", plainOptions(q.getOptions()));
                items.add(item);
            }
        }
        return Result.ok(items);
    }

    /** 交卷判分：题库题答错自动收录错题本，错题重练答对自动移出；写入练习记录 */
    @PostMapping("/practice/submit")
    public Result<Map<String, Object>> practiceSubmit(@RequestBody Map<String, Object> body) {
        Long studentId = currentStudentId();
        Object answersObj = body.get("answers");
        if (!(answersObj instanceof List<?> answers) || answers.isEmpty()) {
            throw new BizException("答题数据为空");
        }
        LocalDateTime now = LocalDateTime.now();
        int correct = 0;
        List<Map<String, Object>> results = new ArrayList<>();
        for (Object a : answers) {
            if (!(a instanceof Map<?, ?> ans)) {
                continue;
            }
            String choice = ans.get("choice") == null ? "" : String.valueOf(ans.get("choice"));
            Map<String, Object> r = new LinkedHashMap<>();
            if (ans.get("questionId") != null) {
                Question q = questionMapper.selectById(Long.valueOf(String.valueOf(ans.get("questionId"))));
                if (q == null) {
                    continue;
                }
                boolean ok = q.getAnswer().equalsIgnoreCase(choice);
                if (ok) {
                    correct++;
                } else {
                    collectMistake(studentId, q, choice, now);
                }
                r.put("questionId", q.getId());
                r.put("stem", q.getStem());
                r.put("choice", choice);
                r.put("answer", q.getAnswer());
                r.put("correct", ok);
                r.put("analysis", q.getAnalysis());
            } else if (ans.get("mistakeId") != null) {
                Mistake m = mistakeMapper.selectById(Long.valueOf(String.valueOf(ans.get("mistakeId"))));
                if (m == null) {
                    continue;
                }
                String right = rightKeyOf(m.getOptions());
                boolean ok = right.equalsIgnoreCase(choice);
                if (ok) {
                    correct++;
                    // 错题重练答对：从错题本移出
                    mistakeMapper.deleteById(m.getId());
                }
                r.put("mistakeId", m.getId());
                r.put("stem", m.getQuestion());
                r.put("choice", choice);
                r.put("answer", right);
                r.put("correct", ok);
                r.put("analysis", m.getAnalysis());
            } else {
                continue;
            }
            results.add(r);
        }

        String subject = body.get("subject") == null ? "综合" : String.valueOf(body.get("subject"));
        PracticeRecord record = new PracticeRecord();
        record.setStudentId(studentId);
        record.setName(body.get("name") == null ? subject + "练习" : String.valueOf(body.get("name")));
        record.setSubject(subject);
        record.setQuestionCount(results.size());
        record.setCorrectCount(correct);
        record.setDuration(body.get("duration") == null ? "—" : String.valueOf(body.get("duration")));
        record.setPracticeTime(now.format(TIME_FMT));
        practiceRecordMapper.insert(record);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("total", results.size());
        data.put("correct", correct);
        data.put("results", results);
        return Result.ok(data);
    }

    // ==================== 预约 ====================

    /** 可约时段：固定时段模板，排除该老师当天已排课/已被预约及已过去的时段 */
    @GetMapping("/booking/slots")
    public Result<Map<String, Object>> bookingSlots(@RequestParam Long courseId, @RequestParam String date) {
        Course c = courseMapper.selectById(courseId);
        if (c == null) {
            throw new BizException("课程不存在");
        }
        LocalDate day = parseDate(date);
        Map<String, Object> course = new LinkedHashMap<>();
        course.put("id", c.getId());
        course.put("name", c.getName());
        course.put("teacher", c.getTeacher());
        course.put("price", c.getPriceNum());
        List<Map<String, Object>> slots = new ArrayList<>();
        for (String time : SLOT_TIMES) {
            Map<String, Object> s = new LinkedHashMap<>();
            s.put("time", time);
            s.put("price", c.getPriceNum());
            s.put("disabled", slotOccupied(c.getTeacher(), day, time));
            slots.add(s);
        }
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("course", course);
        data.put("date", date);
        data.put("slots", slots);
        return Result.ok(data);
    }

    /** 创建预约：生成 1 课时待支付订单，通知家长支付、老师知晓 */
    @PostMapping("/booking")
    public Result<Map<String, Object>> createBooking(@RequestBody Map<String, Object> body) {
        Long courseId = Long.parseLong(String.valueOf(body.get("courseId")));
        String date = String.valueOf(body.get("date"));
        String time = String.valueOf(body.get("time"));
        Course c = courseMapper.selectById(courseId);
        if (c == null) {
            throw new BizException("课程不存在");
        }
        if (!SLOT_TIMES.contains(time)) {
            throw new BizException("时段不可选");
        }
        LocalDate day = parseDate(date);
        if (slotOccupied(c.getTeacher(), day, time)) {
            throw new BizException("该时段已被约满，请换一个时段");
        }
        Student student = currentStudent();
        Parent parent = parentOfStudent(student.getId());
        LocalDateTime now = LocalDateTime.now();

        OrderInfo order = new OrderInfo();
        order.setOrderNo("DD" + now.format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")));
        order.setStudent(student.getName());
        // 未绑定家长时下单人记为学生本人
        order.setParent(parent != null ? parent.getNickname() : student.getName());
        order.setTeacher(c.getTeacher());
        order.setCourse(c.getName());
        BigDecimal amount = c.getPriceNum();
        order.setAmountNum(amount);
        order.setAmount("¥" + amount.setScale(2, RoundingMode.HALF_UP));
        order.setStatus("待支付");
        order.setCreateTime(now.format(TIME_FMT));
        order.setHours(1);
        order.setClassTime(date + " " + time);
        order.setPayWay("—");
        order.setPayTime("—");
        orderInfoMapper.insert(order);

        // 推送：家长去支付、老师新预约
        String msgTime = now.format(TIME_FMT).substring(5, 16);
        String slotDesc = date + " " + time;
        if (parent != null) {
            sendMessage("parent", parent.getId(), "订单", "list", "预约待支付",
                    student.getName() + " 预约了「" + c.getName() + "」" + slotDesc + "，请尽快完成支付", msgTime);
        }
        Teacher t = teacherMapper.selectOne(new LambdaQueryWrapper<Teacher>()
                .eq(Teacher::getName, c.getTeacher()).last("LIMIT 1"));
        if (t != null) {
            sendMessage("teacher", t.getId(), "订单", "list", "新预约提醒",
                    student.getName() + " 预约了「" + c.getName() + "」" + slotDesc + "，支付后请及时确认", msgTime);
        }

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("orderId", order.getId());
        data.put("orderNo", order.getOrderNo());
        data.put("course", c.getName());
        data.put("teacher", c.getTeacher());
        data.put("classTime", order.getClassTime());
        data.put("amount", order.getAmountNum());
        data.put("status", order.getStatus());
        data.put("parentNotified", parent != null);
        return Result.ok(data);
    }

    // ==================== 私有辅助 ====================

    private Long currentStudentId() {
        return identityService.studentId(MiniAuthHelper.currentUserId());
    }

    private Student currentStudent() {
        Student student = studentMapper.selectById(currentStudentId());
        if (student == null) {
            throw new BizException("学生账号不存在");
        }
        return student;
    }

    /** 老师列表卡片字段 */
    private Map<String, Object> teacherCard(Teacher t) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("id", t.getId());
        item.put("name", t.getName());
        item.put("rate", t.getRating());
        item.put("rate2", t.getRate2());
        item.put("school", t.getSchool());
        item.put("subject", firstSubject(t));
        item.put("exp", t.getTeachYears());
        item.put("students", t.getStudents());
        item.put("price", t.getPrice());
        item.put("tags", t.getTags());
        return item;
    }

    private String firstSubject(Teacher t) {
        return t.getSubjects() == null || t.getSubjects().isEmpty() ? t.getMajor() : t.getSubjects().get(0);
    }

    /** 好评率：平均评分换算百分比 */
    private String goodRate(Teacher t) {
        if (t.getAvgRating() == null) {
            return "0%";
        }
        return t.getAvgRating().multiply(BigDecimal.valueOf(20)).setScale(0, java.math.RoundingMode.HALF_UP) + "%";
    }

    private String statusColor(String status) {
        return switch (status) {
            case "待支付" -> "#F7A400";
            case "待上课" -> "#2B4ACB";
            case "上课中", "进行中" -> "#22A06B";
            case "退款中" -> "#E5590F";
            default -> "#8A94A6";
        };
    }

    /** "2024-05-23 19:00-20:00" -> "05-23 19:00" */
    private String shortTime(String classTime) {
        if (classTime == null || classTime.length() < 16) {
            return classTime;
        }
        return classTime.substring(5, 16);
    }

    /** "2024-05-23 19:00-20:00" -> "05-23 19:00-20:00" */
    private String shortClassTime(String classTime) {
        if (classTime == null || classTime.length() < 6) {
            return classTime;
        }
        return classTime.substring(5);
    }

    /** 按课程名反查科目，查不到时返回课程名 */
    private String subjectOf(String courseName) {
        Course c = courseMapper.selectOne(new LambdaQueryWrapper<Course>()
                .eq(Course::getName, courseName).last("LIMIT 1"));
        return c != null ? c.getSubject() : courseName;
    }

    private LocalDate parseDate(String date) {
        try {
            return LocalDate.parse(date);
        } catch (Exception e) {
            throw new BizException("日期格式应为 yyyy-MM-dd");
        }
    }

    /** 时段是否不可约：已过去 / 与该老师当天排课重叠 / 与活跃订单预约重叠 */
    private boolean slotOccupied(String teacherName, LocalDate day, String slot) {
        LocalDate today = LocalDate.now();
        if (day.isBefore(today)) {
            return true;
        }
        if (day.equals(today) && !LocalTime.parse(slot.substring(0, 5)).isAfter(LocalTime.now())) {
            return true;
        }
        // 已排课：注意排课时间可能跨多个时段，按区间重叠判断
        List<Schedule> schedules = scheduleMapper.selectList(new LambdaQueryWrapper<Schedule>()
                .eq(Schedule::getTeacher, teacherName)
                .eq(Schedule::getLessonDate, day.toString()));
        for (Schedule s : schedules) {
            if (timeOverlap(slot, s.getTime())) {
                return true;
            }
        }
        // 已被预约：未终止订单的 classTime 占用同一时段
        List<OrderInfo> orders = orderInfoMapper.selectList(new LambdaQueryWrapper<OrderInfo>()
                .eq(OrderInfo::getTeacher, teacherName)
                .in(OrderInfo::getStatus, "待支付", "待确认", "进行中")
                .likeRight(OrderInfo::getClassTime, day.toString()));
        for (OrderInfo o : orders) {
            String classTime = o.getClassTime();
            if (classTime != null && classTime.length() > 11 && timeOverlap(slot, classTime.substring(11))) {
                return true;
            }
        }
        return false;
    }

    /** "HH:mm-HH:mm" 两个时间段是否重叠 */
    private boolean timeOverlap(String a, String b) {
        try {
            LocalTime aStart = LocalTime.parse(a.substring(0, 5));
            LocalTime aEnd = LocalTime.parse(a.substring(6, 11));
            LocalTime bStart = LocalTime.parse(b.substring(0, 5));
            LocalTime bEnd = LocalTime.parse(b.substring(6, 11));
            return aStart.isBefore(bEnd) && bStart.isBefore(aEnd);
        } catch (Exception e) {
            return false;
        }
    }

    /** 去掉选项里的 right/wrong 标记，只下发 key/text */
    private List<Map<String, Object>> plainOptions(List<Map<String, Object>> options) {
        List<Map<String, Object>> list = new ArrayList<>();
        if (options != null) {
            for (Map<String, Object> o : options) {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("key", o.get("key"));
                item.put("text", o.get("text"));
                list.add(item);
            }
        }
        return list;
    }

    /** 错题选项中 right=true 的 key */
    private String rightKeyOf(List<Map<String, Object>> options) {
        if (options != null) {
            for (Map<String, Object> o : options) {
                if (Boolean.TRUE.equals(o.get("right"))) {
                    return String.valueOf(o.get("key"));
                }
            }
        }
        return "";
    }

    /** 答错收录错题本：同一题干不重复收录；选项带 right/wrong 标记供错题页展示 */
    private void collectMistake(Long studentId, Question q, String choice, LocalDateTime now) {
        Long exists = mistakeMapper.selectCount(new LambdaQueryWrapper<Mistake>()
                .eq(Mistake::getStudentId, studentId)
                .eq(Mistake::getQuestion, q.getStem()));
        if (exists > 0) {
            return;
        }
        Mistake m = new Mistake();
        m.setStudentId(studentId);
        m.setSubject(q.getSubject());
        m.setQuestion(q.getStem());
        List<Map<String, Object>> options = new ArrayList<>();
        if (q.getOptions() != null) {
            for (Map<String, Object> o : q.getOptions()) {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("key", o.get("key"));
                item.put("text", o.get("text"));
                if (q.getAnswer() != null && q.getAnswer().equalsIgnoreCase(String.valueOf(o.get("key")))) {
                    item.put("right", true);
                }
                if (StringUtils.hasText(choice) && choice.equalsIgnoreCase(String.valueOf(o.get("key")))) {
                    item.put("wrong", true);
                }
                options.add(item);
            }
        }
        m.setOptions(options);
        m.setDate(now.format(DateTimeFormatter.ofPattern("yyyy.MM.dd")));
        m.setAnalysis(q.getAnalysis());
        mistakeMapper.insert(m);
    }

    /** 通过家长身份的 children 列表反查学生对应的家长 */
    private Parent parentOfStudent(Long studentId) {
        List<WxUserIdentity> parents = wxUserIdentityMapper.selectList(new LambdaQueryWrapper<WxUserIdentity>()
                .eq(WxUserIdentity::getRole, "parent"));
        for (WxUserIdentity p : parents) {
            if (p.getChildren() == null) {
                continue;
            }
            for (Map<String, Object> child : p.getChildren()) {
                Object sid = child.get("studentId");
                if (sid != null && studentId.equals(Long.valueOf(String.valueOf(sid)))) {
                    return parentMapper.selectById(p.getRefId());
                }
            }
        }
        return null;
    }

    private void sendMessage(String role, Long refId, String type, String icon,
                             String title, String content, String time) {
        Message message = new Message();
        message.setRole(role);
        message.setRefId(refId);
        message.setType(type);
        message.setIcon(icon);
        message.setTitle(title);
        message.setContent(content);
        message.setTime(time);
        message.setIsRead(0);
        messageMapper.insert(message);
    }
}
