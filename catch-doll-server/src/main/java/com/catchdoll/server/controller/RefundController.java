package com.catchdoll.server.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.catchdoll.server.common.Result;
import com.catchdoll.server.entity.Order;
import com.catchdoll.server.entity.OrderStatusLog;
import com.catchdoll.server.entity.RefundRecord;
import com.catchdoll.server.entity.RefundRequest;
import com.catchdoll.server.enums.OrderStatus;
import com.catchdoll.server.enums.RefundStatus;
import com.catchdoll.server.service.AuthService;
import com.catchdoll.server.service.OrderService;
import com.catchdoll.server.service.OrderStatusLogService;
import com.catchdoll.server.service.RefundRecordService;
import com.catchdoll.server.service.RefundRequestService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Objects;

@RestController
@RequestMapping("/api/refund")
@RequiredArgsConstructor
public class RefundController {

    private final RefundRequestService refundRequestService;
    private final RefundRecordService refundRecordService;
    private final OrderService orderService;
    private final AuthService authService;
    private final OrderStatusLogService orderStatusLogService;

    @PostMapping("/apply")
    public Result<RefundRequest> apply(@RequestBody Map<String, Object> params) {
        Long orderId = Long.parseLong(params.get("orderId").toString());
        Order order = orderService.getById(orderId);
        if (order == null) {
            return Result.error("订单不存在");
        }
        authService.assertOrderAccess(order);
        if (!Objects.equals(order.getUserId(), authService.currentUserId())) {
            return Result.error(403, "仅买家可申请售后");
        }
        if (!Objects.equals(order.getOrderStatus(), OrderStatus.PENDING_SHIPMENT.getCode())
            && !Objects.equals(order.getOrderStatus(), OrderStatus.PENDING_RECEIPT.getCode())) {
            return Result.error("当前订单状态无法申请售后");
        }

        BigDecimal refundAmount = new BigDecimal(params.get("refundAmount").toString());
        if (refundAmount.compareTo(BigDecimal.ZERO) <= 0 || refundAmount.compareTo(order.getPayAmount()) > 0) {
            return Result.error("退款金额不正确");
        }

        RefundRequest refundRequest = new RefundRequest();
        refundRequest.setOrderId(orderId);
        refundRequest.setOrderNo(order.getOrderNo());
        refundRequest.setUserId(order.getUserId());
        refundRequest.setShopId(order.getShopId());
        refundRequest.setRefundType(Integer.parseInt(params.get("refundType").toString()));
        refundRequest.setRefundReason(String.valueOf(params.get("refundReason")));
        if (params.containsKey("refundDesc")) {
            refundRequest.setRefundDesc(String.valueOf(params.get("refundDesc")));
        }
        refundRequest.setRefundAmount(refundAmount);
        if (params.containsKey("images")) {
            refundRequest.setImages(String.valueOf(params.get("images")));
        }
        refundRequest.setStatus(RefundStatus.PENDING.getCode());
        refundRequestService.save(refundRequest);
        saveRefundRecord(refundRequest.getId(), 1, "用户申请售后", authService.currentUserId(), 1);

        Integer oldStatus = order.getOrderStatus();
        order.setOrderStatus(OrderStatus.REFUNDING.getCode());
        orderService.updateById(order);
        saveOrderStatusLog(order.getId(), oldStatus, order.getOrderStatus(), authService.currentUserId(), 1, "用户申请售后");
        return Result.success(refundRequest);
    }

