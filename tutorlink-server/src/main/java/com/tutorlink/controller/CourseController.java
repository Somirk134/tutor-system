package com.tutorlink.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tutorlink.common.BizException;
import com.tutorlink.common.PageResult;
import com.tutorlink.common.Result;
import com.tutorlink.entity.Course;
import com.tutorlink.entity.CourseAudit;
import com.tutorlink.entity.CourseCategory;
import com.tutorlink.mapper.CourseAuditMapper;
import com.tutorlink.mapper.CourseCategoryMapper;
import com.tutorlink.mapper.CourseMapper;
import com.tutorlink.service.OpLogService;
import jakarta.annotation.Resource;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 课程管理：课程 / 课程审核 / 课程分类
 */
@RestController
@RequestMapping("/admin/courses")
@SaCheckPermission("course")
public class CourseController {

    @Resource
    private CourseMapper courseMapper;
    @Resource
    private CourseAuditMapper courseAuditMapper;
    @Resource
    private CourseCategoryMapper categoryMapper;
    @Resource
    private OpLogService opLogService;

    // ==================== 课程管理 ====================

    @GetMapping
    public Result<PageResult<Course>> list(@RequestParam(defaultValue = "1") long page,
                                           @RequestParam(defaultValue = "10") long pageSize,
                                           @RequestParam(required = false) String keyword,
                                           @RequestParam(required = false) String subject,
                                           @RequestParam(required = false) String grade,
                                           @RequestParam(required = false) String status) {
        LambdaQueryWrapper<Course> qw = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            qw.and(w -> w.like(Course::getName, keyword).or().like(Course::getTeacher, keyword));
        }
        qw.eq(StringUtils.hasText(subject), Course::getSubject, subject)
                .eq(StringUtils.hasText(grade), Course::getGrade, grade)
                .eq(StringUtils.hasText(status), Course::getStatus, status)
                .orderByAsc(Course::getId);
        return Result.ok(PageResult.of(courseMapper.selectPage(new Page<>(page, pageSize), qw)));
    }

    @GetMapping("/{id}")
    public Result<Course> detail(@PathVariable Long id) {
        return Result.ok(courseMapper.selectById(id));
    }

    @PostMapping
    public Result<Course> create(@RequestBody Course course) {
        courseMapper.insert(course);
        opLogService.record("课程管理", "新增课程（" + course.getName() + "）");
        return Result.ok(course);
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody Course course) {
        course.setId(id);
        courseMapper.updateById(course);
        opLogService.record("课程管理", "编辑课程（" + course.getName() + "）");
        return Result.ok();
    }

    /** 上架/下架 */
    @PutMapping("/{id}/status")
    public Result<Void> status(@PathVariable Long id, @RequestBody Map<String, String> body) {
        Course course = requireExist(courseMapper.selectById(id), "课程不存在");
        course.setStatus(body.get("status"));
        courseMapper.updateById(course);
        opLogService.record("课程管理", body.get("status") + "课程（" + course.getName() + "）");
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        Course course = requireExist(courseMapper.selectById(id), "课程不存在");
        courseMapper.deleteById(id);
        opLogService.record("课程管理", "删除课程（" + course.getName() + "）");
        return Result.ok();
    }

    // ==================== 课程审核 ====================

    @GetMapping("/audits")
    public Result<PageResult<CourseAudit>> audits(@RequestParam(defaultValue = "1") long page,
                                                  @RequestParam(defaultValue = "10") long pageSize,
                                                  @RequestParam(required = false) String keyword,
                                                  @RequestParam(required = false) String status) {
        LambdaQueryWrapper<CourseAudit> qw = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            qw.and(w -> w.like(CourseAudit::getName, keyword).or().like(CourseAudit::getTeacher, keyword));
        }
        qw.eq(StringUtils.hasText(status), CourseAudit::getStatus, status)
                .orderByDesc(CourseAudit::getSubmitTime);
        return Result.ok(PageResult.of(courseAuditMapper.selectPage(new Page<>(page, pageSize), qw)));
    }

    @GetMapping("/audits/{id}")
    public Result<CourseAudit> auditDetail(@PathVariable Long id) {
        return Result.ok(courseAuditMapper.selectById(id));
    }

    /** 审核通过：审核记录与同名课程置为已上线 */
    @PostMapping("/audits/{id}/approve")
    public Result<Void> approveAudit(@PathVariable Long id, @RequestBody(required = false) Map<String, String> body) {
        CourseAudit audit = requireExist(courseAuditMapper.selectById(id), "审核记录不存在");
        audit.setStatus("已上线");
        audit.setRemark(body == null ? "" : body.getOrDefault("remark", ""));
        courseAuditMapper.updateById(audit);
        syncCourseStatus(audit.getName(), "已上线");
        opLogService.record("课程审核", "通过课程审核（" + audit.getName() + "）");
        return Result.ok();
    }

    /** 审核拒绝 */
    @PostMapping("/audits/{id}/reject")
    public Result<Void> rejectAudit(@PathVariable Long id, @RequestBody(required = false) Map<String, String> body) {
        CourseAudit audit = requireExist(courseAuditMapper.selectById(id), "审核记录不存在");
        audit.setStatus("已拒绝");
        audit.setRemark(body == null ? "" : body.getOrDefault("remark", ""));
        courseAuditMapper.updateById(audit);
        syncCourseStatus(audit.getName(), "已拒绝");
        opLogService.record("课程审核", "拒绝课程审核（" + audit.getName() + "）");
        return Result.ok();
    }

    // ==================== 课程分类（学段-科目树） ====================

    @GetMapping("/categories")
    public Result<List<CourseCategory>> categories() {
        List<CourseCategory> all = categoryMapper.selectList(new LambdaQueryWrapper<CourseCategory>()
                .orderByAsc(CourseCategory::getSort));
        List<CourseCategory> roots = new ArrayList<>();
        for (CourseCategory node : all) {
            if (node.getParentId() == null || node.getParentId() == 0) {
                roots.add(node);
            }
        }
        for (CourseCategory root : roots) {
            List<CourseCategory> children = new ArrayList<>();
            for (CourseCategory node : all) {
                if (root.getId().equals(node.getParentId())) {
                    children.add(node);
                }
            }
            root.setChildren(children);
        }
        return Result.ok(roots);
    }

    @PostMapping("/categories")
    public Result<CourseCategory> createCategory(@RequestBody CourseCategory category) {
        if (category.getId() == null) {
            // 手动生成主键（表主键为业务编号，非自增）
            Long maxId = categoryMapper.selectList(null).stream()
                    .map(CourseCategory::getId).max(Long::compareTo).orElse(0L);
            category.setId(maxId + 1);
        }
        if (category.getCourseCount() == null) {
            category.setCourseCount(0);
        }
        categoryMapper.insert(category);
        opLogService.record("课程分类", "新增分类（" + category.getName() + "）");
        return Result.ok(category);
    }

    @PutMapping("/categories/{id}")
    public Result<Void> updateCategory(@PathVariable Long id, @RequestBody CourseCategory category) {
        category.setId(id);
        categoryMapper.updateById(category);
        opLogService.record("课程分类", "编辑分类（" + category.getName() + "）");
        return Result.ok();
    }

    @DeleteMapping("/categories/{id}")
    public Result<Void> deleteCategory(@PathVariable Long id) {
        CourseCategory category = requireExist(categoryMapper.selectById(id), "分类不存在");
        Long childCount = categoryMapper.selectCount(new LambdaQueryWrapper<CourseCategory>()
                .eq(CourseCategory::getParentId, id));
        if (childCount > 0) {
            throw new BizException("该分类下存在子分类，请先删除子分类");
        }
        categoryMapper.deleteById(id);
        opLogService.record("课程分类", "删除分类（" + category.getName() + "）");
        return Result.ok();
    }

    private void syncCourseStatus(String name, String status) {
        Course course = courseMapper.selectOne(new LambdaQueryWrapper<Course>()
                .eq(Course::getName, name).last("LIMIT 1"));
        if (course != null) {
            course.setStatus(status);
            courseMapper.updateById(course);
        }
    }

    private <T> T requireExist(T entity, String message) {
        if (entity == null) {
            throw new BizException(message);
        }
        return entity;
    }
}
