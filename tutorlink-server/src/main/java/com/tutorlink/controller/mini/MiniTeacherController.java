package com.tutorlink.controller.mini;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.tutorlink.common.BizException;
import com.tutorlink.common.Result;
import com.tutorlink.entity.Course;
import com.tutorlink.entity.CourseAudit;
import com.tutorlink.entity.Homework;
import com.tutorlink.entity.Lesson;
import com.tutorlink.entity.Message;
import com.tutorlink.entity.OrderInfo;
import com.tutorlink.entity.Review;
import com.tutorlink.entity.Student;
import com.tutorlink.entity.Teacher;
import com.tutorlink.entity.WxUserIdentity;
import com.tutorlink.mapper.CourseAuditMapper;
import com.tutorlink.mapper.CourseMapper;
import com.tutorlink.mapper.HomeworkMapper;
import com.tutorlink.mapper.LessonMapper;
import com.tutorlink.mapper.MessageMapper;
import com.tutorlink.mapper.OrderInfoMapper;
import com.tutorlink.mapper.ReviewMapper;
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
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

/**
 * 小程序端 教师身份接口：工作台/课程管理/订单/课表/授课/课堂记录/学生管理/收入/评价/消息
 */
@RestController
@RequestMapping("/mini/teacher")
public class MiniTeacherController {

    @Resource
    private MiniIdentityService identityService;
    @Resource
    private TeacherMapper teacherMapper;
    @Resource
    private StudentMapper studentMapper;
    @Resource
    private CourseMapper courseMapper;
    @Resource
    private CourseAuditMapper courseAuditMapper;
    @Resource
    private LessonMapper lessonMapper;
    @Resource
    private HomeworkMapper homeworkMapper;
    @Resource
    private OrderInfoMapper orderInfoMapper;
    @Resource
    private ReviewMapper reviewMapper;
    @Resource
    private MessageMapper messageMapper;
    @Resource
    private WxUserIdentityMapper wxUserIdentityMapper;

    // ==================== 工作台首页 ====================

