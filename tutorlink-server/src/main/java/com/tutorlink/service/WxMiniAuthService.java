package com.tutorlink.service;

import cn.dev33.satoken.secure.SaSecureUtil;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tutorlink.common.BizException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

/**
 * 微信小程序登录：code2Session 换取 openid
 * 未配置 AppID/AppSecret 时回落 mock 模式（code 取 md5 生成 openid），保证本地演示可用
 */
@Service
public class WxMiniAuthService {

    private static final String CODE2SESSION_URL = "https://api.weixin.qq.com/sns/jscode2session";
    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    @Value("${wechat.miniapp.app-id:}")
    private String appId;
    @Value("${wechat.miniapp.app-secret:}")
    private String appSecret;

    /** 是否已配置小程序凭证（决定走真实 code2Session 还是 mock） */
    public boolean realLoginEnabled() {
        return StringUtils.hasText(appId) && StringUtils.hasText(appSecret);
    }

    public String getAppId() {
        return appId;
    }

    /** code 换 openid：已配置凭证走微信服务器，否则生成 mock openid（同一 code 幂等） */
    public String resolveOpenid(String code) {
        if (!realLoginEnabled()) {
            return "mock-" + SaSecureUtil.md5(code).substring(0, 16);
        }
        String url = CODE2SESSION_URL + "?appid=" + encode(appId)
                + "&secret=" + encode(appSecret)
                + "&js_code=" + encode(code)
                + "&grant_type=authorization_code";
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                    .timeout(Duration.ofSeconds(5))
                    .GET()
                    .build();
            HttpResponse<String> response = HTTP.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            JsonNode node = MAPPER.readTree(response.body());
            int errcode = node.path("errcode").asInt(0);
            if (errcode != 0) {
                throw new BizException("微信登录失败(" + errcode + ")：" + node.path("errmsg").asText(""));
            }
            String openid = node.path("openid").asText("");
            if (openid.isEmpty()) {
                throw new BizException("微信登录失败：未获取到 openid");
            }
            return openid;
        } catch (BizException e) {
            throw e;
        } catch (Exception e) {
            throw new BizException("微信登录失败：无法连接微信服务器");
        }
    }

    private String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
