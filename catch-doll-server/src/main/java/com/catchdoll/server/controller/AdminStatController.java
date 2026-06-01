package com.catchdoll.server.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.catchdoll.server.common.Result;
import com.catchdoll.server.entity.CertificationApply;
import com.catchdoll.server.entity.Goods;
import com.catchdoll.server.entity.Order;
import com.catchdoll.server.entity.RefundRequest;
import com.catchdoll.server.entity.ShopInfo;
import com.catchdoll.server.enums.OrderStatus;
import com.catchdoll.server.enums.RefundStatus;
import com.catchdoll.server.service.AuthService;
import com.catchdoll.server.service.CertificationApplyService;
import com.catchdoll.server.service.GoodsService;
import com.catchdoll.server.service.OrderService;
import com.catchdoll.server.service.RefundRequestService;
import com.catchdoll.server.service.ShopInfoService;
import com.catchdoll.server.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminStatController {

    private final AuthService authService;
    private final GoodsService goodsService;
    private final ShopInfoService shopInfoService;
    private final OrderService orderService;
    private final UserService userService;
    private final CertificationApplyService certificationApplyService;
    private final RefundRequestService refundRequestService;

    @GetMapping("/dashboard/overview")
    public Result<Map<String, Object>> overview() {
        authService.requireAdmin();
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("goodsCount", goodsService.count());
        data.put("onlineGoodsCount", goodsService.count(new LambdaQueryWrapper<Goods>().eq(Goods::getStatus, 1)));
        data.put("shopCount", shopInfoService.count());
        data.put("pendingShopCount", shopInfoService.count(new LambdaQueryWrapper<ShopInfo>().eq(ShopInfo::getAuditStatus, 0)));
        data.put("orderCount", orderService.count());
        data.put("userCount", userService.count());
        data.put("gmv", paidOrders().stream()
            .map(Order::getPayAmount)
            .filter(amount -> amount != null)
            .reduce(BigDecimal.ZERO, BigDecimal::add));
        return Result.success(data);
    }

    @GetMapping("/dashboard/todo")
    public Result<Map<String, Object>> todo() {
        authService.requireAdmin();
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("pendingShipmentCount", orderService.count(
            new LambdaQueryWrapper<Order>().eq(Order::getOrderStatus, OrderStatus.PENDING_SHIPMENT.getCode())
        ));
        data.put("pendingCollectionConfirmCount", orderService.count(
            new LambdaQueryWrapper<Order>().eq(Order::getOrderStatus, OrderStatus.PENDING_COLLECTION_CONFIRM.getCode())
        ));
        data.put("pendingFreightConfirmCount", orderService.count(
            new LambdaQueryWrapper<Order>().eq(Order::getOrderStatus, OrderStatus.PENDING_FREIGHT_CONFIRM.getCode())
        ));
        data.put("pendingRefundCount", refundRequestService.count(
            new LambdaQueryWrapper<RefundRequest>().eq(RefundRequest::getStatus, RefundStatus.PENDING.getCode())
        ));
        data.put("pendingShopCount", shopInfoService.count(new LambdaQueryWrapper<ShopInfo>().eq(ShopInfo::getAuditStatus, 0)));
        data.put("pendingCertificationCount", certificationApplyService.count(
            new LambdaQueryWrapper<CertificationApply>().in(CertificationApply::getStatus, List.of(0, 1, 2))
        ));
        return Result.success(data);
    }

    @GetMapping("/dashboard/trend")
    public Result<List<Map<String, Object>>> trend() {
        authService.requireAdmin();
        LocalDate today = LocalDate.now();
        List<Order> paidOrders = paidOrders();
        List<Map<String, Object>> result = today.minusDays(6).datesUntil(today.plusDays(1))
            .map(day -> {
                LocalDateTime start = day.atStartOfDay();
                LocalDateTime end = day.plusDays(1).atStartOfDay();
                List<Order> dayOrders = paidOrders.stream()
                    .filter(order -> order.getCreateTime() != null)
                    .filter(order -> !order.getCreateTime().isBefore(start) && order.getCreateTime().isBefore(end))
                    .toList();
                BigDecimal amount = dayOrders.stream()
                    .map(Order::getPayAmount)
                    .filter(value -> value != null)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("date", day.toString());
                row.put("orderCount", dayOrders.size());
                row.put("gmv", amount);
                return row;
            })
            .toList();
        return Result.success(result);
    }

    private List<Order> paidOrders() {
        return orderService.list(new LambdaQueryWrapper<Order>()
            .in(Order::getOrderStatus, List.of(
                OrderStatus.PENDING_SHIPMENT.getCode(),
                OrderStatus.PENDING_RECEIPT.getCode(),
                OrderStatus.COMPLETED.getCode()
            )));
    }
}
