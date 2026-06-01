package com.catchdoll.server.controller;

import com.catchdoll.server.common.Result;
import com.catchdoll.server.entity.MerchantAccount;
import com.catchdoll.server.service.AccountFlowService;
import com.catchdoll.server.service.AuthService;
import com.catchdoll.server.service.CertificationApplyService;
import com.catchdoll.server.service.GoodsService;
import com.catchdoll.server.service.MerchantAccountService;
import com.catchdoll.server.service.MerchantFundService;
import com.catchdoll.server.service.OrderService;
import com.catchdoll.server.service.RefundRequestService;
import com.catchdoll.server.service.SettleRecordService;
import com.catchdoll.server.service.ShopInfoService;
import com.catchdoll.server.service.WithdrawRecordService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MerchantControllerTest {

    @Mock
    private MerchantAccountService merchantAccountService;
    @Mock
    private WithdrawRecordService withdrawRecordService;
    @Mock
    private AccountFlowService accountFlowService;
    @Mock
    private SettleRecordService settleRecordService;
    @Mock
    private ShopInfoService shopInfoService;
    @Mock
    private GoodsService goodsService;
    @Mock
    private OrderService orderService;
    @Mock
    private RefundRequestService refundRequestService;
    @Mock
    private CertificationApplyService certificationApplyService;
    @Mock
    private AuthService authService;
    @Mock
    private MerchantFundService merchantFundService;

    private MerchantController merchantController;

    @BeforeEach
    void setUp() {
        merchantController = new MerchantController(
            merchantAccountService,
            withdrawRecordService,
            accountFlowService,
            settleRecordService,
            shopInfoService,
            goodsService,
            orderService,
            refundRequestService,
            certificationApplyService,
            authService,
            merchantFundService
        );
    }

    @Test
    void applyWithdrawRejectsMissingBankInfoBeforeFreezingFunds() {
        doNothing().when(authService).assertShopAccess(20L);

        Map<String, Object> params = new HashMap<>();
        params.put("shopId", 20L);
        params.put("amount", "200.00");
        params.put("bankName", "");
        params.put("bankAccount", "6222000000000000");
        params.put("accountName", "Merchant Owner");

        Result<?> result = merchantController.applyWithdraw(params);

        assertThat(result.getCode()).isEqualTo(500);
        assertThat(result.getMessage()).contains("收款银行信息");
        verify(withdrawRecordService, never()).save(any());
        verify(merchantAccountService, never()).updateById(any());
        verify(accountFlowService, never()).save(any());
    }

    private MerchantAccount merchantAccount() {
        MerchantAccount account = new MerchantAccount();
        account.setId(30L);
        account.setShopId(20L);
        account.setBalance(new BigDecimal("1000.00"));
        account.setFrozenAmount(BigDecimal.ZERO);
        account.setTotalIncome(new BigDecimal("1000.00"));
        account.setTotalWithdraw(BigDecimal.ZERO);
        account.setStatus(0);
        return account;
    }
}
