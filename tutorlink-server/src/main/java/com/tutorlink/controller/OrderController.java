package com.tutorlink.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tutorlink.common.BizException;
import com.tutorlink.common.PageResult;
import com.tutorlink.common.Result;
import com.tutorlink.entity.OrderInfo;
import com.tutorlink.entity.Refund;
import com.tutorlink.entity.Review;
import com.tutorlink.mapper.OrderInfoMapper;
import com.tutorlink.mapper.RefundMapper;
import com.tutorlink.mapper.ReviewMapper;
import com.tutorlink.service.OpLogService;
import jakarta.annotation.Resource;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 订单管理：订单 / 评价 / 退款
 */
@RestController
@RequestMapping("/admin/orders")
@SaCheckPermission("order")
public class OrderController {

    @Resource
    private OrderInfoMapper orderMapper;
    @Resource
    private ReviewMapper reviewMapper;
    @Resource
    private RefundMapper refundMapper;
    @Resource
    private OpLogService opLogService;

    // ==================== 订单管理 ====================

    @GetMapping
    public Result<PageResult<OrderInfo>> list(@RequestParam(defaultValue = "1") long page,
                                              @RequestParam(defaultValue = "10") long pageSize,
                                              @RequestParam(required = false) String keyword,
                                              @RequestParam(required = false) String status) {
        LambdaQueryWrapper<OrderInfo> qw = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            qw.and(w -> w.like(OrderInfo::getOrderNo, keyword)
                    .or().like(OrderInfo::getStudent, keyword)
                    .or().like(OrderInfo::getTeacher, keyword)
                    .or().like(OrderInfo::getCourse, keyword));
        }
        qw.eq(StringUtils.hasText(status) && !"全部".equals(status), OrderInfo::getStatus, status)
                .orderByDesc(OrderInfo::getCreateTime);
        return Result.ok(PageResult.of(orderMapper.selectPage(new Page<>(page, pageSize), qw)));
    }

    @GetMapping("/{id}")
    public Result<OrderInfo> detail(@PathVariable Long id) {
        return Result.ok(orderMapper.selectById(id));
    }

    /** 取消订单（待支付订单关闭） */
    @PostMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id) {
        OrderInfo order = requireExist(orderMapper.selectById(id), "订单不存在");
        order.setStatus("已取消");
        orderMapper.updateById(order);
        opLogService.record("订单管理", "取消订单（" + order.getOrderNo() + "）");
        return Result.ok();
    }

    // ==================== 评价管理 ====================

    @GetMapping("/reviews")
    public Result<PageResult<Review>> reviews(@RequestParam(defaultValue = "1") long page,
                                              @RequestParam(defaultValue = "10") long pageSize,
                                              @RequestParam(required = false) String keyword,
                                              @RequestParam(required = false) Integer rating,
                                              @RequestParam(required = false) String status) {
        LambdaQueryWrapper<Review> qw = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            qw.and(w -> w.like(Review::getUser, keyword)
                    .or().like(Review::getTeacher, keyword)
                    .or().like(Review::getContent, keyword));
        }
        qw.eq(rating != null, Review::getRating, rating)
                .eq(StringUtils.hasText(status), Review::getStatus, status)
                .orderByDesc(Review::getTime);
        return Result.ok(PageResult.of(reviewMapper.selectPage(new Page<>(page, pageSize), qw)));
    }

    /** 标记/取消标记违规评价，body: {status: 正常|已标记} */
    @PutMapping("/reviews/{id}/status")
    public Result<Void> reviewStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        Review review = requireExist(reviewMapper.selectById(id), "评价不存在");
        review.setStatus(body.get("status"));
        reviewMapper.updateById(review);
        opLogService.record("评价管理", ("已标记".equals(body.get("status")) ? "标记违规评价" : "恢复评价")
                + "（" + review.getUser() + " -> " + review.getTeacher() + "）");
        return Result.ok();
    }

    @DeleteMapping("/reviews/{id}")
    public Result<Void> deleteReview(@PathVariable Long id) {
        Review review = requireExist(reviewMapper.selectById(id), "评价不存在");
        reviewMapper.deleteById(id);
        opLogService.record("评价管理", "删除评价（" + review.getUser() + " -> " + review.getTeacher() + "）");
        return Result.ok();
    }

    // ==================== 退款管理 ====================

    @GetMapping("/refunds")
    public Result<PageResult<Refund>> refunds(@RequestParam(defaultValue = "1") long page,
                                              @RequestParam(defaultValue = "10") long pageSize,
                                              @RequestParam(required = false) String keyword,
                                              @RequestParam(required = false) String status) {
        LambdaQueryWrapper<Refund> qw = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            qw.and(w -> w.like(Refund::getRefundNo, keyword)
                    .or().like(Refund::getOrderNo, keyword)
                    .or().like(Refund::getUser, keyword));
        }
        qw.eq(StringUtils.hasText(status), Refund::getStatus, status)
                .orderByDesc(Refund::getApplyTime);
        return Result.ok(PageResult.of(refundMapper.selectPage(new Page<>(page, pageSize), qw)));
    }

    /** 同意退款：待审核 -> 已同意 */
    @PostMapping("/refunds/{id}/approve")
    public Result<Void> approveRefund(@PathVariable Long id, @RequestBody(required = false) Map<String, String> body) {
        Refund refund = requireExist(refundMapper.selectById(id), "退款申请不存在");
        refund.setStatus("已同意");
        refund.setRemark(body == null ? "" : body.getOrDefault("remark", ""));
        refundMapper.updateById(refund);
        opLogService.record("退款管理", "同意退款申请（" + refund.getRefundNo() + "）");
        return Result.ok();
    }

    /** 拒绝退款：关联订单恢复进行中 */
    @PostMapping("/refunds/{id}/reject")
    public Result<Void> rejectRefund(@PathVariable Long id, @RequestBody(required = false) Map<String, String> body) {
        Refund refund = requireExist(refundMapper.selectById(id), "退款申请不存在");
        refund.setStatus("已拒绝");
        refund.setRemark(body == null ? "" : body.getOrDefault("remark", ""));
        refundMapper.updateById(refund);
        syncOrderStatus(refund.getOrderNo(), "进行中");
        opLogService.record("退款管理", "拒绝退款申请（" + refund.getRefundNo() + "）");
        return Result.ok();
    }

    /** 确认退款完成：已同意 -> 已退款，关联订单置为已取消 */
    @PostMapping("/refunds/{id}/complete")
    public Result<Void> completeRefund(@PathVariable Long id) {
        Refund refund = requireExist(refundMapper.selectById(id), "退款申请不存在");
        if (!"已同意".equals(refund.getStatus())) {
            throw new BizException("仅已同意的退款申请可确认退款");
        }
        refund.setStatus("已退款");
        refundMapper.updateById(refund);
        syncOrderStatus(refund.getOrderNo(), "已取消");
        opLogService.record("退款管理", "确认退款完成（" + refund.getRefundNo() + "）");
        return Result.ok();
    }

    private void syncOrderStatus(String orderNo, String status) {
        OrderInfo order = orderMapper.selectOne(new LambdaQueryWrapper<OrderInfo>()
                .eq(OrderInfo::getOrderNo, orderNo).last("LIMIT 1"));
        if (order != null) {
            order.setStatus(status);
            orderMapper.updateById(order);
        }
    }

    private <T> T requireExist(T entity, String message) {
        if (entity == null) {
            throw new BizException(message);
        }
        return entity;
    }
}
