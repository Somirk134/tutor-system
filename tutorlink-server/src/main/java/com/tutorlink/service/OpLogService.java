package com.tutorlink.service;

import cn.dev33.satoken.stp.StpUtil;
import com.tutorlink.entity.SysAdmin;
import com.tutorlink.entity.SysOperationLog;
import com.tutorlink.mapper.SysAdminMapper;
import com.tutorlink.mapper.SysOperationLogMapper;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 操作日志记录（审核、退款、提现、发布等关键操作调用）
 */
@Service
public class OpLogService {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Resource
    private SysOperationLogMapper logMapper;
    @Resource
    private SysAdminMapper adminMapper;

    public void record(String module, String action) {
        SysOperationLog log = new SysOperationLog();
        log.setModule(module);
        log.setAction(action);
        log.setTime(LocalDateTime.now().format(FMT));
        log.setOperator(currentOperator());
        log.setIp(currentIp());
        logMapper.insert(log);
    }

    private String currentOperator() {
        try {
            SysAdmin admin = adminMapper.selectById(StpUtil.getLoginIdAsLong());
            return admin != null ? admin.getName() : "未知";
        } catch (Exception e) {
            return "未知";
        }
    }

    private String currentIp() {
        try {
            ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attrs != null) {
                HttpServletRequest request = attrs.getRequest();
                return request.getRemoteAddr();
            }
        } catch (Exception ignored) {
        }
        return "";
    }
}
