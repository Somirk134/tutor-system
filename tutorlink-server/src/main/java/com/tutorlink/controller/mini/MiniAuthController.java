package com.tutorlink.controller.mini;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tutorlink.common.BizException;
import com.tutorlink.common.Result;
import com.tutorlink.entity.WxUser;
import com.tutorlink.entity.WxUserIdentity;
import com.tutorlink.mapper.WxUserIdentityMapper;
import com.tutorlink.mapper.WxUserMapper;
import com.tutorlink.service.WxMiniAuthService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 小程序端 认证与身份
 * 微信登录：已配置 AppID/AppSecret 时走真实 code2Session，否则回落 mock（code 取 md5 生成 openid）
 */
@RestController
@RequestMapping("/mini/auth")
public class MiniAuthController {

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /** mock 身份绑定：新用户开通身份时统一关联的演示业务账号 */
    private static final long MOCK_PARENT_ID = 1L;
    private static final long MOCK_TEACHER_ID = 1L;
    private static final long MOCK_STUDENT_ID = 1L;

    @Resource
    private WxUserMapper wxUserMapper;
    @Resource
    private WxUserIdentityMapper identityMapper;
    @Resource
    private WxMiniAuthService wxMiniAuthService;

    /** 微信登录：code -> openid（真实/mock 由凭证配置决定），注册/查找用户并颁发 satoken */
    @PostMapping("/wx-login")
    public Result<Map<String, Object>> wxLogin(@RequestBody Map<String, String> body) {
        String code = body.get("code");
        if (code == null || code.isEmpty()) {
            throw new BizException("缺少登录凭证 code");
        }
        String openid = wxMiniAuthService.resolveOpenid(code);
        WxUser user = wxUserMapper.selectOne(new LambdaQueryWrapper<WxUser>()
                .eq(WxUser::getOpenid, openid));
        if (user == null) {
            user = new WxUser();
            user.setOpenid(openid);
            user.setNickname("微信用户");
            user.setAvatar("");
            user.setPhone("");
            user.setRole("");
            user.setCreateTime(LocalDateTime.now().format(TIME_FMT));
            wxUserMapper.insert(user);
        }
        String token = MiniAuthHelper.login(user.getId());

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("token", token);
        data.put("user", buildUserInfo(user));
        data.put("identities", listRoles(user.getId()));
        return Result.ok(data);
    }

