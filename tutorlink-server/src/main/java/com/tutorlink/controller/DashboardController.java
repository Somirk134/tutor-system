package com.tutorlink.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tutorlink.common.Result;
import com.tutorlink.entity.CourseAudit;
import com.tutorlink.entity.Notice;
import com.tutorlink.entity.OrderInfo;
import com.tutorlink.entity.Refund;
import com.tutorlink.entity.Review;
import com.tutorlink.entity.StatSnapshot;
import com.tutorlink.entity.TeacherAudit;
import com.tutorlink.entity.Withdrawal;
import com.tutorlink.mapper.CourseAuditMapper;
import com.tutorlink.mapper.NoticeMapper;
import com.tutorlink.mapper.OrderInfoMapper;
import com.tutorlink.mapper.RefundMapper;
import com.tutorlink.mapper.ReviewMapper;
import com.tutorlink.mapper.StatSnapshotMapper;
import com.tutorlink.mapper.TeacherAuditMapper;
import com.tutorlink.mapper.WithdrawalMapper;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 数据概览
 */
@RestController
@RequestMapping("/admin/dashboard")
@SaCheckPermission("dashboard")
public class DashboardController {

    @Resource
    private StatSnapshotMapper snapshotMapper;
    @Resource
    private NoticeMapper noticeMapper;
    @Resource
    private OrderInfoMapper orderMapper;
    @Resource
    private TeacherAuditMapper teacherAuditMapper;
    @Resource
    private CourseAuditMapper courseAuditMapper;
    @Resource
    private RefundMapper refundMapper;
    @Resource
    private ReviewMapper reviewMapper;
    @Resource
    private WithdrawalMapper withdrawalMapper;

