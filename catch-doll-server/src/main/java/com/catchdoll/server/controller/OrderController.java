package com.catchdoll.server.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.catchdoll.server.common.Result;
import com.catchdoll.server.dto.order.OrderCreateRequest;
import com.catchdoll.server.dto.order.FreightCalculateRequest;
import com.catchdoll.server.dto.order.FreightConfirmRequest;
import com.catchdoll.server.dto.order.OrderPaymentRequest;
import com.catchdoll.server.dto.order.OrderQuery;
import com.catchdoll.server.dto.order.OrderShipRequest;
import com.catchdoll.server.dto.payment.PublicTransferSubmitRequest;
import com.catchdoll.server.entity.OrderStatusLog;
import com.catchdoll.server.entity.PublicTransferRecord;
import com.catchdoll.server.enums.PaymentType;
import com.catchdoll.server.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @GetMapping("/list")
    public Result<Page<Map<String, Object>>> list(OrderQuery query) {
        return Result.success(orderService.pageOrders(query));
    }

    @GetMapping("/detail")
    public Result<Map<String, Object>> detail(@RequestParam Long id) {
        return Result.success(orderService.getOrderDetail(id));
    }

    @PostMapping("/create")
    public Result<Map<String, Object>> create(@RequestBody OrderCreateRequest request) {
        return Result.success(orderService.createOrder(request));
    }

    @PostMapping("/freight/calculate")
    public Result<Map<String, Object>> calculateFreight(@RequestBody FreightCalculateRequest request) {
        return Result.success(orderService.calculateFreight(request));
    }

    @PutMapping("/freight/confirm")
    public Result<?> confirmFreight(@RequestParam Long orderId, @RequestBody FreightConfirmRequest request) {
        orderService.confirmFreight(orderId, request);
        return Result.success();
    }

    @PutMapping("/pay")
    public Result<?> pay(@RequestBody OrderPaymentRequest request) {
        orderService.payOrder(request.getOrderId(), PaymentType.fromCode(request.getPayType()));
        return Result.success();
    }

    @PostMapping("/public-transfer/submit")
    public Result<PublicTransferRecord> submitPublicTransfer(@RequestBody PublicTransferSubmitRequest request) {
        return Result.success(orderService.submitPublicTransfer(request));
    }

    @GetMapping("/public-transfer/list")
    public Result<Page<PublicTransferRecord>> listPublicTransfer(
        @RequestParam(defaultValue = "1") Integer page,
        @RequestParam(defaultValue = "10") Integer size,
        @RequestParam(required = false) Integer status
    ) {
        return Result.success(orderService.pagePublicTransferRecords(page, size, status));
    }

    @GetMapping("/public-transfer/detail")
    public Result<PublicTransferRecord> publicTransferDetail(
        @RequestParam(required = false) Long orderId,
        @RequestParam(required = false) Long recordId
    ) {
        return Result.success(orderService.getPublicTransferRecord(orderId, recordId));
    }

    @PutMapping("/public-transfer/audit")
    public Result<?> auditPublicTransfer(
        @RequestParam Long recordId,
        @RequestParam Boolean approved,
        @RequestParam(required = false) String remark
    ) {
        orderService.auditPublicTransfer(recordId, approved, remark);
        return Result.success();
    }

    @PutMapping("/cancel")
    public Result<?> cancel(@RequestParam Long id) {
        orderService.cancelOrder(id);
        return Result.success();
    }

    @PutMapping("/confirm")
    public Result<?> confirm(@RequestParam Long id) {
        orderService.confirmOrder(id);
        return Result.success();
    }

    @PutMapping("/merchant/{id}/ship")
    public Result<?> ship(@PathVariable Long id, @RequestBody OrderShipRequest request) {
        orderService.shipOrder(id, request);
        return Result.success();
    }

    @GetMapping("/log/{orderId}")
    public Result<List<OrderStatusLog>> getStatusLog(@PathVariable Long orderId) {
        return Result.success(orderService.getOrderLogs(orderId));
    }
}
