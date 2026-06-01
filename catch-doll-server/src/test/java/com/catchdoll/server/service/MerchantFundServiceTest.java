package com.catchdoll.server.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.catchdoll.server.entity.AccountFlow;
import com.catchdoll.server.entity.MerchantAccount;
import com.catchdoll.server.entity.WithdrawRecord;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MerchantFundServiceTest {

    @Mock
    private MerchantAccountService merchantAccountService;
    @Mock
    private WithdrawRecordService withdrawRecordService;
    @Mock
    private AccountFlowService accountFlowService;
    @Mock
    private AuthService authService;

    private MerchantFundService merchantFundService;

    @BeforeEach
    void setUp() {
        merchantFundService = new MerchantFundService(
            merchantAccountService,
            withdrawRecordService,
            accountFlowService,
            authService
        );
    }

    @Test
    void approveWithdrawDeductsBalanceAndFrozenAmount() {
        WithdrawRecord record = withdrawRecord(0);
        MerchantAccount account = merchantAccount();
        when(withdrawRecordService.getById(10L)).thenReturn(record);
        when(merchantAccountService.getOne(any(LambdaQueryWrapper.class))).thenReturn(account);
        doNothing().when(authService).requireAdmin();

        merchantFundService.auditWithdraw(10L, true, "ok");

        assertThat(record.getStatus()).isEqualTo(1);
        assertThat(account.getBalance()).isEqualByComparingTo("800.00");
        assertThat(account.getFrozenAmount()).isEqualByComparingTo("0.00");
        assertThat(account.getTotalWithdraw()).isEqualByComparingTo("200.00");
        verify(withdrawRecordService).updateById(record);
        verify(merchantAccountService).updateById(account);
    }

    @Test
    void failApprovedWithdrawRollsMoneyBackToAvailableBalance() {
        WithdrawRecord record = withdrawRecord(1);
        MerchantAccount account = merchantAccount();
        account.setBalance(new BigDecimal("800.00"));
        account.setFrozenAmount(BigDecimal.ZERO);
        account.setTotalWithdraw(new BigDecimal("200.00"));
        when(withdrawRecordService.getById(10L)).thenReturn(record);
        when(merchantAccountService.getOne(any(LambdaQueryWrapper.class))).thenReturn(account);
        doNothing().when(authService).requireAdmin();

        merchantFundService.markWithdrawFailed(10L, "bank rejected");

        assertThat(record.getStatus()).isEqualTo(4);
        assertThat(account.getBalance()).isEqualByComparingTo("1000.00");
        assertThat(account.getFrozenAmount()).isEqualByComparingTo("0.00");
        assertThat(account.getTotalWithdraw()).isEqualByComparingTo("0.00");
        ArgumentCaptor<AccountFlow> flowCaptor = ArgumentCaptor.forClass(AccountFlow.class);
        verify(accountFlowService).save(flowCaptor.capture());
        assertThat(flowCaptor.getValue().getAmount()).isEqualByComparingTo("200.00");
    }

    private WithdrawRecord withdrawRecord(Integer status) {
        WithdrawRecord record = new WithdrawRecord();
        record.setId(10L);
        record.setShopId(20L);
        record.setAmount(new BigDecimal("200.00"));
        record.setFee(new BigDecimal("2.00"));
        record.setActualAmount(new BigDecimal("198.00"));
        record.setStatus(status);
        return record;
    }

    private MerchantAccount merchantAccount() {
        MerchantAccount account = new MerchantAccount();
        account.setId(30L);
        account.setShopId(20L);
        account.setBalance(new BigDecimal("1000.00"));
        account.setFrozenAmount(new BigDecimal("200.00"));
        account.setTotalIncome(new BigDecimal("1000.00"));
        account.setTotalWithdraw(BigDecimal.ZERO);
        account.setStatus(0);
        return account;
    }
}
