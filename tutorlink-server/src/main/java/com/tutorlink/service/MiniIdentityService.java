package com.tutorlink.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tutorlink.common.BizException;
import com.tutorlink.entity.WxUserIdentity;
import com.tutorlink.mapper.WxUserIdentityMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

/**
 * 小程序用户身份解析：根据当前登录用户与身份取对应业务主键
 */
@Service
public class MiniIdentityService {

    @Resource
    private WxUserIdentityMapper identityMapper;

    /** 当前用户指定身份的绑定记录，未开通抛业务异常 */
    public WxUserIdentity identityOf(Long userId, String role) {
        WxUserIdentity identity = identityMapper.selectOne(new LambdaQueryWrapper<WxUserIdentity>()
                .eq(WxUserIdentity::getUserId, userId)
                .eq(WxUserIdentity::getRole, role));
        if (identity == null) {
            throw new BizException("尚未开通该身份，请先在身份管理中开通");
        }
        return identity;
    }

    /** 家长身份对应 parent.id */
    public Long parentId(Long userId) {
        return identityOf(userId, "parent").getRefId();
    }

    /** 教师身份对应 teacher.id */
    public Long teacherId(Long userId) {
        return identityOf(userId, "teacher").getRefId();
    }

    /** 学生身份对应 student.id */
    public Long studentId(Long userId) {
        return identityOf(userId, "student").getRefId();
    }

    /** 家长当前选中的孩子 student.id，未设置时取孩子列表第一个 */
    public Long currentChildStudentId(Long userId) {
        WxUserIdentity parent = identityOf(userId, "parent");
        if (parent.getCurrentStudentId() != null) {
            return parent.getCurrentStudentId();
        }
        if (parent.getChildren() != null && !parent.getChildren().isEmpty()) {
            Object sid = parent.getChildren().get(0).get("studentId");
            if (sid != null) {
                return Long.parseLong(String.valueOf(sid));
            }
        }
        throw new BizException("请先添加孩子信息");
    }
}
