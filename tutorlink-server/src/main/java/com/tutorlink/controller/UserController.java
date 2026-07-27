package com.tutorlink.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tutorlink.common.BizException;
import com.tutorlink.common.PageResult;
import com.tutorlink.common.Result;
import com.tutorlink.entity.Message;
import com.tutorlink.entity.Parent;
import com.tutorlink.entity.Student;
import com.tutorlink.entity.Teacher;
import com.tutorlink.entity.TeacherAudit;
import com.tutorlink.entity.WxUserIdentity;
import com.tutorlink.mapper.MessageMapper;
import com.tutorlink.mapper.ParentMapper;
import com.tutorlink.mapper.StudentMapper;
import com.tutorlink.mapper.TeacherAuditMapper;
import com.tutorlink.mapper.TeacherMapper;
import com.tutorlink.mapper.WxUserIdentityMapper;
import com.tutorlink.service.OpLogService;
import jakarta.annotation.Resource;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

/**
 * 用户管理：学生 / 家长 / 教师 / 教师认证审核
 */
@RestController
@RequestMapping("/admin/users")
@SaCheckPermission("user")
public class UserController {

    @Resource
    private StudentMapper studentMapper;
    @Resource
    private ParentMapper parentMapper;
    @Resource
    private TeacherMapper teacherMapper;
    @Resource
    private TeacherAuditMapper teacherAuditMapper;
    @Resource
    private WxUserIdentityMapper wxUserIdentityMapper;
    @Resource
    private MessageMapper messageMapper;
    @Resource
    private OpLogService opLogService;

    // ==================== 学生管理 ====================

