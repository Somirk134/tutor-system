package com.tutorlink.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tutorlink.common.BizException;
import com.tutorlink.common.PageResult;
import com.tutorlink.common.Result;
import com.tutorlink.entity.Banner;
import com.tutorlink.entity.Notice;
import com.tutorlink.entity.RecommendContent;
import com.tutorlink.entity.RecommendCourse;
import com.tutorlink.entity.RecommendTeacher;
import com.tutorlink.mapper.BannerMapper;
import com.tutorlink.mapper.NoticeMapper;
import com.tutorlink.mapper.RecommendContentMapper;
import com.tutorlink.mapper.RecommendCourseMapper;
import com.tutorlink.mapper.RecommendTeacherMapper;
import com.tutorlink.service.OpLogService;
import jakarta.annotation.Resource;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/**
 * 内容管理：公告 / 轮播图 / 推荐中心
 */
@RestController
@RequestMapping("/admin/content")
@SaCheckPermission("content")
public class ContentController {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Resource
    private NoticeMapper noticeMapper;
    @Resource
    private BannerMapper bannerMapper;
    @Resource
    private RecommendTeacherMapper recommendTeacherMapper;
    @Resource
    private RecommendCourseMapper recommendCourseMapper;
    @Resource
    private RecommendContentMapper recommendContentMapper;
    @Resource
    private OpLogService opLogService;

    // ==================== 公告管理 ====================

    @GetMapping("/notices")
    public Result<PageResult<Notice>> notices(@RequestParam(defaultValue = "1") long page,
                                              @RequestParam(defaultValue = "10") long pageSize,
                                              @RequestParam(required = false) String keyword,
                                              @RequestParam(required = false) String type,
                                              @RequestParam(required = false) String status) {
        LambdaQueryWrapper<Notice> qw = new LambdaQueryWrapper<>();
        qw.like(StringUtils.hasText(keyword), Notice::getTitle, keyword)
                .eq(StringUtils.hasText(type), Notice::getType, type)
                .eq(StringUtils.hasText(status), Notice::getStatus, status)
                .orderByDesc(Notice::getTop)
                .orderByDesc(Notice::getPublishTime);
        return Result.ok(PageResult.of(noticeMapper.selectPage(new Page<>(page, pageSize), qw)));
    }

    @PostMapping("/notices")
    public Result<Notice> createNotice(@RequestBody Notice notice) {
        if (notice.getTop() == null) {
            notice.setTop(false);
        }
        if (!StringUtils.hasText(notice.getStatus())) {
            notice.setStatus("草稿");
        }
        if ("已发布".equals(notice.getStatus()) && !StringUtils.hasText(notice.getPublishTime())) {
            notice.setPublishTime(LocalDateTime.now().format(FMT));
        }
        noticeMapper.insert(notice);
        opLogService.record("公告管理", "新增公告（" + notice.getTitle() + "）");
        return Result.ok(notice);
    }

    @PutMapping("/notices/{id}")
    public Result<Void> updateNotice(@PathVariable Long id, @RequestBody Notice notice) {
        requireExist(noticeMapper.selectById(id), "公告不存在");
        notice.setId(id);
        noticeMapper.updateById(notice);
        opLogService.record("公告管理", "编辑公告（" + notice.getTitle() + "）");
        return Result.ok();
    }

    /** 发布公告：草稿 -> 已发布，发布时间取当前时间 */
    @PostMapping("/notices/{id}/publish")
    public Result<Void> publishNotice(@PathVariable Long id) {
        Notice notice = requireExist(noticeMapper.selectById(id), "公告不存在");
        notice.setStatus("已发布");
        notice.setPublishTime(LocalDateTime.now().format(FMT));
        noticeMapper.updateById(notice);
        opLogService.record("公告管理", "发布公告（" + notice.getTitle() + "）");
        return Result.ok();
    }

    /** 置顶/取消置顶，body: {top: true|false} */
    @PutMapping("/notices/{id}/top")
    public Result<Void> topNotice(@PathVariable Long id, @RequestBody Map<String, Boolean> body) {
        Notice notice = requireExist(noticeMapper.selectById(id), "公告不存在");
        boolean top = Boolean.TRUE.equals(body.get("top"));
        notice.setTop(top);
        noticeMapper.updateById(notice);
        opLogService.record("公告管理", (top ? "置顶公告" : "取消置顶公告") + "（" + notice.getTitle() + "）");
        return Result.ok();
    }

