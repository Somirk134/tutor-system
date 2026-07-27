package com.tutorlink.service;

import com.tutorlink.common.BizException;
import com.wechat.pay.java.core.RSAAutoCertificateConfig;
import com.wechat.pay.java.core.notification.NotificationParser;
import com.wechat.pay.java.core.notification.RequestParam;
import com.wechat.pay.java.service.payments.jsapi.JsapiServiceExtension;
import com.wechat.pay.java.service.payments.jsapi.model.Amount;
import com.wechat.pay.java.service.payments.jsapi.model.Payer;
import com.wechat.pay.java.service.payments.jsapi.model.PrepayRequest;
import com.wechat.pay.java.service.payments.jsapi.model.PrepayWithRequestPaymentResponse;
import com.wechat.pay.java.service.payments.jsapi.model.QueryOrderByOutTradeNoRequest;
import com.wechat.pay.java.service.payments.model.Transaction;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 微信支付（JSAPI）：统一下单 / 查单 / 回调验签
 * wechat.pay.enabled=true 且商户凭证填齐时生效；否则订单接口自动回落 mock 支付
 */
@Service
public class WxPayService {

    @Value("${wechat.pay.enabled:false}")
    private boolean enabled;
    @Value("${wechat.pay.mchid:}")
    private String mchid;
    @Value("${wechat.pay.api-v3-key:}")
    private String apiV3Key;
    @Value("${wechat.pay.merchant-serial-number:}")
    private String merchantSerialNumber;
    @Value("${wechat.pay.private-key-path:}")
    private String privateKeyPath;
    @Value("${wechat.pay.notify-url:}")
    private String notifyUrl;
    @Value("${wechat.miniapp.app-id:}")
    private String appId;

    /** SDK 客户端懒加载：首次下单时才连商户平台拉取平台证书，避免未配置时启动失败 */
    private volatile RSAAutoCertificateConfig config;
    private volatile JsapiServiceExtension jsapiService;
    private volatile NotificationParser notificationParser;

    /** 真实支付是否可用（开关开启且凭证填齐） */
    public boolean enabled() {
        return enabled
                && StringUtils.hasText(appId)
                && StringUtils.hasText(mchid)
                && StringUtils.hasText(apiV3Key)
                && StringUtils.hasText(merchantSerialNumber)
                && StringUtils.hasText(privateKeyPath);
    }

    /** JSAPI 统一下单，返回小程序 wx.requestPayment 所需参数 */
    public Map<String, Object> createJsapiPayment(String outTradeNo, String description, BigDecimal amountYuan, String openid) {
        ensureInit();
        PrepayRequest request = new PrepayRequest();
        request.setAppid(appId);
        request.setMchid(mchid);
        request.setDescription(description);
        request.setOutTradeNo(outTradeNo);
        // 回调地址必填：未配置公网地址时用占位符（本地开发靠支付后主动查单确认结果）
        request.setNotifyUrl(StringUtils.hasText(notifyUrl) ? notifyUrl : "https://tutorlink.example.com/api/mini/pay/notify");
        Amount amount = new Amount();
        amount.setTotal(amountYuan.multiply(BigDecimal.valueOf(100)).intValueExact());
        request.setAmount(amount);
        Payer payer = new Payer();
        payer.setOpenid(openid);
        request.setPayer(payer);
        try {
            PrepayWithRequestPaymentResponse resp = jsapiService.prepayWithRequestPayment(request);
            Map<String, Object> params = new LinkedHashMap<>();
            params.put("timeStamp", resp.getTimeStamp());
            params.put("nonceStr", resp.getNonceStr());
            params.put("package", resp.getPackageVal());
            params.put("signType", resp.getSignType());
            params.put("paySign", resp.getPaySign());
            return params;
        } catch (Exception e) {
            throw new BizException("微信下单失败：" + e.getMessage());
        }
    }

    /** 商户订单号查单，返回是否支付成功（本地无公网回调时的兜底确认手段） */
    public boolean isPaid(String outTradeNo) {
        ensureInit();
        QueryOrderByOutTradeNoRequest request = new QueryOrderByOutTradeNoRequest();
        request.setMchid(mchid);
        request.setOutTradeNo(outTradeNo);
        try {
            Transaction transaction = jsapiService.queryOrderByOutTradeNo(request);
            return transaction != null && Transaction.TradeStateEnum.SUCCESS == transaction.getTradeState();
        } catch (Exception e) {
            throw new BizException("微信查单失败：" + e.getMessage());
        }
    }

    /** 解析支付回调：验签+解密，支付成功返回商户订单号，否则返回 null */
    public String parsePaidNotify(String serialNumber, String nonce, String signature, String timestamp, String body) {
        ensureInit();
        RequestParam requestParam = new RequestParam.Builder()
                .serialNumber(serialNumber)
                .nonce(nonce)
                .signature(signature)
                .timestamp(timestamp)
                .body(body)
                .build();
        Transaction transaction = notificationParser.parse(requestParam, Transaction.class);
        if (transaction != null && Transaction.TradeStateEnum.SUCCESS == transaction.getTradeState()) {
            return transaction.getOutTradeNo();
        }
        return null;
    }

    private void ensureInit() {
        if (!enabled()) {
            throw new BizException("微信支付未启用，请先在 application.yml 填写商户凭证");
        }
        if (jsapiService != null) {
            return;
        }
        synchronized (this) {
            if (jsapiService != null) {
                return;
            }
            try {
                config = new RSAAutoCertificateConfig.Builder()
                        .merchantId(mchid)
                        .privateKeyFromPath(privateKeyPath)
                        .merchantSerialNumber(merchantSerialNumber)
                        .apiV3Key(apiV3Key)
                        .build();
                notificationParser = new NotificationParser(config);
                jsapiService = new JsapiServiceExtension.Builder().config(config).build();
            } catch (Exception e) {
                throw new BizException("微信支付初始化失败，请检查商户号/证书/APIv3密钥配置：" + e.getMessage());
            }
        }
    }
}