    @GetMapping("/students")
    public Result<PageResult<Student>> students(@RequestParam(defaultValue = "1") long page,
                                                @RequestParam(defaultValue = "10") long pageSize,
                                                @RequestParam(required = false) String keyword,
                                                @RequestParam(required = false) String grade,
                                                @RequestParam(required = false) String status) {
        LambdaQueryWrapper<Student> qw = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            qw.and(w -> w.like(Student::getName, keyword)
                    .or().like(Student::getNickname, keyword)
                    .or().like(Student::getPhone, keyword));
        }
        qw.eq(StringUtils.hasText(grade), Student::getGrade, grade)
                .eq(StringUtils.hasText(status), Student::getStatus, status)
                .orderByAsc(Student::getId);
        return Result.ok(PageResult.of(studentMapper.selectPage(new Page<>(page, pageSize), qw)));
    }

    @GetMapping("/students/{id}")
    public Result<Student> studentDetail(@PathVariable Long id) {
        return Result.ok(studentMapper.selectById(id));
    }

    /** 编辑学生基础信息 */
    @PutMapping("/students/{id}")
    public Result<Void> updateStudent(@PathVariable Long id, @RequestBody Student student) {
        requireExist(studentMapper.selectById(id), "学生不存在");
        student.setId(id);
        studentMapper.updateById(student);
        opLogService.record("学生管理", "编辑学生信息（" + student.getNickname() + "）");
        return Result.ok();
    }

    /** 启用/禁用 */
    @PutMapping("/students/{id}/status")
    public Result<Void> studentStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        Student student = requireExist(studentMapper.selectById(id), "学生不存在");
        student.setStatus(body.get("status"));
        studentMapper.updateById(student);
        opLogService.record("学生管理", body.get("status") + "学生账号（" + student.getName() + "）");
        return Result.ok();
    }

    @DeleteMapping("/students/{id}")
    public Result<Void> deleteStudent(@PathVariable Long id) {
        Student student = requireExist(studentMapper.selectById(id), "学生不存在");
        studentMapper.deleteById(id);
        opLogService.record("学生管理", "删除学生账号（" + student.getName() + "）");
        return Result.ok();
    }

    // ==================== 家长管理 ====================

    @GetMapping("/parents")
    public Result<PageResult<Parent>> parents(@RequestParam(defaultValue = "1") long page,
                                              @RequestParam(defaultValue = "10") long pageSize,
                                              @RequestParam(required = false) String keyword,
                                              @RequestParam(required = false) String status) {
        LambdaQueryWrapper<Parent> qw = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            qw.and(w -> w.like(Parent::getNickname, keyword).or().like(Parent::getPhone, keyword));
        }
        qw.eq(StringUtils.hasText(status), Parent::getStatus, status).orderByAsc(Parent::getId);
        return Result.ok(PageResult.of(parentMapper.selectPage(new Page<>(page, pageSize), qw)));
    }

    @GetMapping("/parents/{id}")
    public Result<Parent> parentDetail(@PathVariable Long id) {
        return Result.ok(parentMapper.selectById(id));
    }

    /** 编辑家长基础信息 */
    @PutMapping("/parents/{id}")
    public Result<Void> updateParent(@PathVariable Long id, @RequestBody Parent parent) {
        requireExist(parentMapper.selectById(id), "家长不存在");
        parent.setId(id);
        parentMapper.updateById(parent);
        opLogService.record("家长管理", "编辑家长信息（" + parent.getNickname() + "）");
        return Result.ok();
    }

    @PutMapping("/parents/{id}/status")
    public Result<Void> parentStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        Parent parent = requireExist(parentMapper.selectById(id), "家长不存在");
        parent.setStatus(body.get("status"));
        parentMapper.updateById(parent);
        opLogService.record("家长管理", body.get("status") + "家长账号（" + parent.getNickname() + "）");
        return Result.ok();
    }

    @DeleteMapping("/parents/{id}")
    public Result<Void> deleteParent(@PathVariable Long id) {
        Parent parent = requireExist(parentMapper.selectById(id), "家长不存在");
        parentMapper.deleteById(id);
        opLogService.record("家长管理", "删除家长账号（" + parent.getNickname() + "）");
        return Result.ok();
    }

    // ==================== 教师管理 ====================

    @GetMapping("/teachers")
    public Result<PageResult<Teacher>> teachers(@RequestParam(defaultValue = "1") long page,
                                                @RequestParam(defaultValue = "10") long pageSize,
                                                @RequestParam(required = false) String keyword,
                                                @RequestParam(required = false) String certStatus) {
        LambdaQueryWrapper<Teacher> qw = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            qw.and(w -> w.like(Teacher::getName, keyword).or().like(Teacher::getPhone, keyword));
        }
        qw.eq(StringUtils.hasText(certStatus), Teacher::getCertStatus, certStatus).orderByAsc(Teacher::getId);
        return Result.ok(PageResult.of(teacherMapper.selectPage(new Page<>(page, pageSize), qw)));
    }

    @GetMapping("/teachers/{id}")
    public Result<Teacher> teacherDetail(@PathVariable Long id) {
        return Result.ok(teacherMapper.selectById(id));
    }

    /** 新增教师（后台录入，默认待审核） */
    @PostMapping("/teachers")
    public Result<Teacher> createTeacher(@RequestBody Teacher teacher) {
        if (!StringUtils.hasText(teacher.getName()) || !StringUtils.hasText(teacher.getPhone())) {
            throw new BizException("教师姓名和手机号不能为空");
        }
        Long count = teacherMapper.selectCount(new LambdaQueryWrapper<Teacher>()
                .eq(Teacher::getPhone, teacher.getPhone()));
        if (count > 0) {
            throw new BizException("该手机号已存在教师账号");
        }
        teacher.setId(null);
        if (!StringUtils.hasText(teacher.getCertStatus())) {
            teacher.setCertStatus("待审核");
        }
        if (teacher.getOrderCount() == null) {
            teacher.setOrderCount(0);
        }
        if (teacher.getStudents() == null) {
            teacher.setStudents(0);
        }
        if (teacher.getFinishedOrders() == null) {
            teacher.setFinishedOrders(0);
        }
        if (!StringUtils.hasText(teacher.getIncome())) {
            teacher.setIncome("¥0.00");
        }
        teacherMapper.insert(teacher);
        opLogService.record("教师管理", "新增教师（" + teacher.getName() + "）");
        return Result.ok(teacher);
    }

    /** 编辑教师基础信息 */
    @PutMapping("/teachers/{id}")
    public Result<Void> updateTeacher(@PathVariable Long id, @RequestBody Teacher teacher) {
        requireExist(teacherMapper.selectById(id), "教师不存在");
        if (StringUtils.hasText(teacher.getPhone())) {
            Long count = teacherMapper.selectCount(new LambdaQueryWrapper<Teacher>()
                    .eq(Teacher::getPhone, teacher.getPhone()).ne(Teacher::getId, id));
            if (count > 0) {
                throw new BizException("该手机号已被其他教师使用");
            }
        }
        teacher.setId(id);
        teacherMapper.updateById(teacher);
        opLogService.record("教师管理", "编辑教师信息（" + teacher.getName() + "）");
        return Result.ok();
    }

    @DeleteMapping("/teachers/{id}")
    public Result<Void> deleteTeacher(@PathVariable Long id) {
        Teacher teacher = requireExist(teacherMapper.selectById(id), "教师不存在");
        teacherMapper.deleteById(id);
        opLogService.record("教师管理", "删除教师账号（" + teacher.getName() + "）");
        return Result.ok();
    }

    // ==================== 教师认证审核 ====================

    @GetMapping("/teacher-audits")
    public Result<PageResult<TeacherAudit>> teacherAudits(@RequestParam(defaultValue = "1") long page,
                                                          @RequestParam(defaultValue = "10") long pageSize,
                                                          @RequestParam(required = false) String keyword,
                                                          @RequestParam(required = false) String status) {
        LambdaQueryWrapper<TeacherAudit> qw = new LambdaQueryWrapper<>();
        qw.like(StringUtils.hasText(keyword), TeacherAudit::getName, keyword)
                .eq(StringUtils.hasText(status), TeacherAudit::getStatus, status)
                .orderByDesc(TeacherAudit::getSubmitTime);
        return Result.ok(PageResult.of(teacherAuditMapper.selectPage(new Page<>(page, pageSize), qw)));
    }

    @GetMapping("/teacher-audits/{id}")
    public Result<TeacherAudit> teacherAuditDetail(@PathVariable Long id) {
        return Result.ok(teacherAuditMapper.selectById(id));
    }

    /** 通过认证：审核记录置为已通过，同步教师认证状态；教师档案不存在时依据审核资料自动建档；小程序申请人自动绑定教师身份并推送站内消息 */
    @PostMapping("/teacher-audits/{id}/approve")
    public Result<Void> approveTeacher(@PathVariable Long id, @RequestBody(required = false) Map<String, String> body) {
        TeacherAudit audit = requirePendingAudit(id);
        audit.setStatus("已通过");
        audit.setRemark(remarkOf(body));
        teacherAuditMapper.updateById(audit);
        Teacher teacher = findAuditTeacher(audit);
        if (teacher != null) {
            teacher.setCertStatus("已认证");
            teacherMapper.updateById(teacher);
        } else {
            teacher = buildTeacherFromAudit(audit);
            teacherMapper.insert(teacher);
        }
        bindApplicantTeacherIdentity(audit, teacher);
        notifyApplicant(audit, "shield-check", "教师认证通过",
                "恭喜，您的教师入驻申请已通过审核，可在身份管理中切换到教师身份开始授课");
        opLogService.record("教师管理", "通过教师认证审核（" + audit.getName() + "）");
        return Result.ok();
    }

    /** 拒绝认证：必须填写拒绝原因；小程序申请人已有教师身份时推送站内消息 */
    @PostMapping("/teacher-audits/{id}/reject")
    public Result<Void> rejectTeacher(@PathVariable Long id, @RequestBody(required = false) Map<String, String> body) {
        TeacherAudit audit = requirePendingAudit(id);
        String remark = remarkOf(body);
        if (!StringUtils.hasText(remark)) {
            throw new BizException("请填写拒绝原因");
        }
        audit.setStatus("已拒绝");
        audit.setRemark(remark);
        teacherAuditMapper.updateById(audit);
        Teacher teacher = findAuditTeacher(audit);
        if (teacher != null) {
            teacher.setCertStatus("已拒绝");
            teacherMapper.updateById(teacher);
        }
        notifyApplicant(audit, "info", "教师认证未通过", "很抱歉，您的入驻申请未通过审核：" + remark);
        opLogService.record("教师管理", "拒绝教师认证审核（" + audit.getName() + "）");
        return Result.ok();
    }

    /** 要求补充资料：必须说明需补充的内容；小程序申请人已有教师身份时推送站内消息 */
    @PostMapping("/teacher-audits/{id}/supplement")
    public Result<Void> supplementTeacher(@PathVariable Long id, @RequestBody(required = false) Map<String, String> body) {
        TeacherAudit audit = requirePendingAudit(id);
        String remark = remarkOf(body);
        if (!StringUtils.hasText(remark)) {
            throw new BizException("请填写需补充的资料说明");
        }
        audit.setStatus("待补充");
        audit.setRemark(remark);
        teacherAuditMapper.updateById(audit);
        notifyApplicant(audit, "file-text", "认证资料需补充", "您的入驻申请需补充资料：" + remark);
        opLogService.record("教师管理", "要求补充认证资料（" + audit.getName() + "）");
        return Result.ok();
    }

    /** 仅待审核/待补充的申请允许操作，防止已审结记录被重复审核 */
    private TeacherAudit requirePendingAudit(Long id) {
        TeacherAudit audit = requireExist(teacherAuditMapper.selectById(id), "审核记录不存在");
        if (!"待审核".equals(audit.getStatus()) && !"待补充".equals(audit.getStatus())) {
            throw new BizException("该申请已审核完成，不能重复操作");
        }
        return audit;
    }

    private String remarkOf(Map<String, String> body) {
        return body == null ? "" : body.getOrDefault("remark", "").trim();
    }

    /** 手机号优先、姓名兜底，定位审核申请对应的教师档案 */
    private Teacher findAuditTeacher(TeacherAudit audit) {
        Teacher teacher = null;
        if (StringUtils.hasText(audit.getPhone())) {
            teacher = teacherMapper.selectOne(new LambdaQueryWrapper<Teacher>()
                    .eq(Teacher::getPhone, audit.getPhone()).last("LIMIT 1"));
        }
        if (teacher == null) {
            teacher = teacherMapper.selectOne(new LambdaQueryWrapper<Teacher>()
                    .eq(Teacher::getName, audit.getName()).last("LIMIT 1"));
        }
        return teacher;
    }

    private Teacher buildTeacherFromAudit(TeacherAudit audit) {
        Teacher teacher = new Teacher();
        teacher.setName(audit.getName());
        teacher.setPhone(audit.getPhone());
        teacher.setIdCard(audit.getIdCard());
        teacher.setSchool(audit.getSchool());
        teacher.setEducation(audit.getEducation());
        teacher.setMajor(audit.getMajor());
        teacher.setCertFiles(audit.getCertificates());
        teacher.setIntro(audit.getExperience());
        teacher.setCertStatus("已认证");
        teacher.setOrderCount(0);
        teacher.setStudents(0);
        teacher.setFinishedOrders(0);
        teacher.setIncome("¥0.00");
        return teacher;
    }

    /** 审核通过后回填申请人的教师身份绑定（仅限小程序提交的申请） */
    private void bindApplicantTeacherIdentity(TeacherAudit audit, Teacher teacher) {
        if (audit.getWxUserId() == null || teacher == null || teacher.getId() == null) {
            return;
        }
        WxUserIdentity identity = wxUserIdentityMapper.selectOne(new LambdaQueryWrapper<WxUserIdentity>()
                .eq(WxUserIdentity::getUserId, audit.getWxUserId())
                .eq(WxUserIdentity::getRole, "teacher").last("LIMIT 1"));
        if (identity == null) {
            identity = new WxUserIdentity();
            identity.setUserId(audit.getWxUserId());
            identity.setRole("teacher");
            identity.setRefId(teacher.getId());
            identity.setCreateTime(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            wxUserIdentityMapper.insert(identity);
        } else if (identity.getRefId() == null) {
            identity.setRefId(teacher.getId());
            wxUserIdentityMapper.updateById(identity);
        }
    }

    /** 向小程序申请人推送审核结果消息（需已绑定教师身份，后台录入的申请静默跳过） */
    private void notifyApplicant(TeacherAudit audit, String icon, String title, String content) {
        if (audit.getWxUserId() == null) {
            return;
        }
        WxUserIdentity identity = wxUserIdentityMapper.selectOne(new LambdaQueryWrapper<WxUserIdentity>()
                .eq(WxUserIdentity::getUserId, audit.getWxUserId())
                .eq(WxUserIdentity::getRole, "teacher").last("LIMIT 1"));
        if (identity == null || identity.getRefId() == null) {
            return;
        }
        Message message = new Message();
        message.setRole("teacher");
        message.setRefId(identity.getRefId());
        message.setType("系统");
        message.setIcon(icon);
        message.setTitle(title);
        message.setContent(content);
        message.setTime(LocalDateTime.now().format(DateTimeFormatter.ofPattern("MM-dd")));
        message.setIsRead(0);
        messageMapper.insert(message);
    }

    private <T> T requireExist(T entity, String message) {
        if (entity == null) {
            throw new BizException(message);
        }
        return entity;
    }
}