    @DeleteMapping("/notices/{id}")
    public Result<Void> deleteNotice(@PathVariable Long id) {
        Notice notice = requireExist(noticeMapper.selectById(id), "公告不存在");
        noticeMapper.deleteById(id);
        opLogService.record("公告管理", "删除公告（" + notice.getTitle() + "）");
        return Result.ok();
    }

    // ==================== 轮播图管理 ====================

    @GetMapping("/banners")
    public Result<List<Banner>> banners() {
        return Result.ok(bannerMapper.selectList(new LambdaQueryWrapper<Banner>()
                .orderByAsc(Banner::getSort)));
    }

    @PostMapping("/banners")
    public Result<Banner> createBanner(@RequestBody Banner banner) {
        if (!StringUtils.hasText(banner.getStatus())) {
            banner.setStatus("已上线");
        }
        bannerMapper.insert(banner);
        opLogService.record("轮播图管理", "新增轮播图（" + banner.getTitle() + "）");
        return Result.ok(banner);
    }

    @PutMapping("/banners/{id}")
    public Result<Void> updateBanner(@PathVariable Long id, @RequestBody Banner banner) {
        requireExist(bannerMapper.selectById(id), "轮播图不存在");
        banner.setId(id);
        bannerMapper.updateById(banner);
        opLogService.record("轮播图管理", "编辑轮播图（" + banner.getTitle() + "）");
        return Result.ok();
    }

