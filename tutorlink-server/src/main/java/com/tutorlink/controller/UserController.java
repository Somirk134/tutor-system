package com.tutorlink.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tutorlink.common.BizException;
import com.tutorlink.common.PageResult;
import com.tutorlink.common.Result;
import com.tutorlink.entity.Parent;
import com.tutorlink.entity.Student;
import com.tutorlink.entity.Teacher;
import com.tutorlink.entity.TeacherAudit;
import com.tutorlink.mapper.ParentMapper;
import com.tutorlink.mapper.StudentMapper;
import com.tutorlink.mapper.TeacherAuditMapper;
import com.tutorlink.mapper.TeacherMapper;
import com.tutorlink.service.OpLogService;
import jakarta.annotation.Resource;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 用户管理：学生 / 家长 / 教师 / 教师认证审核
 */
@RestController
@RequestMapping("/users")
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

    /** 编辑教师基础信息 */
    @PutMapping("/teachers/{id}")
    public Result<Void> updateTeacher(@PathVariable Long id, @RequestBody Teacher teacher) {
        requireExist(teacherMapper.selectById(id), "教师不存在");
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

    /** 通过认证：审核记录置为已通过，同名教师认证状态同步为已认证 */
    @PostMapping("/teacher-audits/{id}/approve")
    public Result<Void> approveTeacher(@PathVariable Long id, @RequestBody(required = false) Map<String, String> body) {
        TeacherAudit audit = requireExist(teacherAuditMapper.selectById(id), "审核记录不存在");
        audit.setStatus("已通过");
        audit.setRemark(body == null ? "" : body.getOrDefault("remark", ""));
        teacherAuditMapper.updateById(audit);
        syncTeacherCertStatus(audit.getName(), "已认证");
        opLogService.record("教师管理", "通过教师认证审核（" + audit.getName() + "）");
        return Result.ok();
    }

    /** 拒绝认证 */
    @PostMapping("/teacher-audits/{id}/reject")
    public Result<Void> rejectTeacher(@PathVariable Long id, @RequestBody(required = false) Map<String, String> body) {
        TeacherAudit audit = requireExist(teacherAuditMapper.selectById(id), "审核记录不存在");
        audit.setStatus("已拒绝");
        audit.setRemark(body == null ? "" : body.getOrDefault("remark", ""));
        teacherAuditMapper.updateById(audit);
        syncTeacherCertStatus(audit.getName(), "已拒绝");
        opLogService.record("教师管理", "拒绝教师认证审核（" + audit.getName() + "）");
        return Result.ok();
    }

    /** 要求补充资料 */
    @PostMapping("/teacher-audits/{id}/supplement")
    public Result<Void> supplementTeacher(@PathVariable Long id, @RequestBody(required = false) Map<String, String> body) {
        TeacherAudit audit = requireExist(teacherAuditMapper.selectById(id), "审核记录不存在");
        audit.setStatus("待补充");
        audit.setRemark(body == null ? "" : body.getOrDefault("remark", ""));
        teacherAuditMapper.updateById(audit);
        opLogService.record("教师管理", "要求补充认证资料（" + audit.getName() + "）");
        return Result.ok();
    }

    private void syncTeacherCertStatus(String name, String certStatus) {
        Teacher teacher = teacherMapper.selectOne(new LambdaQueryWrapper<Teacher>()
                .eq(Teacher::getName, name).last("LIMIT 1"));
        if (teacher != null) {
            teacher.setCertStatus(certStatus);
            teacherMapper.updateById(teacher);
        }
    }

    private <T> T requireExist(T entity, String message) {
        if (entity == null) {
            throw new BizException(message);
        }
        return entity;
    }
}
