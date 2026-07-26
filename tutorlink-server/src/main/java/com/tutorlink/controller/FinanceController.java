package com.tutorlink.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tutorlink.common.BizException;
import com.tutorlink.common.PageResult;
import com.tutorlink.common.Result;
import com.tutorlink.entity.Bill;
import com.tutorlink.entity.StatSnapshot;
import com.tutorlink.entity.Withdrawal;
import com.tutorlink.mapper.BillMapper;
import com.tutorlink.mapper.StatSnapshotMapper;
import com.tutorlink.mapper.WithdrawalMapper;
import com.tutorlink.service.OpLogService;
import jakarta.annotation.Resource;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 财务管理：收入统计 / 提现审核 / 账单流水
 */
@RestController
@RequestMapping("/admin/finance")
@SaCheckPermission("finance")
public class FinanceController {

    @Resource
    private StatSnapshotMapper snapshotMapper;
    @Resource
    private WithdrawalMapper withdrawalMapper;
    @Resource
    private BillMapper billMapper;
    @Resource
    private OpLogService opLogService;

    // ==================== 收入管理 ====================

    /** 收入统计聚合接口：卡片 / 趋势 / 来源分布 */
    @GetMapping("/income/overview")
    public Result<Map<String, Object>> incomeOverview() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("incomeCards", snapshot("finance_income_cards"));
        data.put("incomeTrend", snapshot("finance_income_trend"));
        data.put("incomeSource", snapshot("finance_income_source"));
        return Result.ok(data);
    }

    // ==================== 提现管理 ====================

    @GetMapping("/withdrawals")
    public Result<PageResult<Withdrawal>> withdrawals(@RequestParam(defaultValue = "1") long page,
                                                      @RequestParam(defaultValue = "10") long pageSize,
                                                      @RequestParam(required = false) String keyword,
                                                      @RequestParam(required = false) String status) {
        LambdaQueryWrapper<Withdrawal> qw = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            qw.and(w -> w.like(Withdrawal::getWithdrawNo, keyword)
                    .or().like(Withdrawal::getTeacher, keyword));
        }
        qw.eq(StringUtils.hasText(status) && !"全部".equals(status), Withdrawal::getStatus, status)
                .orderByDesc(Withdrawal::getApplyTime);
        return Result.ok(PageResult.of(withdrawalMapper.selectPage(new Page<>(page, pageSize), qw)));
    }

    /** 审核通过：待审核 -> 待打款 */
    @PostMapping("/withdrawals/{id}/approve")
    public Result<Void> approve(@PathVariable Long id) {
        Withdrawal withdrawal = requireExist(withdrawalMapper.selectById(id), "提现申请不存在");
        if (!"待审核".equals(withdrawal.getStatus())) {
            throw new BizException("仅待审核的提现申请可审核");
        }
        withdrawal.setStatus("待打款");
        withdrawalMapper.updateById(withdrawal);
        opLogService.record("提现管理", "审核通过提现申请（" + withdrawal.getWithdrawNo() + "）");
        return Result.ok();
    }

    /** 审核拒绝 */
    @PostMapping("/withdrawals/{id}/reject")
    public Result<Void> reject(@PathVariable Long id, @RequestBody(required = false) Map<String, String> body) {
        Withdrawal withdrawal = requireExist(withdrawalMapper.selectById(id), "提现申请不存在");
        withdrawal.setStatus("已拒绝");
        withdrawal.setRemark(body == null ? "" : body.getOrDefault("remark", ""));
        withdrawalMapper.updateById(withdrawal);
        opLogService.record("提现管理", "拒绝提现申请（" + withdrawal.getWithdrawNo() + "）");
        return Result.ok();
    }

    /** 确认打款：待打款 -> 已打款 */
    @PostMapping("/withdrawals/{id}/pay")
    public Result<Void> pay(@PathVariable Long id) {
        Withdrawal withdrawal = requireExist(withdrawalMapper.selectById(id), "提现申请不存在");
        if (!"待打款".equals(withdrawal.getStatus())) {
            throw new BizException("仅待打款的提现申请可确认打款");
        }
        withdrawal.setStatus("已打款");
        withdrawalMapper.updateById(withdrawal);
        opLogService.record("提现管理", "确认打款（" + withdrawal.getWithdrawNo() + "）");
        return Result.ok();
    }

    // ==================== 账单明细 ====================

    @GetMapping("/bills")
    public Result<PageResult<Bill>> bills(@RequestParam(defaultValue = "1") long page,
                                          @RequestParam(defaultValue = "10") long pageSize,
                                          @RequestParam(required = false) String keyword,
                                          @RequestParam(required = false) String type) {
        LambdaQueryWrapper<Bill> qw = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            qw.and(w -> w.like(Bill::getBillNo, keyword).or().like(Bill::getOrderNo, keyword));
        }
        qw.eq(StringUtils.hasText(type) && !"全部".equals(type), Bill::getType, type)
                .orderByDesc(Bill::getTime);
        return Result.ok(PageResult.of(billMapper.selectPage(new Page<>(page, pageSize), qw)));
    }

    private Object snapshot(String key) {
        StatSnapshot snapshot = snapshotMapper.selectById(key);
        return snapshot == null ? null : snapshot.getDataJson();
    }

    private <T> T requireExist(T entity, String message) {
        if (entity == null) {
            throw new BizException(message);
        }
        return entity;
    }
}
