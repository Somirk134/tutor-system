package com.tutorlink.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tutorlink.common.BizException;
import com.tutorlink.common.PageResult;
import com.tutorlink.common.Result;
import com.tutorlink.entity.Homework;
import com.tutorlink.entity.Lesson;
import com.tutorlink.entity.Report;
import com.tutorlink.entity.Schedule;
import com.tutorlink.mapper.HomeworkMapper;
import com.tutorlink.mapper.LessonMapper;
import com.tutorlink.mapper.ReportMapper;
import com.tutorlink.mapper.ScheduleMapper;
import com.tutorlink.service.OpLogService;
import jakarta.annotation.Resource;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 课堂管理：课堂记录 / 作业 / 课表排课 / 学习报告
 */
@RestController
@RequestMapping("/admin/teaching")
@SaCheckPermission("teaching")
public class TeachingController {

    @Resource
    private LessonMapper lessonMapper;
    @Resource
    private HomeworkMapper homeworkMapper;
    @Resource
    private ScheduleMapper scheduleMapper;
    @Resource
    private ReportMapper reportMapper;
    @Resource
    private OpLogService opLogService;

    // ==================== 课堂管理 ====================

    @GetMapping("/lessons")
    public Result<PageResult<Lesson>> lessons(@RequestParam(defaultValue = "1") long page,
                                              @RequestParam(defaultValue = "10") long pageSize,
                                              @RequestParam(required = false) String keyword,
                                              @RequestParam(required = false) String signStatus,
                                              @RequestParam(required = false) String finishStatus) {
        LambdaQueryWrapper<Lesson> qw = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            qw.and(w -> w.like(Lesson::getTeacher, keyword)
                    .or().like(Lesson::getStudent, keyword)
                    .or().like(Lesson::getCourse, keyword));
        }
        qw.eq(StringUtils.hasText(signStatus), Lesson::getSignStatus, signStatus)
                .eq(StringUtils.hasText(finishStatus), Lesson::getFinishStatus, finishStatus)
                .orderByAsc(Lesson::getId);
        return Result.ok(PageResult.of(lessonMapper.selectPage(new Page<>(page, pageSize), qw)));
    }

    /** 编辑课堂记录（签到状态/完成情况/教学反馈） */
    @PutMapping("/lessons/{id}")
    public Result<Void> updateLesson(@PathVariable Long id, @RequestBody Lesson lesson) {
        requireExist(lessonMapper.selectById(id), "课堂记录不存在");
        lesson.setId(id);
        lessonMapper.updateById(lesson);
        return Result.ok();
    }

    // ==================== 作业管理 ====================

    @GetMapping("/homeworks")
    public Result<PageResult<Homework>> homeworks(@RequestParam(defaultValue = "1") long page,
                                                  @RequestParam(defaultValue = "10") long pageSize,
                                                  @RequestParam(required = false) String keyword,
                                                  @RequestParam(required = false) String submitStatus,
                                                  @RequestParam(required = false) String reviewStatus) {
        LambdaQueryWrapper<Homework> qw = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            qw.and(w -> w.like(Homework::getTeacher, keyword)
                    .or().like(Homework::getStudent, keyword)
                    .or().like(Homework::getCourse, keyword)
                    .or().like(Homework::getLessonNo, keyword));
        }
        qw.eq(StringUtils.hasText(submitStatus), Homework::getSubmitStatus, submitStatus)
                .eq(StringUtils.hasText(reviewStatus), Homework::getReviewStatus, reviewStatus)
                .orderByAsc(Homework::getId);
        return Result.ok(PageResult.of(homeworkMapper.selectPage(new Page<>(page, pageSize), qw)));
    }

    /** 批改作业（写入批语并置为已批改） */
    @PutMapping("/homeworks/{id}")
    public Result<Void> reviewHomework(@PathVariable Long id, @RequestBody Homework homework) {
        Homework exist = requireExist(homeworkMapper.selectById(id), "作业记录不存在");
        exist.setReviewStatus("已批改");
        exist.setRemark(homework.getRemark() == null ? "" : homework.getRemark());
        homeworkMapper.updateById(exist);
        opLogService.record("作业管理", "批改作业（" + exist.getLessonNo() + " " + exist.getStudent() + "）");
        return Result.ok();
    }

    // ==================== 课表管理 ====================

    /** 按月查询排课，返回 {日期: [{teacher, student, course, time, status}]} */
    @GetMapping("/schedules")
    public Result<Map<String, List<Schedule>>> schedules(@RequestParam(required = false) String month) {
        LambdaQueryWrapper<Schedule> qw = new LambdaQueryWrapper<>();
        qw.likeRight(StringUtils.hasText(month), Schedule::getLessonDate, month)
                .orderByAsc(Schedule::getLessonDate)
                .orderByAsc(Schedule::getTime);
        List<Schedule> all = scheduleMapper.selectList(qw);
        Map<String, List<Schedule>> map = new LinkedHashMap<>();
        for (Schedule s : all) {
            map.computeIfAbsent(s.getLessonDate(), k -> new java.util.ArrayList<>()).add(s);
        }
        return Result.ok(map);
    }

    /** 新增排课，body 含 lessonDate/teacher/student/course/time/status */
    @PostMapping("/schedules")
    public Result<Void> createSchedule(@RequestBody Map<String, String> body) {
        Schedule schedule = new Schedule();
        schedule.setLessonDate(body.get("lessonDate"));
        schedule.setTeacher(body.get("teacher"));
        schedule.setStudent(body.get("student"));
        schedule.setCourse(body.get("course"));
        schedule.setTime(body.get("time"));
        schedule.setStatus(body.getOrDefault("status", "待上课"));
        scheduleMapper.insert(schedule);
        opLogService.record("课表管理", "新增排课（" + schedule.getLessonDate() + " " + schedule.getCourse() + "）");
        return Result.ok();
    }

    // ==================== 学习报告 ====================

    @GetMapping("/reports")
    public Result<PageResult<Report>> reports(@RequestParam(defaultValue = "1") long page,
                                              @RequestParam(defaultValue = "10") long pageSize,
                                              @RequestParam(required = false) String keyword) {
        LambdaQueryWrapper<Report> qw = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            qw.and(w -> w.like(Report::getStudent, keyword)
                    .or().like(Report::getTeacher, keyword)
                    .or().like(Report::getCourse, keyword));
        }
        qw.orderByAsc(Report::getId);
        return Result.ok(PageResult.of(reportMapper.selectPage(new Page<>(page, pageSize), qw)));
    }

    @GetMapping("/reports/{id}")
    public Result<Report> reportDetail(@PathVariable Long id) {
        return Result.ok(reportMapper.selectById(id));
    }

    private <T> T requireExist(T entity, String message) {
        if (entity == null) {
            throw new BizException(message);
        }
        return entity;
    }
}