    /** 教师首页：收入卡片统计 + 今日课程列表 */
    @GetMapping("/home")
    public Result<Map<String, Object>> home() {
        Teacher teacher = currentTeacher();
        List<Lesson> lessons = lessonMapper.selectList(new LambdaQueryWrapper<Lesson>()
                .eq(Lesson::getTeacher, teacher.getName())
                .orderByAsc(Lesson::getClassTime));

        long doneCount = lessons.stream().filter(l -> "已完成".equals(l.getFinishStatus())).count();
        long todayCount = lessons.stream()
                .filter(l -> "未开始".equals(l.getFinishStatus()) || "进行中".equals(l.getFinishStatus()))
                .count();
        Long pendingOrders = orderInfoMapper.selectCount(new LambdaQueryWrapper<OrderInfo>()
                .eq(OrderInfo::getTeacher, teacher.getName())
                .in(OrderInfo::getStatus, "待支付", "待确认"));
        int price = teacher.getPrice() == null ? 0 : teacher.getPrice();
        BigDecimal todayIncome = BigDecimal.valueOf(doneCount * price).setScale(2, RoundingMode.HALF_UP);

        Map<String, Object> income = new LinkedHashMap<>();
        income.put("today", todayIncome.toPlainString());
        income.put("sub", "累计收入 " + teacher.getIncome() + " · 好评率 " + goodRate(teacher));
        income.put("todayLessons", todayCount);
        income.put("pendingOrders", pendingOrders);
        income.put("students", teacher.getStudents());

        List<Map<String, Object>> lessonList = new ArrayList<>();
        for (Lesson l : lessons) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("lessonNo", l.getLessonNo());
            item.put("start", startOf(l.getClassTime()));
            item.put("end", endOf(l.getClassTime()));
            item.put("student", l.getStudent());
            item.put("course", l.getCourse());
            item.put("done", "已完成".equals(l.getFinishStatus()));
            lessonList.add(item);
        }

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("income", income);
        data.put("lessons", lessonList);
        return Result.ok(data);
    }

    // ==================== 课程管理 ====================

    /** 我的课程：页签统计 + 按状态过滤列表 */
    @GetMapping("/courses")
    public Result<Map<String, Object>> courses(@RequestParam(required = false) String status) {
        Teacher teacher = currentTeacher();
        List<Course> all = courseMapper.selectList(new LambdaQueryWrapper<Course>()
                .eq(Course::getTeacher, teacher.getName())
                .orderByDesc(Course::getStudents));

        long online = all.stream().filter(c -> "已上线".equals(c.getStatus())).count();
        long offline = all.stream().filter(c -> "已下架".equals(c.getStatus())).count();
        long auditing = all.stream().filter(c -> "待审核".equals(c.getStatus())).count();
        List<String> tabs = List.of(
                "全部(" + all.size() + ")", "上架中(" + online + ")",
                "已下架(" + offline + ")", "审核中(" + auditing + ")");

        List<Map<String, Object>> list = new ArrayList<>();
        for (Course c : all) {
            String show = switch (c.getStatus() == null ? "" : c.getStatus()) {
                case "已上线" -> "已上架";
                case "已下架" -> "已下架";
                case "待审核" -> "审核中";
                default -> c.getStatus();
            };
            if (StringUtils.hasText(status) && !"全部".equals(status)) {
                String want = switch (status) {
                    case "上架中" -> "已上架";
                    case "审核中" -> "审核中";
                    default -> status;
                };
                if (!want.equals(show)) {
                    continue;
                }
            }
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", c.getId());
            item.put("name", c.getName());
            item.put("cover", c.getCover() == null ? "" : c.getCover());
            item.put("price", c.getPriceNum() == null ? 0 : c.getPriceNum().intValue());
            // 浏览量演示口径：报名人数 x 8
            int students = c.getStudents() == null ? 0 : c.getStudents();
            item.put("views", students * 8);
            item.put("count", students);
            item.put("status", show);
            item.put("statusCls", switch (show) {
                case "已上架" -> "tag-green";
                case "审核中" -> "tag-orange";
                default -> "tag-gray";
            });
            item.put("actions", switch (show) {
                case "已上架" -> List.of("编辑", "下架", "数据");
                case "已下架" -> List.of("编辑", "上架", "删除");
                default -> List.of("编辑");
            });
            list.add(item);
        }

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("tabs", tabs);
        data.put("list", list);
        return Result.ok(data);
    }

    /** 发布课程：提交审核，进入管理后台课程审核流 */
    @PostMapping("/courses")
    public Result<Long> publishCourse(@RequestBody Map<String, Object> body) {
        Teacher teacher = currentTeacher();
        String name = str(body.get("name"));
        if (!StringUtils.hasText(name)) {
            throw new BizException("请输入课程名称");
        }
        String priceStr = str(body.get("price"));
        if (!StringUtils.hasText(priceStr)) {
            throw new BizException("请输入课时价格");
        }
        BigDecimal priceNum;
        try {
            priceNum = new BigDecimal(priceStr);
        } catch (NumberFormatException e) {
            throw new BizException("课时价格格式不正确");
        }
        Course course = new Course();
        course.setName(name);
        course.setTeacher(teacher.getName());
        course.setSubject(str(body.get("subject")));
        course.setGrade(str(body.get("grade")));
        course.setPriceNum(priceNum);
        course.setPrice("¥" + priceNum.stripTrailingZeros().toPlainString() + "/小时");
        course.setHours(0);
        course.setMode(str(body.get("mode")));
        course.setStatus("待审核");
        course.setPublishTime(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        course.setIntro(str(body.get("intro")));
        course.setStudents(0);
        course.setTags(new ArrayList<>());
        course.setOutline(new ArrayList<>());
        course.setCover(str(body.get("cover")));
        courseMapper.insert(course);

        // 同步写入审核表，进入管理后台课程审核流；审核通过后按课程名同步上线
        CourseAudit audit = new CourseAudit();
        audit.setName(name);
        audit.setTeacher(teacher.getName());
        audit.setSubject(course.getSubject());
        audit.setGrade(course.getGrade());
        audit.setPrice(course.getPrice());
        audit.setHours(0);
        audit.setIntro(course.getIntro());
        audit.setCover(course.getCover());
        audit.setSubmitTime(course.getPublishTime());
        audit.setStatus("待审核");
        audit.setRemark("");
        courseAuditMapper.insert(audit);
        return Result.ok(course.getId());
    }

    /** 课程上下架 */
    @PostMapping("/courses/{id}/status")
    public Result<Void> changeCourseStatus(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Teacher teacher = currentTeacher();
        Course course = courseMapper.selectById(id);
        if (course == null || !teacher.getName().equals(course.getTeacher())) {
            throw new BizException("课程不存在");
        }
        String action = str(body.get("action"));
        if ("上架".equals(action)) {
            course.setStatus("已上线");
        } else if ("下架".equals(action)) {
            course.setStatus("已下架");
        } else {
            throw new BizException("不支持的操作");
        }
        courseMapper.updateById(course);
        return Result.ok(null);
    }

    /** 课程数据：核心指标 + 课程排行（浏览/咨询为演示推导口径） */
    @GetMapping("/course-data")
    public Result<Map<String, Object>> courseData() {
        Teacher teacher = currentTeacher();
        List<Course> all = courseMapper.selectList(new LambdaQueryWrapper<Course>()
                .eq(Course::getTeacher, teacher.getName())
                .orderByDesc(Course::getStudents));
        int totalStudents = all.stream().mapToInt(c -> c.getStudents() == null ? 0 : c.getStudents()).sum();

        BigDecimal monthIncome = monthIncomeOf(teacher.getName());
        Map<String, Object> metrics = new LinkedHashMap<>();
        metrics.put("views", totalStudents * 8);
        metrics.put("consults", totalStudents * 2);
        metrics.put("deals", teacher.getFinishedOrders());
        metrics.put("income", monthIncome.setScale(0, RoundingMode.HALF_UP).toPlainString());

        List<Map<String, Object>> ranks = new ArrayList<>();
        for (Course c : all) {
            if (ranks.size() >= 5) {
                break;
            }
            int students = c.getStudents() == null ? 0 : c.getStudents();
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("name", c.getName());
            item.put("views", students * 8);
            item.put("deals", students);
            ranks.add(item);
        }

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("metrics", metrics);
        data.put("ranks", ranks);
        // 数据趋势：成交量按已完成订单真实分桶，浏览/咨询与指标同口径推导（x8 / x2）
        List<OrderInfo> finished = orderInfoMapper.selectList(new LambdaQueryWrapper<OrderInfo>()
                .eq(OrderInfo::getTeacher, teacher.getName())
                .eq(OrderInfo::getStatus, "已完成"));
        Map<String, Object> bucket = orderTrend(finished, o -> BigDecimal.ONE);
        @SuppressWarnings("unchecked")
        List<BigDecimal> dealValues = (List<BigDecimal>) bucket.get("values");
        Map<String, Object> trend = new LinkedHashMap<>();
        trend.put("labels", bucket.get("labels"));
        trend.put("deals", dealValues.stream().map(BigDecimal::intValue).toList());
        trend.put("views", dealValues.stream().map(v -> v.intValue() * 8).toList());
        trend.put("consults", dealValues.stream().map(v -> v.intValue() * 2).toList());
        data.put("trend", trend);
        return Result.ok(data);
    }

    // ==================== 订单管理 ====================

    /** 教师订单列表：按显示状态（待确认/进行中/已完成/已取消）过滤 */
    @GetMapping("/orders")
    public Result<List<Map<String, Object>>> orders(@RequestParam(required = false) String status) {
        Teacher teacher = currentTeacher();
        List<OrderInfo> all = orderInfoMapper.selectList(new LambdaQueryWrapper<OrderInfo>()
                .eq(OrderInfo::getTeacher, teacher.getName())
                .orderByDesc(OrderInfo::getId));

        List<Map<String, Object>> list = new ArrayList<>();
        for (OrderInfo o : all) {
            String show = switch (o.getStatus() == null ? "" : o.getStatus()) {
                case "待支付", "待确认" -> "待确认";
                case "待上课", "进行中" -> "进行中";
                case "已完成" -> "已完成";
                default -> "已取消";
            };
            if (StringUtils.hasText(status) && !"全部".equals(status) && !status.equals(show)) {
                continue;
            }
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", o.getId());
            item.put("student", o.getStudent());
            item.put("course", o.getCourse());
            item.put("time", switch (show) {
                case "待确认" -> "预约时间：" + shortText(o.getClassTime());
                case "进行中" -> shortText(o.getClassTime()) + " · 请准时开课";
                case "已完成" -> "已完成 · " + shortText(o.getClassTime());
                default -> "订单取消 · " + shortText(o.getCreateTime());
            });
            item.put("amount", o.getAmountNum() == null ? "" : o.getAmountNum().stripTrailingZeros().toPlainString());
            item.put("status", show);
            item.put("color", switch (show) {
                case "待确认" -> "#F2622B";
                case "进行中" -> "#22A06B";
                case "已完成" -> "#8A94A6";
                default -> "#E5484D";
            });
            item.put("actions", switch (show) {
                case "待确认" -> List.of(Map.of("text", "拒绝"), Map.of("text", "确认", "primary", true));
                case "进行中" -> List.of(Map.of("text", "进入教室", "primary", true));
                case "已完成" -> List.of(Map.of("text", "评价学生"));
                default -> List.of(Map.of("text", "联系学生"));
            });
            list.add(item);
        }
        return Result.ok(list);
    }

    /** 确认订单：待确认 -> 进行中 */
    @PostMapping("/orders/{id}/confirm")
    public Result<Void> confirmOrder(@PathVariable Long id) {
        OrderInfo order = orderOf(id);
        if (!"待支付".equals(order.getStatus()) && !"待确认".equals(order.getStatus())) {
            throw new BizException("当前状态不可确认");
        }
        order.setStatus("进行中");
        orderInfoMapper.updateById(order);
        return Result.ok(null);
    }

    /** 拒绝订单：待确认 -> 已取消 */
    @PostMapping("/orders/{id}/reject")
    public Result<Void> rejectOrder(@PathVariable Long id) {
        OrderInfo order = orderOf(id);
        if (!"待支付".equals(order.getStatus()) && !"待确认".equals(order.getStatus())) {
            throw new BizException("当前状态不可拒绝");
        }
        order.setStatus("已取消");
        orderInfoMapper.updateById(order);
        return Result.ok(null);
    }

    // ==================== 课表 ====================

    /** 课表：当天课程列表（基于 lesson 表） */
    @GetMapping("/schedule")
    public Result<List<Map<String, Object>>> schedule() {
        Teacher teacher = currentTeacher();
        List<Lesson> lessons = lessonMapper.selectList(new LambdaQueryWrapper<Lesson>()
                .eq(Lesson::getTeacher, teacher.getName())
                .orderByAsc(Lesson::getClassTime));

        List<Map<String, Object>> list = new ArrayList<>();
        for (Lesson l : lessons) {
            String finish = l.getFinishStatus() == null ? "" : l.getFinishStatus();
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("lessonNo", l.getLessonNo());
            item.put("time", timeOf(l.getClassTime()));
            item.put("name", l.getCourse());
            item.put("student", l.getStudent());
            item.put("status", switch (finish) {
                case "已完成" -> "已上课";
                case "进行中" -> "上课中";
                case "已取消" -> "已取消";
                default -> "待上课";
            });
            item.put("cls", switch (finish) {
                case "已完成" -> "tag-gray";
                case "进行中" -> "tag-green";
                case "已取消" -> "tag-gray";
                default -> "tag-blue";
            });
            List<Map<String, Object>> actions = new ArrayList<>();
            if ("未开始".equals(finish) || "进行中".equals(finish)) {
                actions.add(Map.of("text", "开始授课", "primary", true,
                        "url", "/pages/teacher/lesson-prepare/index?lessonNo=" + l.getLessonNo()));
            } else if ("已完成".equals(finish)) {
                actions.add(Map.of("text", "课堂记录",
                        "url", "/pages/teacher/lesson-record/index?lessonNo=" + l.getLessonNo()));
            }
            item.put("actions", actions);
            list.add(item);
        }
        return Result.ok(list);
    }

    // ==================== 授课准备 ====================

    /** 授课准备：课程信息 + 学生 + 会议信息 + 课堂资料 */
    @GetMapping("/lesson-prepare")
    public Result<Map<String, Object>> lessonPrepare(@RequestParam(required = false) String lessonNo) {
        Teacher teacher = currentTeacher();
        Lesson lesson = lessonOf(teacher, lessonNo, false);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("lessonNo", lesson.getLessonNo());
        data.put("course", lesson.getCourse());
        data.put("time", shortText(lesson.getClassTime()) + " · " + durationOf(lesson.getClassTime()));
        data.put("status", "已完成".equals(lesson.getFinishStatus()) ? "已完成" : "待开始");
        data.put("meetingId", lesson.getMeetingId());
        data.put("password", "193728");

        Map<String, Object> stu = new LinkedHashMap<>();
        stu.put("name", lesson.getStudent());
        Student student = studentMapper.selectOne(new LambdaQueryWrapper<Student>()
                .eq(Student::getName, lesson.getStudent()).last("LIMIT 1"));
        stu.put("grade", student == null ? "" : student.getGrade());
        stu.put("topic", "本节：" + lesson.getCourse());
        data.put("student", stu);

        List<Map<String, Object>> files = new ArrayList<>();
        List<String> materials = lesson.getMaterials() == null ? List.of() : lesson.getMaterials();
        String[] sizes = {"2.4MB", "860KB", "1.2MB"};
        String[] types = {"讲义", "练习", "PPT"};
        for (int i = 0; i < materials.size(); i++) {
            Map<String, Object> f = new LinkedHashMap<>();
            f.put("name", materials.get(i));
            f.put("type", types[i % types.length]);
            f.put("size", sizes[i % sizes.length]);
            files.add(f);
        }
        data.put("files", files);
        return Result.ok(data);
    }

    // ==================== 课堂记录（阶段5联动核心） ====================

    /** 课堂记录头部信息 + 推荐课程候选 */
    @GetMapping("/lesson-record")
    public Result<Map<String, Object>> lessonRecordInfo(@RequestParam(required = false) String lessonNo) {
        Teacher teacher = currentTeacher();
        Lesson lesson = lessonOf(teacher, lessonNo, true);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("lessonNo", lesson.getLessonNo());
        data.put("course", lesson.getCourse());
        data.put("student", lesson.getStudent());
        data.put("duration", durationOf(lesson.getClassTime()));
        Map<String, Object> record = lesson.getRecord();
        data.put("record", record == null ? Map.of() : record);
        List<String> recommends = courseMapper.selectList(new LambdaQueryWrapper<Course>()
                        .eq(Course::getTeacher, teacher.getName())
                        .eq(Course::getStatus, "已上线")).stream()
                .map(Course::getName)
                .filter(n -> !n.equals(lesson.getCourse()))
                .toList();
        data.put("recommends", recommends);
        return Result.ok(data);
    }

    /** 提交课堂记录：写入 lesson.record，标记课程完成，同步作业并通知学生/家长 */
    @PostMapping("/lesson-record")
    public Result<Void> submitLessonRecord(@RequestBody Map<String, Object> body) {
        Teacher teacher = currentTeacher();
        String lessonNo = str(body.get("lessonNo"));
        Lesson lesson = lessonOf(teacher, lessonNo, true);
        String content = str(body.get("content"));
        if (!StringUtils.hasText(content)) {
            throw new BizException("请填写本节内容");
        }
        int rating = body.get("rating") == null ? 5 : Integer.parseInt(String.valueOf(body.get("rating")));
        String comment = str(body.get("comment"));
        String homework = str(body.get("homework"));

        LinkedHashMap<String, Object> record = new LinkedHashMap<>();
        record.put("content", content);
        record.put("rating", rating);
        record.put("comment", comment);
        record.put("homework", homework);
        lesson.setRecord(record);
        lesson.setFinishStatus("已完成");
        lesson.setSignStatus("已签到");
        lesson.setReportStatus("已生成");
        lesson.setFeedback(StringUtils.hasText(comment) ? comment : "本节课完成" + content + "，整体掌握情况良好。");
        lessonMapper.updateById(lesson);

        // 同步布置课后作业：学生端作业页 / 管理后台作业管理可见
        if (StringUtils.hasText(homework)) {
            Homework hw = homeworkMapper.selectOne(new LambdaQueryWrapper<Homework>()
                    .eq(Homework::getLessonNo, lesson.getLessonNo()).last("LIMIT 1"));
            if (hw == null) {
                hw = new Homework();
                hw.setLessonNo(lesson.getLessonNo());
                hw.setCourse(lesson.getCourse());
                hw.setStudent(lesson.getStudent());
                hw.setTeacher(teacher.getName());
                hw.setRequirement(homework);
                hw.setSubmitTime("");
                hw.setSubmitStatus("未提交");
                hw.setReviewStatus("待批改");
                hw.setAttachments(new ArrayList<>());
                hw.setRemark("");
                homeworkMapper.insert(hw);
            } else {
                hw.setRequirement(homework);
                homeworkMapper.updateById(hw);
            }
        }

        // 站内消息通知学生与家长
        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
        Student student = studentMapper.selectOne(new LambdaQueryWrapper<Student>()
                .eq(Student::getName, lesson.getStudent()).last("LIMIT 1"));
        if (student != null) {
            sendMessage("student", student.getId(), "课程", "book", "课堂记录",
                    teacher.getName() + "提交了《" + lesson.getCourse() + "》课堂记录，快去查看", now);
            Long parentId = parentIdOfStudent(student.getId());
            if (parentId != null) {
                sendMessage("parent", parentId, "课程", "book", "课堂报告",
                        lesson.getStudent() + "的《" + lesson.getCourse() + "》课堂记录已生成", now);
            }
        }
        return Result.ok(null);
    }

    // ==================== 作业批改 ====================

    /** 作业列表：按批改状态过滤（待批改/已批改/待提交） */
    @GetMapping("/homeworks")
    public Result<Map<String, Object>> homeworks(@RequestParam(required = false) String status) {
        Teacher teacher = currentTeacher();
        List<Homework> all = homeworkMapper.selectList(new LambdaQueryWrapper<Homework>()
                .eq(Homework::getTeacher, teacher.getName())
                .orderByDesc(Homework::getId));

        long pending = all.stream().filter(h -> "已提交".equals(h.getSubmitStatus())
                && !"已批改".equals(h.getReviewStatus())).count();
        long reviewed = all.stream().filter(h -> "已批改".equals(h.getReviewStatus())).count();
        long waiting = all.size() - pending - reviewed;

        List<Map<String, Object>> list = new ArrayList<>();
        for (Homework h : all) {
            String show = "已批改".equals(h.getReviewStatus()) ? "已批改"
                    : ("已提交".equals(h.getSubmitStatus()) ? "待批改" : "待提交");
            if (StringUtils.hasText(status) && !"全部".equals(status) && !status.equals(show)) {
                continue;
            }
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", h.getId());
            item.put("lessonNo", h.getLessonNo());
            item.put("course", h.getCourse());
            item.put("student", h.getStudent());
            item.put("requirement", h.getRequirement());
            item.put("submitTime", h.getSubmitTime());
            item.put("status", show);
            item.put("statusCls", switch (show) {
                case "已批改" -> "tag-green";
                case "待批改" -> "tag-orange";
                default -> "tag-gray";
            });
            item.put("attachments", h.getAttachments() == null ? List.of() : h.getAttachments());
            item.put("remark", h.getRemark() == null ? "" : h.getRemark());
            list.add(item);
        }

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("pending", pending);
        stats.put("reviewed", reviewed);
        stats.put("waiting", waiting);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("stats", stats);
        data.put("list", list);
        return Result.ok(data);
    }

    /** 批改作业：写入批语并置为已批改，通知学生与家长（管理后台作业管理同步可见） */
    @PostMapping("/homeworks/{id}/review")
    public Result<Void> reviewHomework(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Teacher teacher = currentTeacher();
        Homework hw = homeworkMapper.selectById(id);
        if (hw == null || !teacher.getName().equals(hw.getTeacher())) {
            throw new BizException("作业不存在");
        }
        if (!"已提交".equals(hw.getSubmitStatus())) {
            throw new BizException("学生尚未提交作业");
        }
        String remark = str(body.get("remark"));
        if (!StringUtils.hasText(remark)) {
            throw new BizException("请填写批语");
        }
        hw.setReviewStatus("已批改");
        hw.setRemark(remark);
        homeworkMapper.updateById(hw);

        // 站内消息通知学生与家长（同课堂记录推送模式）
        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
        Student student = studentMapper.selectOne(new LambdaQueryWrapper<Student>()
                .eq(Student::getName, hw.getStudent()).last("LIMIT 1"));
        if (student != null) {
            sendMessage("student", student.getId(), "课程", "edit", "作业批改",
                    teacher.getName() + "批改了《" + hw.getCourse() + "》作业，快去查看批语", now);
            Long parentId = parentIdOfStudent(student.getId());
            if (parentId != null) {
                sendMessage("parent", parentId, "课程", "edit", "作业批改",
                        hw.getStudent() + "的《" + hw.getCourse() + "》作业已批改", now);
            }
        }
        return Result.ok(null);
    }

    // ==================== 学生管理 ====================

    /** 学生管理：统计 + 按辅导状态过滤列表（基于 lesson 表聚合） */
    @GetMapping("/students")
    public Result<Map<String, Object>> students(@RequestParam(required = false) String status) {
        Teacher teacher = currentTeacher();
        List<Lesson> lessons = lessonMapper.selectList(new LambdaQueryWrapper<Lesson>()
                .eq(Lesson::getTeacher, teacher.getName())
                .orderByDesc(Lesson::getClassTime));

        Set<String> names = new LinkedHashSet<>();
        for (Lesson l : lessons) {
            names.add(l.getStudent());
        }
        List<Map<String, Object>> list = new ArrayList<>();
        for (String name : names) {
            boolean tutoring = lessons.stream().anyMatch(l -> name.equals(l.getStudent())
                    && ("未开始".equals(l.getFinishStatus()) || "进行中".equals(l.getFinishStatus())));
            String show = tutoring ? "辅导中" : "已完成";
            if ("正在辅导".equals(status) && !tutoring) {
                continue;
            }
            if ("已完成".equals(status) && tutoring) {
                continue;
            }
            Lesson latest = lessons.stream().filter(l -> name.equals(l.getStudent())).findFirst().orElse(null);
            Student student = studentMapper.selectOne(new LambdaQueryWrapper<Student>()
                    .eq(Student::getName, name).last("LIMIT 1"));
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("name", name);
            item.put("grade", student == null ? "" : student.getGrade());
            item.put("subject", latest == null ? "" : subjectOf(latest.getCourse()));
            item.put("last", latest == null ? "" : dateOf(latest.getClassTime()));
            item.put("status", show);
            item.put("cls", tutoring ? "tag-green" : "tag-gray");
            list.add(item);
        }

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("total", teacher.getStudents());
        data.put("monthNew", names.size());
        data.put("list", list);
        return Result.ok(data);
    }

    // ==================== 收入 ====================

    /** 收入管理：可提现/本月/累计 + 最新收入流水（基于已完成订单） */
    @GetMapping("/income")
    public Result<Map<String, Object>> income() {
        Teacher teacher = currentTeacher();
        List<OrderInfo> finished = orderInfoMapper.selectList(new LambdaQueryWrapper<OrderInfo>()
                .eq(OrderInfo::getTeacher, teacher.getName())
                .eq(OrderInfo::getStatus, "已完成")
                .orderByDesc(OrderInfo::getPayTime));

        BigDecimal month = BigDecimal.ZERO;
        List<Map<String, Object>> records = new ArrayList<>();
        for (OrderInfo o : finished) {
            BigDecimal amount = o.getAmountNum() == null ? BigDecimal.ZERO : o.getAmountNum();
            month = month.add(amount);
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("name", o.getCourse());
            item.put("time", shortText(o.getPayTime()));
            item.put("amount", amount.setScale(2, RoundingMode.HALF_UP).toPlainString());
            records.add(item);
        }

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("balance", month.setScale(2, RoundingMode.HALF_UP).toPlainString());
        data.put("month", month.setScale(2, RoundingMode.HALF_UP).toPlainString());
        data.put("total", teacher.getIncome() == null ? "" : teacher.getIncome().replace("¥", ""));
        data.put("records", records);
        // 收入趋势：已完成订单金额真实分桶
        data.put("trend", orderTrend(finished, o -> o.getAmountNum() == null ? BigDecimal.ZERO : o.getAmountNum()));
        return Result.ok(data);
    }

    // ==================== 评价 ====================

    /** 学生评价：好评率 + 评价列表（review 表按教师过滤） */
    @GetMapping("/reviews")
    public Result<Map<String, Object>> reviews() {
        Teacher teacher = currentTeacher();
        List<Review> all = reviewMapper.selectList(new LambdaQueryWrapper<Review>()
                .eq(Review::getTeacher, teacher.getName())
                .eq(Review::getStatus, "正常")
                .orderByDesc(Review::getTime));

        List<Map<String, Object>> list = new ArrayList<>();
        for (Review r : all) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", r.getId());
            item.put("name", r.getUser());
            Student student = studentMapper.selectOne(new LambdaQueryWrapper<Student>()
                    .eq(Student::getName, r.getUser()).last("LIMIT 1"));
            item.put("grade", student != null ? student.getGrade() : r.getRole());
            item.put("stars", r.getRating());
            item.put("time", dateOf(r.getTime()));
            item.put("content", r.getContent());
            item.put("replied", StringUtils.hasText(r.getReply()));
            list.add(item);
        }

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("goodRate", goodRate(teacher));
        data.put("total", all.size());
        data.put("list", list);
        return Result.ok(data);
    }

    /** 回复评价 */
    @PostMapping("/reviews/{id}/reply")
    public Result<Void> replyReview(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Teacher teacher = currentTeacher();
        Review review = reviewMapper.selectById(id);
        if (review == null || !teacher.getName().equals(review.getTeacher())) {
            throw new BizException("评价不存在");
        }
        String reply = str(body.get("reply"));
        if (!StringUtils.hasText(reply)) {
            throw new BizException("请输入回复内容");
        }
        review.setReply(reply);
        reviewMapper.updateById(review);
        return Result.ok(null);
    }

    // ==================== 消息 ====================

    /** 消息中心：分类未读统计 + 消息列表 */
    @GetMapping("/messages")
    public Result<Map<String, Object>> messages() {
        Teacher teacher = currentTeacher();
        List<Message> all = messageMapper.selectList(new LambdaQueryWrapper<Message>()
                .eq(Message::getRole, "teacher")
                .eq(Message::getRefId, teacher.getId())
                .orderByDesc(Message::getId));

        List<Map<String, Object>> cats = new ArrayList<>();
        String[][] catDefs = {
                {"horn", "系统消息", "系统"},
                {"list", "订单消息", "订单"},
                {"book", "课程消息", "课程"},
                {"chat", "互动消息", "互动"},
                {"users", "学生消息", "学生"}
        };
        for (String[] def : catDefs) {
            long count = all.stream()
                    .filter(m -> def[2].equals(m.getType()) && Integer.valueOf(0).equals(m.getIsRead()))
                    .count();
            Map<String, Object> cat = new LinkedHashMap<>();
            cat.put("icon", def[0]);
            cat.put("label", def[1]);
            cat.put("count", count);
            cats.add(cat);
        }

        List<Map<String, Object>> list = new ArrayList<>();
        for (Message m : all) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", m.getId());
            item.put("icon", m.getIcon());
            item.put("title", m.getTitle());
            item.put("desc", m.getContent());
            item.put("time", m.getTime());
            item.put("unread", Integer.valueOf(0).equals(m.getIsRead()));
            list.add(item);
        }

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("cats", cats);
        data.put("messages", list);
        data.put("unread", all.stream().filter(m -> Integer.valueOf(0).equals(m.getIsRead())).count());
        return Result.ok(data);
    }

    /** 标记消息已读：传 id 单条，不传全部已读（仅限本人消息） */
    @PostMapping("/messages/read")
    public Result<Void> readMessages(@RequestBody(required = false) Map<String, Object> body) {
        Teacher teacher = currentTeacher();
        LambdaUpdateWrapper<Message> wrapper = new LambdaUpdateWrapper<Message>()
                .eq(Message::getRole, "teacher")
                .eq(Message::getRefId, teacher.getId())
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

    /** 教师个人中心头部 */
    @GetMapping("/profile")
    public Result<Map<String, Object>> profile() {
        Teacher teacher = currentTeacher();
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("name", teacher.getName());
        data.put("cert", teacher.getCertStatus());
        data.put("rating", teacher.getRating() == null ? "" : teacher.getRating().toPlainString());
        String subject = (teacher.getSubjects() == null || teacher.getSubjects().isEmpty())
                ? "" : String.valueOf(teacher.getSubjects().get(0));
        data.put("line", subject + " · " + teacher.getTeachYears() + "年教龄");
        data.put("students", teacher.getStudents());
        data.put("orders", teacher.getOrderCount());
        data.put("score", teacher.getAvgRating() == null ? "" : teacher.getAvgRating().toPlainString());
        return Result.ok(data);
    }

    // ==================== 私有辅助 ====================

    private Long currentTeacherId() {
        return identityService.teacherId(MiniAuthHelper.currentUserId());
    }

    private Teacher currentTeacher() {
        Teacher teacher = teacherMapper.selectById(currentTeacherId());
        if (teacher == null) {
            throw new BizException("教师账号不存在");
        }
        return teacher;
    }

    private OrderInfo orderOf(Long id) {
        Teacher teacher = currentTeacher();
        OrderInfo order = orderInfoMapper.selectById(id);
        if (order == null || !teacher.getName().equals(order.getTeacher())) {
            throw new BizException("订单不存在");
        }
        return order;
    }

    /** 取指定课堂；lessonNo 为空时取最新一节（preferDone=true 优先已完成/进行中） */
    private Lesson lessonOf(Teacher teacher, String lessonNo, boolean preferDone) {
        LambdaQueryWrapper<Lesson> wrapper = new LambdaQueryWrapper<Lesson>()
                .eq(Lesson::getTeacher, teacher.getName());
        if (StringUtils.hasText(lessonNo)) {
            wrapper.eq(Lesson::getLessonNo, lessonNo);
        } else if (preferDone) {
            wrapper.in(Lesson::getFinishStatus, "进行中", "未开始", "已完成").orderByDesc(Lesson::getId);
        } else {
            wrapper.in(Lesson::getFinishStatus, "未开始", "进行中").orderByAsc(Lesson::getClassTime);
        }
        wrapper.last("LIMIT 1");
        Lesson lesson = lessonMapper.selectOne(wrapper);
        if (lesson == null) {
            throw new BizException("课堂不存在");
        }
        return lesson;
    }

    /** 查找学生所属家长：wx_user_identity 家长身份 children 中包含该学生 */
    private Long parentIdOfStudent(Long studentId) {
        List<WxUserIdentity> parents = wxUserIdentityMapper.selectList(new LambdaQueryWrapper<WxUserIdentity>()
                .eq(WxUserIdentity::getRole, "parent"));
        for (WxUserIdentity p : parents) {
            if (p.getChildren() == null) {
                continue;
            }
            for (Map<String, Object> child : p.getChildren()) {
                Object sid = child.get("studentId");
                if (sid != null && studentId.equals(Long.valueOf(String.valueOf(sid)))) {
                    return p.getRefId();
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

    /** 本月收入 = 已完成订单金额合计（种子数据均为当月） */
    private BigDecimal monthIncomeOf(String teacherName) {
        return orderInfoMapper.selectList(new LambdaQueryWrapper<OrderInfo>()
                        .eq(OrderInfo::getTeacher, teacherName)
                        .eq(OrderInfo::getStatus, "已完成")).stream()
                .map(o -> o.getAmountNum() == null ? BigDecimal.ZERO : o.getAmountNum())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /** 订单趋势分桶：以最近一笔订单日期为终点，27 天按 3 天一桶共 9 点，返回 {labels, values} */
    private Map<String, Object> orderTrend(List<OrderInfo> orders, Function<OrderInfo, BigDecimal> valueOf) {
        LocalDate end = null;
        for (OrderInfo o : orders) {
            LocalDate d = orderDate(o);
            if (d != null && (end == null || d.isAfter(end))) {
                end = d;
            }
        }
        if (end == null) {
            end = LocalDate.now();
        }
        LocalDate start = end.minusDays(26);
        BigDecimal[] sums = new BigDecimal[9];
        Arrays.fill(sums, BigDecimal.ZERO);
        for (OrderInfo o : orders) {
            LocalDate d = orderDate(o);
            if (d == null || d.isBefore(start) || d.isAfter(end)) {
                continue;
            }
            int idx = Math.min((int) ChronoUnit.DAYS.between(start, d) / 3, 8);
            sums[idx] = sums[idx].add(valueOf.apply(o));
        }
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MM-dd");
        List<String> labels = new ArrayList<>();
        List<BigDecimal> values = new ArrayList<>();
        for (int i = 0; i < 9; i++) {
            labels.add(start.plusDays(i * 3L).format(fmt));
            values.add(sums[i].setScale(2, RoundingMode.HALF_UP));
        }
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("labels", labels);
        data.put("values", values);
        return data;
    }

    /** 订单归属日期：优先支付时间，无则取下单时间 */
    private LocalDate orderDate(OrderInfo o) {
        String t = StringUtils.hasText(o.getPayTime()) && !"—".equals(o.getPayTime()) ? o.getPayTime() : o.getCreateTime();
        if (!StringUtils.hasText(t) || t.length() < 10) {
            return null;
        }
        try {
            return LocalDate.parse(t.substring(0, 10));
        } catch (Exception e) {
            return null;
        }
    }

    /** 好评率 = 平均评分 x 20，如 4.9 -> 98% */
    private String goodRate(Teacher teacher) {
        BigDecimal avg = teacher.getAvgRating() == null ? BigDecimal.ZERO : teacher.getAvgRating();
        return avg.multiply(BigDecimal.valueOf(20)).setScale(0, RoundingMode.HALF_UP).toPlainString() + "%";
    }

    /** classTime '2024-05-23 19:00-20:00' -> '19:00' */
    private String startOf(String classTime) {
        if (classTime == null || classTime.length() < 16) {
            return "";
        }
        return classTime.substring(11, 16);
    }

    /** classTime '2024-05-23 19:00-20:00' -> '20:00' */
    private String endOf(String classTime) {
        if (classTime == null || classTime.length() < 22) {
            return "";
        }
        return classTime.substring(17);
    }

    /** classTime -> '19:00-20:00' */
    private String timeOf(String classTime) {
        if (classTime == null || classTime.length() < 12) {
            return classTime == null ? "" : classTime;
        }
        return classTime.substring(11);
    }

    /** '2024-05-23 xx' -> '05-23' */
    private String dateOf(String text) {
        if (text == null || text.length() < 10) {
            return text == null ? "" : text;
        }
        return text.substring(5, 10);
    }

    /** '2024-05-23 19:00-20:00' -> '05-23 19:00-20:00' */
    private String shortText(String text) {
        if (text == null || text.length() < 6) {
            return text == null ? "" : text;
        }
        return text.substring(5);
    }

    /** 按 classTime 起止时间计算时长文案，如 '90分钟' */
    private String durationOf(String classTime) {
        try {
            String range = classTime.substring(11);
            String[] parts = range.split("-");
            String[] s = parts[0].split(":");
            String[] e = parts[1].split(":");
            int minutes = (Integer.parseInt(e[0]) * 60 + Integer.parseInt(e[1]))
                    - (Integer.parseInt(s[0]) * 60 + Integer.parseInt(s[1]));
            return minutes + "分钟";
        } catch (Exception e) {
            return "90分钟";
        }
    }

    /** 从课程名提取科目关键词 */
    private String subjectOf(String courseName) {
        if (courseName == null) {
            return "";
        }
        String[] subjects = {"数学", "英语", "语文", "物理", "化学", "编程"};
        for (String s : subjects) {
            if (courseName.contains(s)) {
                return s;
            }
        }
        return courseName;
    }

    private String str(Object value) {
        return value == null ? "" : String.valueOf(value).trim();
    }
}
