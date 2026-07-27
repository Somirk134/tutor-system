package com.tutorlink.config;

import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.router.SaRouter;
import cn.dev33.satoken.stp.StpUtil;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Sa-Token 登录拦截 + 跨域配置（放开前端 http://localhost:5173）
 */
@Configuration
public class SaTokenConfig implements WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 除登录接口外，其余接口均需登录（管理端 /admin/**、小程序端 /mini/**）；支付回调由微信服务器调用，靠验签鉴权
        registry.addInterceptor(new SaInterceptor(handle -> {
                    StpUtil.checkLogin();
                    // 管理端按模块权限码校验（sys_role.perms，超管 "*" 通配；/admin/auth/** 为登录态公共接口不限）
                    SaRouter.match("/admin/dashboard/**", r -> StpUtil.checkPermission("dashboard"));
                    SaRouter.match("/admin/users/**", r -> StpUtil.checkPermission("user"));
                    SaRouter.match("/admin/courses/**", r -> StpUtil.checkPermission("course"));
                    SaRouter.match("/admin/orders/**", r -> StpUtil.checkPermission("order"));
                    SaRouter.match("/admin/teaching/**", r -> StpUtil.checkPermission("teaching"));
                    SaRouter.match("/admin/finance/**", r -> StpUtil.checkPermission("finance"));
                    SaRouter.match("/admin/content/**", r -> StpUtil.checkPermission("content"));
                    SaRouter.match("/admin/system/**", r -> StpUtil.checkPermission("system"));
                }))
                .addPathPatterns("/**")
                .excludePathPatterns("/admin/auth/login", "/mini/auth/**", "/mini/pay/notify");
    }

    @Bean
    public FilterRegistrationBean<CorsFilter> corsFilter() {
        CorsConfiguration config = new CorsConfiguration();
        config.addAllowedOrigin("http://localhost:5173");
        config.setAllowCredentials(true);
        config.addAllowedHeader("*");
        config.addAllowedMethod("*");
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        // 最高优先级，保证预检请求在登录拦截前放行
        FilterRegistrationBean<CorsFilter> bean = new FilterRegistrationBean<>(new CorsFilter(source));
        bean.setOrder(Ordered.HIGHEST_PRECEDENCE);
        return bean;
    }
}
