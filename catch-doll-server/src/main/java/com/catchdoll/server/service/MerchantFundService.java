package com.catchdoll.server.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.catchdoll.server.entity.AccountFlow;
import com.catchdoll.server.entity.MerchantAccount;
import com.catchdoll.server.entity.WithdrawRecord;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class MerchantFundService {

    private static final int WITHDRAW_PENDING = 0;
    private static final int WITHDRAW_APPROVED = 1;
    private static final int WITHDRAW_REJECTED = 2;
    private static final int WITHDRAW_PAID = 3;
    private static final int WITHDRAW_FAILED = 4;
    private static final int FLOW_INCOME = 1;
    private static final int FLOW_WITHDRAW = 2;
    private static final int BIZ_WITHDRAW = 3;

    private final MerchantAccountService merchantAccountService;
    private final WithdrawRecordService withdrawRecordService;
    private final AccountFlowService accountFlowService;
    private final AuthService authService;

    public MerchantFundService(
        MerchantAccountService merchantAccountService,
        WithdrawRecordService withdrawRecordService,
        AccountFlowService accountFlowService,
        AuthService authService
    ) {
        this.merchantAccountService = merchantAccountService;
        this.withdrawRecordService = withdrawRecordService;
        this.accountFlowService = accountFlowService;
        this.authService = authService;
    }

    public Page<WithdrawRecord> pageAdminWithdraws(Integer page, Integer size, Integer status, Long shopId) {
        authService.requireAdmin();
        Page<WithdrawRecord> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<WithdrawRecord> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(WithdrawRecord::getStatus, status);
        }
        if (shopId != null) {
            wrapper.eq(WithdrawRecord::getShopId, shopId);
        }
        wrapper.orderByDesc(WithdrawRecord::getCreateTime);
        return withdrawRecordService.page(pageParam, wrapper);
    }

    @Transactional
    public WithdrawRecord auditWithdraw(Long withdrawId, boolean approved, String remark) {
        authService.requireAdmin();
        WithdrawRecord record = getRequiredWithdraw(withdrawId);
        if (record.getStatus() != WITHDRAW_PENDING) {
            throw new IllegalStateException("提现记录不是待审核状态");
        }
        MerchantAccount account = getRequiredAccount(record.getShopId());
        if (approved) {
            ensureFrozenEnough(account, record.getAmount());
            account.setBalance(account.getBalance().subtract(record.getAmount()));
            account.setFrozenAmount(account.getFrozenAmount().subtract(record.getAmount()));
            account.setTotalWithdraw(nullToZero(account.getTotalWithdraw()).add(record.getAmount()));
            record.setStatus(WITHDRAW_APPROVED);
        } else {
            account.setFrozenAmount(nonNegative(account.getFrozenAmount().subtract(record.getAmount())));
            record.setStatus(WITHDRAW_REJECTED);
            saveAccountFlow(record, record.getAmount(), FLOW_INCOME, "提现审核拒绝，冻结金额释放: " + remark);
        }
        record.setRemark(remark);
        record.setHandleTime(LocalDateTime.now());
        merchantAccountService.updateById(account);
        withdrawRecordService.updateById(record);
        return record;
    }

    @Transactional
    public WithdrawRecord confirmWithdrawPaid(Long withdrawId, String remark) {
        authService.requireAdmin();
        WithdrawRecord record = getRequiredWithdraw(withdrawId);
        if (record.getStatus() != WITHDRAW_APPROVED) {
            throw new IllegalStateException("提现记录不是待打款状态");
        }
        record.setStatus(WITHDRAW_PAID);
        record.setRemark(remark);
        record.setHandleTime(LocalDateTime.now());
        withdrawRecordService.updateById(record);
        return record;
    }

    @Transactional
    public WithdrawRecord markWithdrawFailed(Long withdrawId, String remark) {
        authService.requireAdmin();
        WithdrawRecord record = getRequiredWithdraw(withdrawId);
        if (record.getStatus() != WITHDRAW_APPROVED && record.getStatus() != WITHDRAW_PAID) {
            throw new IllegalStateException("仅已审核或已打款提现可标记失败");
        }
        MerchantAccount account = getRequiredAccount(record.getShopId());
        account.setBalance(account.getBalance().add(record.getAmount()));
        account.setFrozenAmount(nonNegative(account.getFrozenAmount().subtract(record.getAmount())));
        account.setTotalWithdraw(nonNegative(nullToZero(account.getTotalWithdraw()).subtract(record.getAmount())));

        record.setStatus(WITHDRAW_FAILED);
        record.setRemark(remark);
        record.setHandleTime(LocalDateTime.now());
        merchantAccountService.updateById(account);
        withdrawRecordService.updateById(record);
        saveAccountFlow(record, record.getAmount(), FLOW_INCOME, "提现打款失败回退: " + remark);
        return record;
    }

    private WithdrawRecord getRequiredWithdraw(Long withdrawId) {
        WithdrawRecord record = withdrawRecordService.getById(withdrawId);
        if (record == null) {
            throw new IllegalArgumentException("提现记录不存在");
        }
        return record;
    }

    private MerchantAccount getRequiredAccount(Long shopId) {
        MerchantAccount account = merchantAccountService.getOne(
            new LambdaQueryWrapper<MerchantAccount>().eq(MerchantAccount::getShopId, shopId)
        );
        if (account == null) {
            throw new IllegalArgumentException("商家账户不存在");
        }
        return account;
    }

    private void ensureFrozenEnough(MerchantAccount account, BigDecimal amount) {
        if (account.getFrozenAmount() == null || account.getFrozenAmount().compareTo(amount) < 0) {
            throw new IllegalStateException("冻结金额不足");
        }
    }

    private BigDecimal nullToZero(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private BigDecimal nonNegative(BigDecimal value) {
        return value.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : value;
    }

    private void saveAccountFlow(WithdrawRecord record, BigDecimal amount, Integer flowType, String remark) {
        AccountFlow flow = new AccountFlow();
        flow.setShopId(record.getShopId());
        flow.setFlowType(flowType);
        flow.setBizType(BIZ_WITHDRAW);
        flow.setWithdrawId(record.getId());
        flow.setAmount(amount);
        flow.setRemark(remark);
        accountFlowService.save(flow);
    }
}
