package com.tutorlink.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tutorlink.common.Result;
import com.tutorlink.entity.Notice;
import com.tutorlink.entity.OrderInfo;
import com.tutorlink.entity.StatSnapshot;
import com.tutorlink.mapper.NoticeMapper;
import com.tutorlink.mapper.OrderInfoMapper;
import com.tutorlink.mapper.StatSnapshotMapper;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 数据概览
 */
@RestController
@RequestMapping("/dashboard")
@SaCheckPermission("dashboard")
public class DashboardController {

    @Resource
    private StatSnapshotMapper snapshotMapper;
    @Resource
    private NoticeMapper noticeMapper;
    @Resource
    private OrderInfoMapper orderMapper;

    /** 数据概览页聚合接口：一次性返回全部区块数据 */
    @GetMapping("/overview")
    public Result<Map<String, Object>> overview() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("statCards", snapshot("dashboard_stat_cards"));
        data.put("tradeTrend", snapshot("dashboard_trade_trend"));
        data.put("orderStatus", snapshot("dashboard_order_status"));
        data.put("userGrowth", snapshot("dashboard_user_growth"));
        data.put("hotCourses", snapshot("dashboard_hot_courses"));
        data.put("todoItems", snapshot("dashboard_todo_items"));
        data.put("platformStats", snapshot("dashboard_platform_stats"));
        data.put("notices", buildNotices());
        data.put("latestOrders", buildLatestOrders());
        return Result.ok(data);
    }

    private Object snapshot(String key) {
        StatSnapshot snapshot = snapshotMapper.selectById(key);
        return snapshot == null ? null : snapshot.getDataJson();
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
