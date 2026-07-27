package com.tutorlink.controller.mini;

import com.tutorlink.entity.OrderInfo;
import com.tutorlink.mapper.OrderInfoMapper;
import com.tutorlink.service.WxPayService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.annotation.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

/**
 * 微信支付结果回调（免登录，验签保证安全）
 * 本地开发无公网地址时不会被调用，支付结果由前端 pay-confirm 主动查单兜底
 */
@RestController
@RequestMapping("/mini/pay")
public class MiniPayNotifyController {

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Resource
    private WxPayService wxPayService;
    @Resource
    private OrderInfoMapper orderInfoMapper;

    /** 支付成功通知：验签+解密后按商户订单号推进订单状态，响应非 2xx 时微信会重试 */
    @PostMapping("/notify")
    public ResponseEntity<Map<String, String>> payNotify(
            @RequestHeader("Wechatpay-Serial") String serialNumber,
            @RequestHeader("Wechatpay-Nonce") String nonce,
            @RequestHeader("Wechatpay-Signature") String signature,
            @RequestHeader("Wechatpay-Timestamp") String timestamp,
            @RequestBody String body) {
        try {
            String outTradeNo = wxPayService.parsePaidNotify(serialNumber, nonce, signature, timestamp, body);
            if (outTradeNo != null) {
                OrderInfo order = orderInfoMapper.selectOne(new LambdaQueryWrapper<OrderInfo>()
                        .eq(OrderInfo::getOrderNo, outTradeNo).last("LIMIT 1"));
                // 幂等：仅待支付订单推进状态，重复通知直接返回成功
                if (order != null && "待支付".equals(order.getStatus())) {
                    order.setStatus("待确认");
                    order.setPayWay("微信支付");
                    order.setPayTime(LocalDateTime.now().format(TIME_FMT));
                    orderInfoMapper.updateById(order);
                }
            }
            return ResponseEntity.ok(Map.of("code", "SUCCESS", "message", "成功"));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("code", "FAIL", "message", "处理失败"));
        }
    }
}