    /** 当前用户已开通的身份列表 */
    @GetMapping("/identities")
    public Result<List<Map<String, Object>>> identities() {
        Long userId = MiniAuthHelper.currentUserId();
        List<WxUserIdentity> list = identityMapper.selectList(new LambdaQueryWrapper<WxUserIdentity>()
                .eq(WxUserIdentity::getUserId, userId));
        List<Map<String, Object>> result = new ArrayList<>();
        for (WxUserIdentity identity : list) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("role", identity.getRole());
            item.put("refId", identity.getRefId());
            result.add(item);
        }
        return Result.ok(result);
    }

    /**
     * 选择/开通身份：roles 传身份数组（首次多选），未开通的身份自动绑定演示业务账号；
     * currentRole 为本次选定的当前身份
     */
    @PostMapping("/choose-identity")
    public Result<Map<String, Object>> chooseIdentity(@RequestBody Map<String, Object> body) {
        Long userId = MiniAuthHelper.currentUserId();
        @SuppressWarnings("unchecked")
        List<String> roles = (List<String>) body.get("roles");
        String currentRole = (String) body.get("currentRole");
        if (roles == null || roles.isEmpty()) {
            throw new BizException("请至少选择一个身份");
        }
        for (String role : roles) {
            if (!"parent".equals(role) && !"teacher".equals(role) && !"student".equals(role)) {
                throw new BizException("身份类型不合法：" + role);
            }
            bindIdentityIfAbsent(userId, role);
        }
        if (currentRole == null || currentRole.isEmpty()) {
            currentRole = roles.get(0);
        }
        WxUser user = wxUserMapper.selectById(userId);
        user.setRole(currentRole);
        wxUserMapper.updateById(user);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("user", buildUserInfo(user));
        data.put("identities", listRoles(userId));
        return Result.ok(data);
    }

    /** 家长的孩子列表 */
    @GetMapping("/children")
    public Result<Map<String, Object>> children() {
        WxUserIdentity parent = parentIdentity(MiniAuthHelper.currentUserId());
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("children", parent.getChildren() == null ? List.of() : parent.getChildren());
        data.put("currentStudentId", parent.getCurrentStudentId());
        return Result.ok(data);
    }

    /** 家长切换当前孩子 */
    @PostMapping("/choose-child")
    public Result<Void> chooseChild(@RequestBody Map<String, Object> body) {
        Object studentId = body.get("studentId");
        if (studentId == null) {
            throw new BizException("缺少 studentId");
        }
        WxUserIdentity parent = parentIdentity(MiniAuthHelper.currentUserId());
        parent.setCurrentStudentId(Long.parseLong(String.valueOf(studentId)));
        identityMapper.updateById(parent);
        return Result.ok();
    }

    /** 退出登录 */
    @PostMapping("/logout")
    public Result<Void> logout() {
        StpUtil.logout();
        return Result.ok();
    }

    /** 当前登录用户信息 */
    @GetMapping("/info")
    public Result<Map<String, Object>> info() {
        WxUser user = wxUserMapper.selectById(MiniAuthHelper.currentUserId());
        if (user == null) {
            throw new BizException(401, "登录信息已失效");
        }
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("user", buildUserInfo(user));
        data.put("identities", listRoles(user.getId()));
        return Result.ok(data);
    }

    private void bindIdentityIfAbsent(Long userId, String role) {
        Long count = identityMapper.selectCount(new LambdaQueryWrapper<WxUserIdentity>()
                .eq(WxUserIdentity::getUserId, userId)
                .eq(WxUserIdentity::getRole, role));
        if (count != null && count > 0) {
            return;
        }
        WxUserIdentity identity = new WxUserIdentity();
        identity.setUserId(userId);
        identity.setRole(role);
        identity.setCreateTime(LocalDateTime.now().format(TIME_FMT));
        switch (role) {
            case "parent" -> {
                identity.setRefId(MOCK_PARENT_ID);
                // 演示孩子列表，与种子家长账号保持一致
                identity.setChildren(List.of(
                        new LinkedHashMap<>(Map.of("studentId", 1, "name", "张小明", "grade", "初中二年级")),
                        new LinkedHashMap<>(Map.of("studentId", 9, "name", "李小美", "grade", "小学五年级"))
                ));
                identity.setCurrentStudentId(MOCK_STUDENT_ID);
            }
            case "teacher" -> identity.setRefId(MOCK_TEACHER_ID);
            case "student" -> identity.setRefId(MOCK_STUDENT_ID);
            default -> throw new BizException("身份类型不合法：" + role);
        }
        identityMapper.insert(identity);
    }

    private WxUserIdentity parentIdentity(Long userId) {
        WxUserIdentity parent = identityMapper.selectOne(new LambdaQueryWrapper<WxUserIdentity>()
                .eq(WxUserIdentity::getUserId, userId)
                .eq(WxUserIdentity::getRole, "parent"));
        if (parent == null) {
            throw new BizException("尚未开通家长身份");
        }
        return parent;
    }

    private List<String> listRoles(Long userId) {
        return identityMapper.selectList(new LambdaQueryWrapper<WxUserIdentity>()
                        .eq(WxUserIdentity::getUserId, userId))
                .stream().map(WxUserIdentity::getRole).toList();
    }

    private Map<String, Object> buildUserInfo(WxUser user) {
        Map<String, Object> info = new LinkedHashMap<>();
        info.put("id", user.getId());
        info.put("nickname", user.getNickname());
        info.put("avatar", user.getAvatar());
        info.put("phone", user.getPhone());
        info.put("role", user.getRole());
        return info;
    }
}