    /** 数据概览页聚合接口：一次性返回全部区块数据 */
    @GetMapping("/overview")
    public Result<Map<String, Object>> overview() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("statCards", snapshot("dashboard_stat_cards"));
        data.put("tradeTrend", snapshot("dashboard_trade_trend"));
        data.put("orderStatus", snapshot("dashboard_order_status"));
        data.put("userGrowth", snapshot("dashboard_user_growth"));
        data.put("hotCourses", snapshot("dashboard_hot_courses"));
        data.put("todoItems", buildTodoItems());
        data.put("platformStats", snapshot("dashboard_platform_stats"));
        data.put("notices", buildNotices());
        data.put("latestOrders", buildLatestOrders());
        return Result.ok(data);
    }

    /** 交易金额趋势：按区间返回 {dates, values}，range=today/7d/30d */
    @GetMapping("/trade-trend")
    public Result<Object> tradeTrend(@RequestParam(defaultValue = "7d") String range) {
        String key = switch (range) {
            case "today" -> "dashboard_trade_trend_today";
            case "30d" -> "dashboard_trade_trend_30d";
            default -> "dashboard_trade_trend";
        };
        return Result.ok(snapshot(key));
    }

    /** 顶栏通知汇总：待办提醒 + 最新评价消息 + 最新公告 */
    @GetMapping("/notifications")
    public Result<Map<String, Object>> notifications() {
        List<Map<String, Object>> todos = buildTodoItems();
        long todoTotal = todos.stream().mapToLong(t -> ((Number) t.get("count")).longValue()).sum();

        List<Map<String, Object>> messages = new ArrayList<>();
        for (Review r : reviewMapper.selectList(new LambdaQueryWrapper<Review>()
                .orderByDesc(Review::getTime).last("LIMIT 5"))) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("title", r.getUser() + " 评价了「" + r.getCourse() + "」");
            item.put("desc", r.getRating() + "星 · " + r.getContent());
            item.put("time", r.getTime());
            messages.add(item);
        }

        List<Map<String, Object>> notices = new ArrayList<>();
        for (Notice n : noticeMapper.selectList(new LambdaQueryWrapper<Notice>()
                .eq(Notice::getStatus, "已发布")
                .orderByDesc(Notice::getTop)
                .orderByDesc(Notice::getPublishTime)
                .last("LIMIT 5"))) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("title", n.getTitle());
            item.put("top", Boolean.TRUE.equals(n.getTop()));
            String time = n.getPublishTime();
            item.put("time", time != null && time.length() >= 10 ? time.substring(0, 10) : time);
            notices.add(item);
        }

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("todos", todos);
        data.put("todoTotal", todoTotal);
        data.put("messages", messages);
        data.put("notices", notices);
        return Result.ok(data);
    }

    private Object snapshot(String key) {
        StatSnapshot snapshot = snapshotMapper.selectById(key);
        return snapshot == null ? null : snapshot.getDataJson();
    }

    /** 待处理事项：实时统计各业务表待处理数量，输出 {label, icon, count, path} */
    private List<Map<String, Object>> buildTodoItems() {
        List<Map<String, Object>> list = new ArrayList<>();
        list.add(todo("教师认证审核", "UserFilled", "/user/teacher",
                teacherAuditMapper.selectCount(new LambdaQueryWrapper<TeacherAudit>().eq(TeacherAudit::getStatus, "待审核"))));
        list.add(todo("课程审核", "Notebook", "/course/audit",
                courseAuditMapper.selectCount(new LambdaQueryWrapper<CourseAudit>().eq(CourseAudit::getStatus, "待审核"))));
        list.add(todo("退款申请", "RefreshLeft", "/order/refund",
                refundMapper.selectCount(new LambdaQueryWrapper<Refund>().eq(Refund::getStatus, "待审核"))));
        list.add(todo("投诉处理", "Warning", "/order/review",
                reviewMapper.selectCount(new LambdaQueryWrapper<Review>().eq(Review::getStatus, "已标记"))));
        list.add(todo("提现审核", "Wallet", "/finance/withdraw",
                withdrawalMapper.selectCount(new LambdaQueryWrapper<Withdrawal>().eq(Withdrawal::getStatus, "待审核"))));
        return list;
    }

    private Map<String, Object> todo(String label, String icon, String path, Long count) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("label", label);
        item.put("icon", icon);
        item.put("count", count == null ? 0 : count);
        item.put("path", path);
        return item;
    }

    /** 系统公告：置顶优先 + 发布时间倒序，取 5 条，输出 {top, dot?, title, date} */
    private List<Map<String, Object>> buildNotices() {
        List<Notice> notices = noticeMapper.selectList(new LambdaQueryWrapper<Notice>()
                .eq(Notice::getStatus, "已发布")
                .orderByDesc(Notice::getTop)
                .orderByDesc(Notice::getPublishTime)
                .last("LIMIT 5"));
        List<Map<String, Object>> list = new ArrayList<>();
        int normalIdx = 0;
        for (Notice n : notices) {
            Map<String, Object> item = new LinkedHashMap<>();
            boolean top = Boolean.TRUE.equals(n.getTop());
            item.put("top", top);
            if (!top) {
                // 非置顶公告：最近两条红点，其余灰点（与 mock 展示一致）
                item.put("dot", normalIdx < 2 ? "#f04c4c" : "#c0c4cc");
                normalIdx++;
            }
            item.put("title", n.getTitle());
            String time = n.getPublishTime();
            item.put("date", time != null && time.length() >= 10 ? time.substring(0, 10) : time);
            list.add(item);
        }
        return list;
    }

    /** 最新订单：按创建时间倒序取 5 条，输出 {orderNo, student, teacher, course, amount, status, time} */
    private List<Map<String, Object>> buildLatestOrders() {
        List<OrderInfo> orders = orderMapper.selectList(new LambdaQueryWrapper<OrderInfo>()
                .orderByDesc(OrderInfo::getCreateTime)
                .last("LIMIT 5"));
        List<Map<String, Object>> list = new ArrayList<>();
        for (OrderInfo o : orders) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("orderNo", o.getOrderNo());
            item.put("student", o.getStudent());
            item.put("teacher", o.getTeacher());
            item.put("course", o.getCourse());
            item.put("amount", o.getAmount());
            item.put("status", o.getStatus());
            item.put("time", o.getCreateTime());
            list.add(item);
        }
        return list;
    }
}
