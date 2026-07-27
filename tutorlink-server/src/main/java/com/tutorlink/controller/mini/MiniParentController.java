package com.tutorlink.controller.mini;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.tutorlink.common.BizException;
import com.tutorlink.common.Result;
import com.tutorlink.entity.Course;
import com.tutorlink.entity.Favorite;
import com.tutorlink.entity.Lesson;
import com.tutorlink.entity.Message;
import com.tutorlink.entity.OrderInfo;
import com.tutorlink.entity.Parent;
import com.tutorlink.entity.Report;
import com.tutorlink.entity.Schedule;
import com.tutorlink.entity.Student;
import com.tutorlink.entity.Teacher;
import com.tutorlink.entity.WxUser;
import com.tutorlink.mapper.CourseMapper;
import com.tutorlink.mapper.FavoriteMapper;
import com.tutorlink.mapper.LessonMapper;
import com.tutorlink.mapper.MessageMapper;
import com.tutorlink.mapper.OrderInfoMapper;
import com.tutorlink.mapper.ParentMapper;
import com.tutorlink.mapper.ReportMapper;
import com.tutorlink.mapper.ScheduleMapper;
import com.tutorlink.mapper.StudentMapper;
import com.tutorlink.mapper.TeacherMapper;
import com.tutorlink.mapper.WxUserMapper;
import com.tutorlink.service.MiniIdentityService;
import com.tutorlink.service.WxPayService;
import jakarta.annotation.Resource;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 小程序端 家长身份接口：首页/找老师/课程/订单/课表/课堂监督/学习报告/收藏/消息
 */
@RestController
@RequestMapping("/mini/parent")
public class MiniParentController {

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Resource
    private MiniIdentityService identityService;
    @Resource
    private ParentMapper parentMapper;
    @Resource
    private StudentMapper studentMapper;
    @Resource
    private TeacherMapper teacherMapper;
    @Resource
    private CourseMapper courseMapper;
    @Resource
    private OrderInfoMapper orderInfoMapper;
    @Resource
    private LessonMapper lessonMapper;
    @Resource
    private ScheduleMapper scheduleMapper;
    @Resource
    private ReportMapper reportMapper;
    @Resource
    private FavoriteMapper favoriteMapper;
    @Resource
    private MessageMapper messageMapper;
    @Resource
    private WxUserMapper wxUserMapper;
    @Resource
    private WxPayService wxPayService;

    // ==================== 首页 ====================

    /** 家长首页：孩子学习卡片 + 近期课程 + 推荐老师 */
    @GetMapping("/home")
    public Result<Map<String, Object>> home() {
        Student child = currentChild();
        Map<String, Object> data = new LinkedHashMap<>();

        // 孩子学习卡片：进度取学习报告，学习概况按课堂记录统计
        Map<String, Object> kid = new LinkedHashMap<>();
        kid.put("name", child.getName());
        kid.put("grade", child.getGrade());
        Report report = reportMapper.selectOne(new LambdaQueryWrapper<Report>()
                .eq(Report::getStudent, child.getName()).orderByAsc(Report::getId).last("LIMIT 1"));
        kid.put("progress", report != null ? report.getProgress() : 0);
        Long finished = lessonMapper.selectCount(new LambdaQueryWrapper<Lesson>()
                .eq(Lesson::getStudent, child.getName()).eq(Lesson::getFinishStatus, "已完成"));
        kid.put("studyText", "本周学习 " + finished + " 小时 · 完成 " + finished + " 节课");
        data.put("kid", kid);

        // 近期课程：最近一节未完成的课堂
        Lesson next = lessonMapper.selectOne(new LambdaQueryWrapper<Lesson>()
                .eq(Lesson::getStudent, child.getName())
                .in(Lesson::getFinishStatus, "未开始", "进行中")
                .orderByAsc(Lesson::getClassTime).last("LIMIT 1"));
        if (next != null) {
            Map<String, Object> lesson = new LinkedHashMap<>();
            lesson.put("lessonNo", next.getLessonNo());
            lesson.put("name", next.getCourse() + " · " + next.getTeacher());
            lesson.put("time", shortTime(next.getClassTime()) + " 上课");
            data.put("recentLesson", lesson);
        }

        // 为你推荐：评分最高的已认证老师
        List<Teacher> tops = teacherMapper.selectList(new LambdaQueryWrapper<Teacher>()
                .eq(Teacher::getCertStatus, "已认证").orderByDesc(Teacher::getRating).last("LIMIT 2"));
        List<Map<String, Object>> teachers = new ArrayList<>();
        for (Teacher t : tops) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", t.getId());
            item.put("name", t.getName());
            item.put("desc", firstSubject(t) + " · " + t.getTeachYears() + "年教龄");
            item.put("rate", t.getRating());
            item.put("students", t.getStudents());
            item.put("price", t.getPrice());
            teachers.add(item);
        }
        data.put("teachers", teachers);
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

