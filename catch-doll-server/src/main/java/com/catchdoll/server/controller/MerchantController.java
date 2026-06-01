package com.catchdoll.server.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.catchdoll.server.common.Result;
import com.catchdoll.server.entity.AccountFlow;
import com.catchdoll.server.entity.CertificationApply;
import com.catchdoll.server.entity.Goods;
import com.catchdoll.server.entity.MerchantAccount;
import com.catchdoll.server.entity.Order;
import com.catchdoll.server.entity.RefundRequest;
import com.catchdoll.server.entity.SettleRecord;
import com.catchdoll.server.entity.ShopInfo;
import com.catchdoll.server.entity.WithdrawRecord;
import com.catchdoll.server.dto.order.OrderQuery;
import com.catchdoll.server.enums.OrderStatus;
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
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/merchant")
@RequiredArgsConstructor
public class MerchantController {

    private static final int ACCOUNT_STATUS_NORMAL = 0;
    private static final int ACCOUNT_STATUS_FROZEN = 1;
    private static final int WITHDRAW_PENDING = 0;
    private static final int FLOW_WITHDRAW = 2;
    private static final int BIZ_WITHDRAW = 3;

    private final MerchantAccountService merchantAccountService;
    private final WithdrawRecordService withdrawRecordService;
    private final AccountFlowService accountFlowService;
    private final SettleRecordService settleRecordService;
    private final ShopInfoService shopInfoService;
    private final GoodsService goodsService;
    private final OrderService orderService;
    private final RefundRequestService refundRequestService;
    private final CertificationApplyService certificationApplyService;
    private final AuthService authService;
    private final MerchantFundService merchantFundService;

    @GetMapping("/profile")
    public Result<ShopInfo> profile() {
        authService.requireMerchantOrAdmin();
        ShopInfo shopInfo = shopInfoService.getOne(
            new LambdaQueryWrapper<ShopInfo>().eq(ShopInfo::getUserId, authService.currentUserId())
        );
        if (shopInfo == null) {
            return Result.error("当前账号尚未绑定店铺");
        }
        authService.assertShopAccess(shopInfo.getId());
        return Result.success(shopInfo);
    }

    @GetMapping("/goods/list")
    public Result<Page<Goods>> goodsList(
        @RequestParam Long shopId,
        @RequestParam(defaultValue = "1") Integer page,
        @RequestParam(defaultValue = "10") Integer size,
        @RequestParam(required = false) Integer status
    ) {
        authService.assertShopAccess(shopId);
        Page<Goods> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Goods> wrapper = new LambdaQueryWrapper<Goods>().eq(Goods::getShopId, shopId);
        if (status != null) {
            wrapper.eq(Goods::getStatus, status);
        }
        wrapper.orderByDesc(Goods::getCreateTime);
        return Result.success(goodsService.page(pageParam, wrapper));
    }

    @GetMapping("/order/list")
    public Result<Page<Map<String, Object>>> orderList(OrderQuery query) {
        if (query.getShopId() == null) {
            return Result.error("商家查询订单必须指定 shopId");
        }
        authService.assertShopAccess(query.getShopId());
        return Result.success(orderService.pageOrders(query));
    }

    @GetMapping("/refund/list")
    public Result<Page<RefundRequest>> refundList(
        @RequestParam Long shopId,
        @RequestParam(defaultValue = "1") Integer page,
        @RequestParam(defaultValue = "10") Integer size,
        @RequestParam(required = false) Integer status
    ) {
        authService.assertShopAccess(shopId);
        Page<RefundRequest> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<RefundRequest> wrapper = new LambdaQueryWrapper<RefundRequest>().eq(RefundRequest::getShopId, shopId);
        if (status != null) {
            wrapper.eq(RefundRequest::getStatus, status);
        }
        wrapper.orderByDesc(RefundRequest::getCreateTime);
        return Result.success(refundRequestService.page(pageParam, wrapper));
    }