    /** 上线/下线，body: {status: 已上线|已下线} */
    @PutMapping("/banners/{id}/status")
    public Result<Void> bannerStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        Banner banner = requireExist(bannerMapper.selectById(id), "轮播图不存在");
        banner.setStatus(body.get("status"));
        bannerMapper.updateById(banner);
        opLogService.record("轮播图管理", ("已下线".equals(body.get("status")) ? "下线轮播图" : "上线轮播图")
                + "（" + banner.getTitle() + "）");
        return Result.ok();
    }

    @DeleteMapping("/banners/{id}")
    public Result<Void> deleteBanner(@PathVariable Long id) {
        Banner banner = requireExist(bannerMapper.selectById(id), "轮播图不存在");
        bannerMapper.deleteById(id);
        opLogService.record("轮播图管理", "删除轮播图（" + banner.getTitle() + "）");
        return Result.ok();
    }

    // ==================== 推荐中心 - 推荐教师 ====================

    @GetMapping("/recommend/teachers")
    public Result<List<RecommendTeacher>> recommendTeachers() {
        return Result.ok(recommendTeacherMapper.selectList(new LambdaQueryWrapper<RecommendTeacher>()
                .orderByAsc(RecommendTeacher::getSort)));
    }

    @PostMapping("/recommend/teachers")
    public Result<RecommendTeacher> createRecommendTeacher(@RequestBody RecommendTeacher item) {
        if (!StringUtils.hasText(item.getStatus())) {
            item.setStatus("推荐中");
        }
        recommendTeacherMapper.insert(item);
        opLogService.record("推荐中心", "新增推荐教师（" + item.getName() + "）");
        return Result.ok(item);
    }

    @PutMapping("/recommend/teachers/{id}")
    public Result<Void> updateRecommendTeacher(@PathVariable Long id, @RequestBody RecommendTeacher item) {
        requireExist(recommendTeacherMapper.selectById(id), "推荐教师不存在");
        item.setId(id);
        recommendTeacherMapper.updateById(item);
        opLogService.record("推荐中心", "编辑推荐教师（" + item.getName() + "）");
        return Result.ok();
    }

    /** 推荐/暂停，body: {status: 推荐中|已暂停} */
    @PutMapping("/recommend/teachers/{id}/status")
    public Result<Void> recommendTeacherStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        RecommendTeacher item = requireExist(recommendTeacherMapper.selectById(id), "推荐教师不存在");
        item.setStatus(body.get("status"));
        recommendTeacherMapper.updateById(item);
        opLogService.record("推荐中心", body.get("status") + "推荐教师（" + item.getName() + "）");
        return Result.ok();
    }

    @DeleteMapping("/recommend/teachers/{id}")
    public Result<Void> deleteRecommendTeacher(@PathVariable Long id) {
        RecommendTeacher item = requireExist(recommendTeacherMapper.selectById(id), "推荐教师不存在");
        recommendTeacherMapper.deleteById(id);
        opLogService.record("推荐中心", "移除推荐教师（" + item.getName() + "）");
        return Result.ok();
    }

    // ==================== 推荐中心 - 热门课程 ====================

    @GetMapping("/recommend/courses")
    public Result<List<RecommendCourse>> recommendCourses() {
        return Result.ok(recommendCourseMapper.selectList(new LambdaQueryWrapper<RecommendCourse>()
                .orderByAsc(RecommendCourse::getSort)));
    }

    @PostMapping("/recommend/courses")
    public Result<RecommendCourse> createRecommendCourse(@RequestBody RecommendCourse item) {
        if (!StringUtils.hasText(item.getStatus())) {
            item.setStatus("推荐中");
        }
        recommendCourseMapper.insert(item);
        opLogService.record("推荐中心", "新增热门课程（" + item.getName() + "）");
        return Result.ok(item);
    }

    @PutMapping("/recommend/courses/{id}")
    public Result<Void> updateRecommendCourse(@PathVariable Long id, @RequestBody RecommendCourse item) {
        requireExist(recommendCourseMapper.selectById(id), "热门课程不存在");
        item.setId(id);
        recommendCourseMapper.updateById(item);
        opLogService.record("推荐中心", "编辑热门课程（" + item.getName() + "）");
        return Result.ok();
    }

    /** 推荐/暂停，body: {status: 推荐中|已暂停} */
    @PutMapping("/recommend/courses/{id}/status")
    public Result<Void> recommendCourseStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        RecommendCourse item = requireExist(recommendCourseMapper.selectById(id), "热门课程不存在");
        item.setStatus(body.get("status"));
        recommendCourseMapper.updateById(item);
        opLogService.record("推荐中心", body.get("status") + "热门课程（" + item.getName() + "）");
        return Result.ok();
    }

    @DeleteMapping("/recommend/courses/{id}")
    public Result<Void> deleteRecommendCourse(@PathVariable Long id) {
        RecommendCourse item = requireExist(recommendCourseMapper.selectById(id), "热门课程不存在");
        recommendCourseMapper.deleteById(id);
        opLogService.record("推荐中心", "移除热门课程（" + item.getName() + "）");
        return Result.ok();
    }

    // ==================== 推荐中心 - 精选内容 ====================

    @GetMapping("/recommend/contents")
    public Result<List<RecommendContent>> recommendContents() {
        return Result.ok(recommendContentMapper.selectList(new LambdaQueryWrapper<RecommendContent>()
                .orderByAsc(RecommendContent::getSort)));
    }

    @PostMapping("/recommend/contents")
    public Result<RecommendContent> createRecommendContent(@RequestBody RecommendContent item) {
        if (!StringUtils.hasText(item.getStatus())) {
            item.setStatus("推荐中");
        }
        if (item.getViews() == null) {
            item.setViews(0);
        }
        recommendContentMapper.insert(item);
        opLogService.record("推荐中心", "新增精选内容（" + item.getTitle() + "）");
        return Result.ok(item);
    }

    @PutMapping("/recommend/contents/{id}")
    public Result<Void> updateRecommendContent(@PathVariable Long id, @RequestBody RecommendContent item) {
        requireExist(recommendContentMapper.selectById(id), "精选内容不存在");
        item.setId(id);
        recommendContentMapper.updateById(item);
        opLogService.record("推荐中心", "编辑精选内容（" + item.getTitle() + "）");
        return Result.ok();
    }

    /** 推荐/暂停，body: {status: 推荐中|已暂停} */
    @PutMapping("/recommend/contents/{id}/status")
    public Result<Void> recommendContentStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        RecommendContent item = requireExist(recommendContentMapper.selectById(id), "精选内容不存在");
        item.setStatus(body.get("status"));
        recommendContentMapper.updateById(item);
        opLogService.record("推荐中心", body.get("status") + "精选内容（" + item.getTitle() + "）");
        return Result.ok();
    }

    @DeleteMapping("/recommend/contents/{id}")
    public Result<Void> deleteRecommendContent(@PathVariable Long id) {
        RecommendContent item = requireExist(recommendContentMapper.selectById(id), "精选内容不存在");
        recommendContentMapper.deleteById(id);
        opLogService.record("推荐中心", "移除精选内容（" + item.getTitle() + "）");
        return Result.ok();
    }

    private <T> T requireExist(T entity, String message) {
        if (entity == null) {
            throw new BizException(message);
        }
        return entity;
    }
}
