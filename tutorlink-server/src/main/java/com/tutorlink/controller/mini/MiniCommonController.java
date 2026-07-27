package com.tutorlink.controller.mini;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tutorlink.common.BizException;
import com.tutorlink.common.Result;
import com.tutorlink.entity.TeacherAudit;
import com.tutorlink.mapper.TeacherAuditMapper;
import com.tutorlink.service.FileStorageService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 小程序端 通用接口：教师入驻申请（对接管理后台 teacher_audit 审核）、文件上传（MinIO）
 */
@RestController
@RequestMapping("/mini/common")
public class MiniCommonController {

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Resource
    private TeacherAuditMapper teacherAuditMapper;

    @Resource
    private FileStorageService fileStorageService;

    /** 文件上传（作业附件/课程封面/头像），存入 MinIO 后返回公开访问 URL */
    @PostMapping("/upload")
    public Result<Map<String, Object>> upload(@RequestParam("file") MultipartFile file,
                                              @RequestParam(value = "dir", defaultValue = "common") String dir) {
        MiniAuthHelper.currentUserId();
        String url = fileStorageService.upload(file, dir);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("url", url);
        data.put("name", file.getOriginalFilename());
        return Result.ok(data);
    }

    /** 提交教师入驻申请，进入管理后台教师认证审核队列；待审核/已通过阻断重复提交，待补充时更新原申请重新送审 */
    @PostMapping("/teacher-apply")
    public Result<Map<String, Object>> submitApply(@RequestBody Map<String, Object> body) {
        Long userId = MiniAuthHelper.currentUserId();
        TeacherAudit last = teacherAuditMapper.selectOne(new LambdaQueryWrapper<TeacherAudit>()
                .eq(TeacherAudit::getWxUserId, userId)
                .orderByDesc(TeacherAudit::getId)
                .last("LIMIT 1"));
        if (last != null && "待审核".equals(last.getStatus())) {
            throw new BizException("已有申请正在审核中，请耐心等待");
        }
        if (last != null && "已通过".equals(last.getStatus())) {
            throw new BizException("您已通过教师认证，无需重复申请");
        }
        boolean resubmit = last != null && "待补充".equals(last.getStatus());
        TeacherAudit audit = resubmit ? last : new TeacherAudit();
        audit.setName(str(body, "name", "微信用户"));
        audit.setPhone(str(body, "phone", ""));
        audit.setIdCard(str(body, "idCard", ""));
        audit.setSchool(str(body, "school", ""));
        audit.setEducation(str(body, "education", ""));
        audit.setMajor(str(body, "major", ""));
        audit.setCertificates(strList(body.get("certificates")));
        audit.setExperience(str(body, "experience", ""));
        audit.setHonors(strList(body.get("honors")));
        audit.setSubmitTime(LocalDateTime.now().format(TIME_FMT));
        audit.setStatus("待审核");
        audit.setRemark("");
        audit.setWxUserId(userId);
        if (resubmit) {
            teacherAuditMapper.updateById(audit);
        } else {
            teacherAuditMapper.insert(audit);
        }

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("auditId", audit.getId());
        data.put("status", audit.getStatus());
        return Result.ok(data);
    }

    /** 查询当前用户最近一次入驻申请进度 */
    @GetMapping("/teacher-apply/progress")
    public Result<Map<String, Object>> applyProgress() {
        Long userId = MiniAuthHelper.currentUserId();
        TeacherAudit audit = teacherAuditMapper.selectOne(new LambdaQueryWrapper<TeacherAudit>()
                .eq(TeacherAudit::getWxUserId, userId)
                .orderByDesc(TeacherAudit::getId)
                .last("LIMIT 1"));
        Map<String, Object> data = new LinkedHashMap<>();
        if (audit == null) {
            data.put("status", "未提交");
        } else {
            data.put("auditId", audit.getId());
            data.put("status", audit.getStatus());
            data.put("submitTime", audit.getSubmitTime());
            data.put("remark", audit.getRemark());
        }
        return Result.ok(data);
    }

    private String str(Map<String, Object> body, String key, String def) {
        Object v = body.get(key);
        return v == null || String.valueOf(v).isEmpty() ? def : String.valueOf(v);
    }

    @SuppressWarnings("unchecked")
    private List<String> strList(Object v) {
        return v instanceof List ? (List<String>) v : List.of();
    }
}