    @GetMapping("/account")
    public Result<MerchantAccount> getAccount(@RequestParam Long shopId) {
        authService.assertShopAccess(shopId);
        MerchantAccount account = merchantAccountService.getOne(
            new LambdaQueryWrapper<MerchantAccount>().eq(MerchantAccount::getShopId, shopId)
        );
        if (account == null) {
            account = new MerchantAccount();
            account.setShopId(shopId);
            account.setBalance(BigDecimal.ZERO);
            account.setFrozenAmount(BigDecimal.ZERO);
            account.setTotalIncome(BigDecimal.ZERO);
            account.setTotalWithdraw(BigDecimal.ZERO);
            account.setStatus(ACCOUNT_STATUS_NORMAL);
            merchantAccountService.save(account);
        }
        return Result.success(account);
    }

    @GetMapping("/account/flow")
    public Result<Page<AccountFlow>> getAccountFlow(
        @RequestParam Long shopId,
        @RequestParam(defaultValue = "1") Integer page,
        @RequestParam(defaultValue = "10") Integer size,
        @RequestParam(required = false) Integer flowType
    ) {
        authService.assertShopAccess(shopId);
        Page<AccountFlow> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<AccountFlow> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AccountFlow::getShopId, shopId);
        if (flowType != null) {
            wrapper.eq(AccountFlow::getFlowType, flowType);
        }
        wrapper.orderByDesc(AccountFlow::getCreateTime);
        return Result.success(accountFlowService.page(pageParam, wrapper));
    }

    @PostMapping("/withdraw/apply")
    public Result<?> applyWithdraw(@RequestBody Map<String, Object> params) {
        if (params.get("shopId") == null || params.get("amount") == null) {
            return Result.error("提现参数不完整");
        }
        Long shopId = Long.parseLong(params.get("shopId").toString());
        authService.assertShopAccess(shopId);
        BigDecimal amount = new BigDecimal(params.get("amount").toString());
        String bankName = paramText(params, "bankName");
        String bankAccount = paramText(params, "bankAccount");
        String accountName = paramText(params, "accountName");
        if (bankName.isBlank() || bankAccount.isBlank() || accountName.isBlank()) {
            return Result.error("收款银行信息不完整");
        }
        MerchantAccount account = merchantAccountService.getOne(
            new LambdaQueryWrapper<MerchantAccount>().eq(MerchantAccount::getShopId, shopId)
        );
        if (account == null) {
            return Result.error("账户不存在");
        }
        if (account.getStatus() == ACCOUNT_STATUS_FROZEN) {
            return Result.error("账户已冻结");
        }
        BigDecimal availableAmount = account.getBalance().subtract(account.getFrozenAmount());
        if (amount.compareTo(availableAmount) > 0) {
            return Result.error("可提现金额不足");
        }
        if (amount.compareTo(new BigDecimal("100")) < 0) {
            return Result.error("最低提现金额100元");
        }

        BigDecimal fee = amount.multiply(new BigDecimal("0.01"));
        BigDecimal actualAmount = amount.subtract(fee);

        WithdrawRecord record = new WithdrawRecord();
        record.setShopId(shopId);
        record.setAmount(amount);
        record.setFee(fee);
        record.setActualAmount(actualAmount);
        record.setBankName(bankName);
        record.setBankAccount(bankAccount);
        record.setAccountName(accountName);
        record.setStatus(WITHDRAW_PENDING);
        withdrawRecordService.save(record);

        account.setFrozenAmount(account.getFrozenAmount().add(amount));
        merchantAccountService.updateById(account);

        AccountFlow flow = new AccountFlow();
        flow.setShopId(shopId);
        flow.setFlowType(FLOW_WITHDRAW);
        flow.setBizType(BIZ_WITHDRAW);
        flow.setWithdrawId(record.getId());
        flow.setAmount(amount.negate());
        flow.setRemark("申请提现");
        accountFlowService.save(flow);
        return Result.success(record);
    }

    private String paramText(Map<String, Object> params, String key) {
        Object value = params.get(key);
        return value == null ? "" : value.toString().trim();
    }

    @GetMapping("/withdraw/list")
    public Result<Page<WithdrawRecord>> getWithdrawList(
        @RequestParam Long shopId,
        @RequestParam(defaultValue = "1") Integer page,
        @RequestParam(defaultValue = "10") Integer size,
        @RequestParam(required = false) Integer status
    ) {
        authService.assertShopAccess(shopId);
        Page<WithdrawRecord> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<WithdrawRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WithdrawRecord::getShopId, shopId);
        if (status != null) {
            wrapper.eq(WithdrawRecord::getStatus, status);
        }
        wrapper.orderByDesc(WithdrawRecord::getCreateTime);
        return Result.success(withdrawRecordService.page(pageParam, wrapper));
    }

    @GetMapping("/admin/withdraw/list")
    public Result<Page<WithdrawRecord>> getAdminWithdrawList(
        @RequestParam(defaultValue = "1") Integer page,
        @RequestParam(defaultValue = "10") Integer size,
        @RequestParam(required = false) Integer status,
        @RequestParam(required = false) Long shopId
    ) {
        return Result.success(merchantFundService.pageAdminWithdraws(page, size, status, shopId));
    }

    @PostMapping("/admin/withdraw/audit")
    public Result<WithdrawRecord> auditWithdraw(@RequestBody Map<String, Object> params) {
        Long withdrawId = Long.parseLong(params.get("withdrawId").toString());
        boolean approved = Boolean.parseBoolean(String.valueOf(params.get("approved")));
        String remark = String.valueOf(params.getOrDefault("remark", ""));
        return Result.success(merchantFundService.auditWithdraw(withdrawId, approved, remark));
    }

    @PostMapping("/admin/withdraw/paid")
    public Result<WithdrawRecord> confirmWithdrawPaid(@RequestBody Map<String, Object> params) {
        Long withdrawId = Long.parseLong(params.get("withdrawId").toString());
        String remark = String.valueOf(params.getOrDefault("remark", ""));
        return Result.success(merchantFundService.confirmWithdrawPaid(withdrawId, remark));
    }

    @PostMapping("/admin/withdraw/failed")
    public Result<WithdrawRecord> markWithdrawFailed(@RequestBody Map<String, Object> params) {
        Long withdrawId = Long.parseLong(params.get("withdrawId").toString());
        String remark = String.valueOf(params.getOrDefault("remark", ""));
        return Result.success(merchantFundService.markWithdrawFailed(withdrawId, remark));
    }

    @GetMapping("/settle/list")
    public Result<Page<SettleRecord>> getSettleList(
        @RequestParam Long shopId,
        @RequestParam(defaultValue = "1") Integer page,
        @RequestParam(defaultValue = "10") Integer size,
        @RequestParam(required = false) Integer status
    ) {
        authService.assertShopAccess(shopId);
        Page<SettleRecord> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<SettleRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SettleRecord::getShopId, shopId);
        if (status != null) {
            wrapper.eq(SettleRecord::getStatus, status);
        }
        wrapper.orderByDesc(SettleRecord::getCreateTime);
        return Result.success(settleRecordService.page(pageParam, wrapper));
    }

    @GetMapping("/dashboard")
    public Result<Map<String, Object>> getDashboard(@RequestParam Long shopId) {
        authService.assertShopAccess(shopId);
        Map<String, Object> data = new HashMap<>();
        data.put("todayGmv", BigDecimal.ZERO);
        data.put("todayOrderCount", 0);
        data.put("pendingShipmentCount", orderService.count(
            new LambdaQueryWrapper<Order>()
                .eq(Order::getShopId, shopId)
                .eq(Order::getOrderStatus, OrderStatus.PENDING_SHIPMENT.getCode())
        ));
        data.put("pendingRefundCount", refundRequestService.count(
            new LambdaQueryWrapper<RefundRequest>()
                .eq(RefundRequest::getShopId, shopId)
                .eq(RefundRequest::getStatus, 0)
        ));
        data.put("pendingCertificationCount", certificationApplyService.count(
            new LambdaQueryWrapper<CertificationApply>()
                .eq(CertificationApply::getShopId, shopId)
                .in(CertificationApply::getStatus, java.util.List.of(0, 1, 2))
        ));
        data.put("accountBalance", BigDecimal.ZERO);

        MerchantAccount account = merchantAccountService.getOne(
            new LambdaQueryWrapper<MerchantAccount>().eq(MerchantAccount::getShopId, shopId)
        );
        if (account != null) {
            data.put("accountBalance", account.getBalance());
        }
        return Result.success(data);
    }
}