    /** 老师详情：基础信息 + 评分分布 + 在售课程 + 是否已收藏 */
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
        data.put("rateBars", rateBars(t));
        data.put("favored", favoriteMapper.selectCount(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getParentId, currentParentId()).eq(Favorite::getTeacherId, id)) > 0);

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

    // ==================== 订单 ====================

    /** 创建订单（待支付），下单人为当前家长与当前孩子 */
    @PostMapping("/orders")
    public Result<Map<String, Object>> createOrder(@RequestBody Map<String, Object> body) {
        Long courseId = Long.parseLong(String.valueOf(body.get("courseId")));
        int hours = body.get("hours") == null ? 2 : Integer.parseInt(String.valueOf(body.get("hours")));
        Course c = courseMapper.selectById(courseId);
        if (c == null) {
            throw new BizException("课程不存在");
        }
        Parent parent = currentParent();
        Student child = currentChild();
        LocalDateTime now = LocalDateTime.now();

        OrderInfo order = new OrderInfo();
        order.setOrderNo("DD" + now.format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")));
        order.setStudent(child.getName());
        order.setParent(parent.getNickname());
        order.setTeacher(c.getTeacher());
        order.setCourse(c.getName());
        BigDecimal amount = c.getPriceNum().multiply(BigDecimal.valueOf(hours));
        order.setAmountNum(amount);
        order.setAmount("¥" + amount.setScale(2, java.math.RoundingMode.HALF_UP));
        order.setStatus("待支付");
        order.setCreateTime(now.format(TIME_FMT));
        order.setHours(hours);
        Object classTime = body.get("classTime");
        order.setClassTime(classTime == null ? "待协商" : String.valueOf(classTime));
        order.setPayWay("—");
        order.setPayTime("—");
        orderInfoMapper.insert(order);
        return Result.ok(orderView(order, c));
    }

    /** 支付：真实模式返回 wx.requestPayment 参数；未配置商户凭证时回落 mock 直接支付成功 */
    @PostMapping("/orders/{id}/pay")
    public Result<Map<String, Object>> payOrder(@PathVariable Long id) {
        OrderInfo order = orderInfoMapper.selectById(id);
        if (order == null) {
            throw new BizException("订单不存在");
        }
        if (!"待支付".equals(order.getStatus())) {
            throw new BizException("订单状态不支持支付");
        }
        Course c = courseMapper.selectOne(new LambdaQueryWrapper<Course>()
                .eq(Course::getName, order.getCourse()).last("LIMIT 1"));
        Map<String, Object> data = new LinkedHashMap<>();
        if (!wxPayService.enabled()) {
            // mock 支付：待支付 -> 待确认（等待老师确认排课）
            markOrderPaid(order);
            data.put("payType", "mock");
            data.put("order", orderView(order, c));
            return Result.ok(data);
        }
        // 真实 JSAPI 支付：需要当前登录用户的真实 openid
        WxUser wxUser = wxUserMapper.selectById(MiniAuthHelper.currentUserId());
        if (wxUser == null || wxUser.getOpenid() == null || wxUser.getOpenid().startsWith("mock-")) {
            throw new BizException("当前为演示登录账号，请配置小程序 AppID/AppSecret 后重新登录再支付");
        }
        Map<String, Object> payParams = wxPayService.createJsapiPayment(
                order.getOrderNo(), order.getCourse(), order.getAmountNum(), wxUser.getOpenid());
        data.put("payType", "wxpay");
        data.put("payParams", payParams);
        data.put("order", orderView(order, c));
        return Result.ok(data);
    }

    /** 支付结果确认：主动向微信查单（本地无公网回调时的兜底），已支付则推进订单状态 */
    @PostMapping("/orders/{id}/pay-confirm")
    public Result<Map<String, Object>> confirmPay(@PathVariable Long id) {
        OrderInfo order = orderInfoMapper.selectById(id);
        if (order == null) {
            throw new BizException("订单不存在");
        }
        if ("待支付".equals(order.getStatus())) {
            if (!wxPayService.isPaid(order.getOrderNo())) {
                throw new BizException("支付未完成");
            }
            markOrderPaid(order);
        }
        Course c = courseMapper.selectOne(new LambdaQueryWrapper<Course>()
                .eq(Course::getName, order.getCourse()).last("LIMIT 1"));
        return Result.ok(orderView(order, c));
    }

    /** 支付成功落库：待支付 -> 待确认 */
    private void markOrderPaid(OrderInfo order) {
        order.setStatus("待确认");
        order.setPayWay("微信支付");
        order.setPayTime(LocalDateTime.now().format(TIME_FMT));
        orderInfoMapper.updateById(order);
    }

    /** 我的订单列表，tab“待上课”对应库中“待确认” */
    @GetMapping("/orders")
    public Result<List<Map<String, Object>>> orders(@RequestParam(required = false) String status) {
        Parent parent = currentParent();
        String dbStatus = "待上课".equals(status) ? "待确认" : status;
        List<OrderInfo> list = orderInfoMapper.selectList(new LambdaQueryWrapper<OrderInfo>()
                .eq(OrderInfo::getParent, parent.getNickname())
                .eq(StringUtils.hasText(dbStatus) && !"全部".equals(dbStatus), OrderInfo::getStatus, dbStatus)
                .orderByDesc(OrderInfo::getId));
        List<Map<String, Object>> result = new ArrayList<>();
        for (OrderInfo o : list) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", o.getId());
            item.put("orderNo", o.getOrderNo());
            item.put("name", o.getCourse());
            item.put("teacher", o.getTeacher());
            item.put("time", o.getClassTime());
            item.put("lessons", o.getHours() + "课时");
            item.put("amount", o.getAmountNum());
            String showStatus = "待确认".equals(o.getStatus()) ? "待上课" : o.getStatus();
            item.put("status", showStatus);
            item.put("color", statusColor(showStatus));
            item.put("action", statusAction(showStatus));
            result.add(item);
        }
        return Result.ok(result);
    }

    // ==================== 课表 ====================

    /** 孩子课表：周历 + 按日期分组的课程列表 */
    @GetMapping("/schedule")
    public Result<Map<String, Object>> schedule() {
        Student child = currentChild();
        List<Schedule> rows = scheduleMapper.selectList(new LambdaQueryWrapper<Schedule>()
                .eq(Schedule::getStudent, child.getName()).orderByAsc(Schedule::getLessonDate));
        if (rows.isEmpty()) {
            Map<String, Object> empty = new LinkedHashMap<>();
            empty.put("days", List.of());
            empty.put("scheduleDays", List.of());
            return Result.ok(empty);
        }
        // 锚点日期：进行中的那天视为“今天”，否则取第一天
        LocalDate anchor = rows.stream().filter(r -> "进行中".equals(r.getStatus()))
                .map(r -> LocalDate.parse(r.getLessonDate())).findFirst()
                .orElse(LocalDate.parse(rows.get(0).getLessonDate()));

        // 周历（周日-周六），有课标记圆点
        LocalDate weekStart = anchor.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));
        List<Map<String, Object>> days = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            LocalDate d = weekStart.plusDays(i);
            Map<String, Object> day = new LinkedHashMap<>();
            day.put("n", d.getDayOfMonth());
            if (d.equals(anchor)) {
                day.put("active", true);
            }
            if (rows.stream().anyMatch(r -> d.toString().equals(r.getLessonDate()))) {
                day.put("marked", true);
            }
            days.add(day);
        }

        // 按日期分组
        Map<String, List<Schedule>> grouped = new LinkedHashMap<>();
        for (Schedule r : rows) {
            grouped.computeIfAbsent(r.getLessonDate(), k -> new ArrayList<>()).add(r);
        }
        List<Map<String, Object>> scheduleDays = new ArrayList<>();
        for (Map.Entry<String, List<Schedule>> e : grouped.entrySet()) {
            LocalDate d = LocalDate.parse(e.getKey());
            Map<String, Object> dayItem = new LinkedHashMap<>();
            dayItem.put("date", d.format(DateTimeFormatter.ofPattern("MM月dd日")));
            dayItem.put("label", dayLabel(d, anchor));
            List<Map<String, Object>> lessons = new ArrayList<>();
            for (Schedule r : e.getValue()) {
                Map<String, Object> lesson = new LinkedHashMap<>();
                lesson.put("time", r.getTime());
                lesson.put("status", r.getStatus());
                lesson.put("statusClass", statusClass(r.getStatus()));
                lesson.put("name", r.getCourse());
                lesson.put("teacher", r.getTeacher());
                lessons.add(lesson);
            }
            dayItem.put("lessons", lessons);
            scheduleDays.add(dayItem);
        }
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("days", days);
        data.put("scheduleDays", scheduleDays);
        return Result.ok(data);
    }

    // ==================== 课堂监督 ====================

    /** 课堂监督：按课堂编号查看，两态由 finishStatus 推导；不传编号取最近一节 */
    @GetMapping("/lesson-monitor")
    public Result<Map<String, Object>> lessonMonitor(@RequestParam(required = false) String lessonNo) {
        Student child = currentChild();
        Lesson lesson;
        if (StringUtils.hasText(lessonNo)) {
            lesson = lessonMapper.selectOne(new LambdaQueryWrapper<Lesson>()
                    .eq(Lesson::getLessonNo, lessonNo).last("LIMIT 1"));
        } else {
            lesson = lessonMapper.selectOne(new LambdaQueryWrapper<Lesson>()
                    .eq(Lesson::getStudent, child.getName())
                    .orderByDesc(Lesson::getId).last("LIMIT 1"));
        }
        if (lesson == null) {
            throw new BizException("暂无课堂记录");
        }
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("lessonNo", lesson.getLessonNo());
        data.put("state", "已完成".equals(lesson.getFinishStatus()) ? "finished" : "ongoing");
        data.put("course", lesson.getCourse());
        data.put("teacher", lesson.getTeacher());
        data.put("student", lesson.getStudent());
        data.put("classTime", lesson.getClassTime());
        data.put("method", lesson.getMethod());
        data.put("meetingId", lesson.getMeetingId());
        data.put("elapsed", "35分钟");
        data.put("record", lesson.getRecord());
        data.put("materials", lesson.getMaterials());
        return Result.ok(data);
    }

    /** 家长评价课堂：写入课堂记录 record.parentRating */
    @PostMapping("/lesson-monitor/{lessonNo}/rate")
    public Result<Void> rateLesson(@PathVariable String lessonNo, @RequestBody Map<String, Object> body) {
        Lesson lesson = lessonMapper.selectOne(new LambdaQueryWrapper<Lesson>()
                .eq(Lesson::getLessonNo, lessonNo).last("LIMIT 1"));
        if (lesson == null) {
            throw new BizException("课堂不存在");
        }
        LinkedHashMap<String, Object> record = lesson.getRecord() == null ? new LinkedHashMap<>() : lesson.getRecord();
        record.put("parentRating", body.get("rating"));
        lesson.setRecord(record);
        lessonMapper.updateById(lesson);
        return Result.ok(null);
    }

    // ==================== 学习报告 ====================

    /** 学习报告：孩子信息 + 学习情况 + 科目进度 + 能力雷达 */
    @GetMapping("/study-report")
    public Result<Map<String, Object>> studyReport() {
        Student child = currentChild();
        List<Report> reports = reportMapper.selectList(new LambdaQueryWrapper<Report>()
                .eq(Report::getStudent, child.getName()).orderByAsc(Report::getId));
        Map<String, Object> data = new LinkedHashMap<>();
        Map<String, Object> kid = new LinkedHashMap<>();
        kid.put("name", child.getName());
        String subjectLine = reports.isEmpty() ? "" : subjectOf(reports.get(0).getCourse());
        kid.put("desc", child.getGrade() + (subjectLine.isEmpty() ? "" : " · " + subjectLine));
        data.put("kid", kid);

        int month = 0;
        int total = 0;
        List<Map<String, Object>> progress = new ArrayList<>();
        for (Report r : reports) {
            month += r.getFinishedLessons() == null ? 0 : r.getFinishedLessons();
            total += r.getTotalLessons() == null ? 0 : r.getTotalLessons();
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("name", subjectOf(r.getCourse()));
            item.put("done", r.getFinishedLessons());
            item.put("total", r.getTotalLessons());
            progress.add(item);
        }
        data.put("monthLessons", month);
        data.put("totalLessons", total);
        data.put("progress", progress);

        // 雷达图取第一份报告的能力分析，值归一化到 0-1
        Map<String, Object> radar = new LinkedHashMap<>();
        List<String> labels = new ArrayList<>();
        List<Double> values = new ArrayList<>();
        if (!reports.isEmpty() && reports.get(0).getAbility() != null) {
            for (Map.Entry<String, Integer> e : reports.get(0).getAbility().entrySet()) {
                labels.add(e.getKey());
                values.add(e.getValue() / 100.0);
            }
        }
        radar.put("labels", labels);
        radar.put("values", values);
        data.put("radar", radar);
        return Result.ok(data);
    }

    // ==================== 收藏 ====================

    /** 收藏的老师列表 */
    @GetMapping("/favorites")
    public Result<List<Favorite>> favorites() {
        return Result.ok(favoriteMapper.selectList(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getParentId, currentParentId()).orderByDesc(Favorite::getId)));
    }

    /** 收藏老师（冗余展示字段，保证列表视觉一致） */
    @PostMapping("/favorites")
    public Result<Void> addFavorite(@RequestBody Map<String, Object> body) {
        Long teacherId = Long.parseLong(String.valueOf(body.get("teacherId")));
        Long parentId = currentParentId();
        Long exists = favoriteMapper.selectCount(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getParentId, parentId).eq(Favorite::getTeacherId, teacherId));
        if (exists > 0) {
            return Result.ok(null);
        }
        Teacher t = teacherMapper.selectById(teacherId);
        if (t == null) {
            throw new BizException("老师不存在");
        }
        Favorite fav = new Favorite();
        fav.setParentId(parentId);
        fav.setTeacherId(teacherId);
        fav.setName(t.getName());
        fav.setSchool(t.getSchool());
        fav.setSubject(firstSubject(t));
        fav.setRate(t.getRating());
        fav.setRate2(t.getRate2());
        fav.setExp(t.getTeachYears());
        fav.setStudents(t.getStudents());
        fav.setPrice(t.getPrice());
        fav.setCreateTime(LocalDateTime.now().format(TIME_FMT));
        favoriteMapper.insert(fav);
        return Result.ok(null);
    }

    /** 取消收藏（按老师主键） */
    @DeleteMapping("/favorites/{teacherId}")
    public Result<Void> removeFavorite(@PathVariable Long teacherId) {
        favoriteMapper.delete(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getParentId, currentParentId()).eq(Favorite::getTeacherId, teacherId));
        return Result.ok(null);
    }

    // ==================== 消息 ====================

    /** 消息中心：分类未读角标 + 消息列表 */
    @GetMapping("/messages")
    public Result<Map<String, Object>> messages() {
        Long parentId = currentParentId();
        List<Message> list = messageMapper.selectList(new LambdaQueryWrapper<Message>()
                .eq(Message::getRole, "parent").eq(Message::getRefId, parentId)
                .orderByAsc(Message::getId));
        return Result.ok(buildMessageData(list));
    }

    /** 标记消息已读：传 id 单条，不传全部已读（仅限本人消息） */
    @PostMapping("/messages/read")
    public Result<Void> readMessages(@RequestBody(required = false) Map<String, Object> body) {
        Long parentId = currentParentId();
        LambdaUpdateWrapper<Message> wrapper = new LambdaUpdateWrapper<Message>()
                .eq(Message::getRole, "parent")
                .eq(Message::getRefId, parentId)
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

    /** 家长个人信息 */
    @GetMapping("/profile")
    public Result<Map<String, Object>> profile() {
        Parent parent = currentParent();
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("name", parent.getNickname());
        data.put("phone", parent.getPhone());
        return Result.ok(data);
    }

    // ==================== 私有辅助 ====================

    private Long currentParentId() {
        return identityService.parentId(MiniAuthHelper.currentUserId());
    }

    private Parent currentParent() {
        Parent parent = parentMapper.selectById(currentParentId());
        if (parent == null) {
            throw new BizException("家长账号不存在");
        }
        return parent;
    }

    private Student currentChild() {
        Long studentId = identityService.currentChildStudentId(MiniAuthHelper.currentUserId());
        Student student = studentMapper.selectById(studentId);
        if (student == null) {
            throw new BizException("孩子信息不存在");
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

    /** 评分分布：按学生评价星级统计 */
    private List<Map<String, Object>> rateBars(Teacher t) {
        int[] counts = new int[6];
        int total = 0;
        if (t.getReviews() != null) {
            for (Map<String, Object> review : t.getReviews()) {
                Object rating = review.get("rating");
                if (rating != null) {
                    int star = Math.min(5, Math.max(1, Integer.parseInt(String.valueOf(rating))));
                    counts[star]++;
                    total++;
                }
            }
        }
        List<Map<String, Object>> bars = new ArrayList<>();
        int[] stars = {5, 4, 3, 1};
        for (int star : stars) {
            Map<String, Object> bar = new LinkedHashMap<>();
            bar.put("label", star + "星");
            bar.put("percent", total == 0 ? 0 : Math.round(counts[star] * 100.0 / total));
            bars.add(bar);
        }
        return bars;
    }

    /** 订单详情视图（下单成功页） */
    private Map<String, Object> orderView(OrderInfo order, Course course) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", order.getId());
        data.put("orderNo", order.getOrderNo());
        data.put("course", order.getCourse());
        data.put("teacher", order.getTeacher());
        data.put("classTime", order.getClassTime());
        data.put("hours", order.getHours());
        data.put("unitPrice", course != null ? course.getPrice() : "");
        data.put("amount", order.getAmountNum());
        data.put("status", order.getStatus());
        return data;
    }

    private String statusColor(String status) {
        return switch (status) {
            case "待支付" -> "#F7A400";
            case "待上课" -> "#2B4ACB";
            case "进行中" -> "#22A06B";
            case "退款中" -> "#E5590F";
            default -> "#8A94A6";
        };
    }

    private String statusAction(String status) {
        return switch (status) {
            case "待支付" -> "去支付";
            case "已完成" -> "评价老师";
            default -> "查看详情";
        };
    }

    private String statusClass(String status) {
        return switch (status) {
            case "进行中" -> "tag-green";
            case "待上课" -> "tag-blue";
            default -> "tag-gray";
        };
    }

    private String dayLabel(LocalDate d, LocalDate anchor) {
        if (d.equals(anchor)) {
            return "今天";
        }
        if (d.equals(anchor.plusDays(1))) {
            return "明天";
        }
        String[] names = {"星期一", "星期二", "星期三", "星期四", "星期五", "星期六", "星期日"};
        return names[d.getDayOfWeek().getValue() - 1];
    }

    /** "2024-05-23 19:00-20:00" -> "05-23 19:00" */
    private String shortTime(String classTime) {
        if (classTime == null || classTime.length() < 16) {
            return classTime;
        }
        return classTime.substring(5, 16);
    }

    /** 按课程名反查科目，查不到时返回课程名 */
    private String subjectOf(String courseName) {
        Course c = courseMapper.selectOne(new LambdaQueryWrapper<Course>()
                .eq(Course::getName, courseName).last("LIMIT 1"));
        return c != null ? c.getSubject() : courseName;
    }

    /** 消息中心数据：固定四分类角标 + 列表 */
    static Map<String, Object> buildMessageData(List<Message> list) {
        String[][] catDefs = {{"horn", "系统消息", "系统"}, {"list", "订单消息", "订单"},
                {"book", "课程消息", "课程"}, {"chat", "互动消息", "互动"}};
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
        return data;
    }
}