    @GetMapping("/list")
    public Result<Page<RefundRequest>> list(
        @RequestParam(defaultValue = "1") Integer page,
        @RequestParam(defaultValue = "10") Integer size
    ) {
        Page<RefundRequest> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<RefundRequest> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RefundRequest::getUserId, authService.currentUserId())
            .orderByDesc(RefundRequest::getCreateTime);
        return Result.success(refundRequestService.page(pageParam, wrapper));
    }

    @GetMapping("/detail/{id}")
    public Result<RefundRequest> detail(@PathVariable Long id) {
        RefundRequest refundRequest = refundRequestService.getById(id);
        if (refundRequest == null) {
            return Result.error("售后单不存在");
        }
        if (!authService.isAdmin() && !Objects.equals(refundRequest.getUserId(), authService.currentUserId())) {
            authService.assertShopAccess(refundRequest.getShopId());
        }
        return Result.success(refundRequest);
    }

    @PostMapping("/cancel")
    public Result<?> cancel(@RequestParam Long id) {
        RefundRequest refundRequest = refundRequestService.getById(id);
        if (refundRequest == null) {
            return Result.error("售后单不存在");
        }
        if (!Objects.equals(refundRequest.getUserId(), authService.currentUserId())) {
            return Result.error(403, "无权撤销售后");
        }
        if (!Objects.equals(refundRequest.getStatus(), RefundStatus.PENDING.getCode())
            && !Objects.equals(refundRequest.getStatus(), RefundStatus.ARBITRATING.getCode())) {
            return Result.error("无法撤销");
        }

        refundRequest.setStatus(RefundStatus.CANCELLED.getCode());
        refundRequestService.updateById(refundRequest);
        saveRefundRecord(id, 4, "用户撤销售后", authService.currentUserId(), 1);
        restoreOrderAfterRefundClosed(refundRequest.getOrderId(), authService.currentUserId(), 1, "用户撤销售后");
        return Result.success();
    }

    @GetMapping("/merchant/list")
    public Result<Page<RefundRequest>> merchantList(
        @RequestParam(defaultValue = "1") Integer page,
        @RequestParam(defaultValue = "10") Integer size,
        @RequestParam Long shopId,
        @RequestParam(required = false) Integer status
    ) {
        authService.assertShopAccess(shopId);
        Page<RefundRequest> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<RefundRequest> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RefundRequest::getShopId, shopId);
        if (status != null) {
            wrapper.eq(RefundRequest::getStatus, status);
        }
        wrapper.orderByDesc(RefundRequest::getCreateTime);
        return Result.success(refundRequestService.page(pageParam, wrapper));
    }

    @PostMapping("/merchant/handle")
    public Result<?> merchantHandle(@RequestBody Map<String, Object> params) {
        Long id = Long.parseLong(params.get("id").toString());
        Integer action = Integer.parseInt(params.get("action").toString());
        String remark = String.valueOf(params.get("remark"));

        RefundRequest refundRequest = refundRequestService.getById(id);
        if (refundRequest == null) {
            return Result.error("售后单不存在");
        }
        authService.assertShopAccess(refundRequest.getShopId());
        if (!Objects.equals(refundRequest.getStatus(), RefundStatus.PENDING.getCode())) {
            return Result.error("售后单已处理");
        }

        refundRequest.setHandleRemark(remark);
        refundRequest.setHandleTime(LocalDateTime.now());
        if (action == 1) {
            refundRequest.setStatus(RefundStatus.MERCHANT_AGREED.getCode());
            refundRequestService.updateById(refundRequest);
            saveRefundRecord(id, 2, "商家同意售后", authService.currentUserId(), 2);

            Order order = orderService.getById(refundRequest.getOrderId());
            if (order != null) {
                order.setOrderStatus(OrderStatus.REFUNDING.getCode());
                orderService.updateById(order);
            }
            return Result.success();
        }

        refundRequest.setStatus(RefundStatus.MERCHANT_REJECTED.getCode());
        refundRequestService.updateById(refundRequest);
        saveRefundRecord(id, 3, "商家拒绝: " + remark, authService.currentUserId(), 2);
        restoreOrderAfterRefundClosed(refundRequest.getOrderId(), authService.currentUserId(), 2, "商家拒绝售后");
        return Result.success();
    }

    @PostMapping("/admin/arbitrate")
    public Result<?> adminArbitrate(@RequestBody Map<String, Object> params) {
        authService.requireAdmin();
        Long id = Long.parseLong(params.get("id").toString());
        Integer action = Integer.parseInt(params.get("action").toString());
        String remark = String.valueOf(params.get("remark"));

        RefundRequest refundRequest = refundRequestService.getById(id);
        if (refundRequest == null) {
            return Result.error("售后单不存在");
        }

        refundRequest.setAdminId(authService.currentUserId());
        refundRequest.setAdminRemark(remark);
        refundRequest.setHandleTime(LocalDateTime.now());
        if (action == 1) {
            refundRequest.setStatus(RefundStatus.REFUNDED.getCode());
            refundRequestService.updateById(refundRequest);
            saveRefundRecord(id, 5, "平台仲裁同意退款", authService.currentUserId(), 3);

            Order order = orderService.getById(refundRequest.getOrderId());
            if (order != null) {
                Integer oldStatus = order.getOrderStatus();
                order.setOrderStatus(OrderStatus.REFUNDED.getCode());
                orderService.updateById(order);
                saveOrderStatusLog(order.getId(), oldStatus, order.getOrderStatus(), authService.currentUserId(), 3, "平台仲裁同意退款");
            }
            return Result.success();
        }

        refundRequest.setStatus(RefundStatus.ADMIN_REJECTED.getCode());
        refundRequestService.updateById(refundRequest);
        saveRefundRecord(id, 5, "平台仲裁拒绝: " + remark, authService.currentUserId(), 3);
        restoreOrderAfterRefundClosed(refundRequest.getOrderId(), authService.currentUserId(), 3, "平台仲裁拒绝");
        return Result.success();
    }

    @GetMapping("/admin/list")
    public Result<Page<RefundRequest>> adminList(
        @RequestParam(defaultValue = "1") Integer page,
        @RequestParam(defaultValue = "10") Integer size,
        @RequestParam(required = false) Integer status,
        @RequestParam(required = false) Long shopId
    ) {
        authService.requireAdmin();
        Page<RefundRequest> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<RefundRequest> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(RefundRequest::getStatus, status);
        }
        if (shopId != null) {
            wrapper.eq(RefundRequest::getShopId, shopId);
        }
        wrapper.orderByDesc(RefundRequest::getCreateTime);
        return Result.success(refundRequestService.page(pageParam, wrapper));
    }

    private void restoreOrderAfterRefundClosed(Long orderId, Long operatorId, Integer operatorType, String remark) {
        Order order = orderService.getById(orderId);
        if (order == null) {
            return;
        }
        Integer oldStatus = order.getOrderStatus();
        if ((order.getShipNo() != null && !order.getShipNo().isBlank()) || order.getShipTime() != null) {
            order.setOrderStatus(OrderStatus.PENDING_RECEIPT.getCode());
        } else {
            order.setOrderStatus(OrderStatus.PENDING_SHIPMENT.getCode());
        }
        orderService.updateById(order);
        if (!Objects.equals(oldStatus, order.getOrderStatus())) {
            saveOrderStatusLog(order.getId(), oldStatus, order.getOrderStatus(), operatorId, operatorType, remark);
        }
    }

    private void saveRefundRecord(Long refundId, Integer action, String remark, Long operatorId, Integer operatorType) {
        RefundRecord record = new RefundRecord();
        record.setRefundId(refundId);
        record.setAction(action);
        record.setOperatorId(operatorId);
        record.setOperatorType(operatorType);
        record.setRemark(remark);
        refundRecordService.save(record);
    }

    private void saveOrderStatusLog(
        Long orderId,
        Integer oldStatus,
        Integer newStatus,
        Long operatorId,
        Integer operatorType,
        String remark
    ) {
        OrderStatusLog log = new OrderStatusLog();
        log.setOrderId(orderId);
        log.setOldStatus(oldStatus);
        log.setNewStatus(newStatus);
        log.setOperatorId(operatorId);
        log.setOperatorType(operatorType);
        log.setRemark(remark);
        orderStatusLogService.save(log);
    }
}
