package com.catchdoll.server.controller;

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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RefundControllerTest {

    @Mock
    private RefundRequestService refundRequestService;
    @Mock
    private RefundRecordService refundRecordService;
    @Mock
    private OrderService orderService;
    @Mock
    private AuthService authService;
    @Mock
    private OrderStatusLogService orderStatusLogService;

    private RefundController refundController;

    @BeforeEach
    void setUp() {
        refundController = new RefundController(
            refundRequestService,
            refundRecordService,
            orderService,
            authService,
            orderStatusLogService
        );
    }

    @Test
    void applyRefundWritesOrderStatusLogWhenOrderMovesToRefunding() {
        Order order = shippedRefundingOrder();
        order.setOrderStatus(OrderStatus.PENDING_RECEIPT.getCode());
        order.setPayAmount(new java.math.BigDecimal("128.00"));

        when(orderService.getById(order.getId())).thenReturn(order);
        doNothing().when(authService).assertOrderAccess(order);
        when(authService.currentUserId()).thenReturn(order.getUserId());
        doAnswer(invocation -> {
            RefundRequest saved = invocation.getArgument(0);
            saved.setId(10L);
            return true;
        }).when(refundRequestService).save(any(RefundRequest.class));

        refundController.apply(Map.of(
            "orderId", order.getId(),
            "refundType", 2,
            "refundReason", "不想要了",
            "refundAmount", "100.00"
        ));

        ArgumentCaptor<OrderStatusLog> logCaptor = ArgumentCaptor.forClass(OrderStatusLog.class);
        verify(orderStatusLogService).save(logCaptor.capture());
        assertThat(logCaptor.getValue().getOldStatus()).isEqualTo(OrderStatus.PENDING_RECEIPT.getCode());
        assertThat(logCaptor.getValue().getNewStatus()).isEqualTo(OrderStatus.REFUNDING.getCode());
        assertThat(logCaptor.getValue().getRemark()).isEqualTo("用户申请售后");
    }

    @Test
    void merchantRejectRestoresShippedRefundOrderToPendingReceipt() {
        RefundRequest refundRequest = refundRequest();
        Order order = shippedRefundingOrder();

        when(refundRequestService.getById(10L)).thenReturn(refundRequest);
        when(orderService.getById(order.getId())).thenReturn(order);
        doNothing().when(authService).assertShopAccess(refundRequest.getShopId());
        when(authService.currentUserId()).thenReturn(20L);

        refundController.merchantHandle(Map.of(
            "id", 10L,
            "action", 2,
            "remark", "凭证不足"
        ));

        assertThat(refundRequest.getStatus()).isEqualTo(RefundStatus.MERCHANT_REJECTED.getCode());
        ArgumentCaptor<Order> orderCaptor = ArgumentCaptor.forClass(Order.class);
        verify(orderService).updateById(orderCaptor.capture());
        assertThat(orderCaptor.getValue().getOrderStatus()).isEqualTo(OrderStatus.PENDING_RECEIPT.getCode());
        verify(refundRecordService).save(any(RefundRecord.class));
    }

    @Test
    void adminApproveArbitrationWritesOrderStatusLogAndRefundsOrder() {
        RefundRequest refundRequest = refundRequest();
        refundRequest.setStatus(RefundStatus.MERCHANT_REJECTED.getCode());
        Order order = shippedRefundingOrder();

        when(refundRequestService.getById(10L)).thenReturn(refundRequest);
        when(orderService.getById(order.getId())).thenReturn(order);
        doNothing().when(authService).requireAdmin();
        when(authService.currentUserId()).thenReturn(1L);

        refundController.adminArbitrate(Map.of(
            "id", 10L,
            "action", 1,
            "remark", "用户凭证有效"
        ));

        assertThat(refundRequest.getStatus()).isEqualTo(RefundStatus.REFUNDED.getCode());
        ArgumentCaptor<OrderStatusLog> logCaptor = ArgumentCaptor.forClass(OrderStatusLog.class);
        verify(orderStatusLogService).save(logCaptor.capture());
        assertThat(logCaptor.getValue().getOldStatus()).isEqualTo(OrderStatus.REFUNDING.getCode());
        assertThat(logCaptor.getValue().getNewStatus()).isEqualTo(OrderStatus.REFUNDED.getCode());
    }

    @Test
    void adminRejectArbitrationRestoresOrderAndWritesStatusLog() {
        RefundRequest refundRequest = refundRequest();
        refundRequest.setStatus(RefundStatus.MERCHANT_REJECTED.getCode());
        Order order = shippedRefundingOrder();

        when(refundRequestService.getById(10L)).thenReturn(refundRequest);
        when(orderService.getById(order.getId())).thenReturn(order);
        doNothing().when(authService).requireAdmin();
        when(authService.currentUserId()).thenReturn(1L);

        refundController.adminArbitrate(Map.of(
            "id", 10L,
            "action", 2,
            "remark", "商家凭证有效"
        ));

        assertThat(refundRequest.getStatus()).isEqualTo(RefundStatus.ADMIN_REJECTED.getCode());
        ArgumentCaptor<OrderStatusLog> logCaptor = ArgumentCaptor.forClass(OrderStatusLog.class);
        verify(orderStatusLogService).save(logCaptor.capture());
        assertThat(logCaptor.getValue().getOldStatus()).isEqualTo(OrderStatus.REFUNDING.getCode());
        assertThat(logCaptor.getValue().getNewStatus()).isEqualTo(OrderStatus.PENDING_RECEIPT.getCode());
    }

    private RefundRequest refundRequest() {
        RefundRequest refundRequest = new RefundRequest();
        refundRequest.setId(10L);
        refundRequest.setOrderId(1L);
        refundRequest.setOrderNo("CD202605200002");
        refundRequest.setUserId(100L);
        refundRequest.setShopId(200L);
        refundRequest.setStatus(RefundStatus.PENDING.getCode());
        return refundRequest;
    }

    private Order shippedRefundingOrder() {
        Order order = new Order();
        order.setId(1L);
        order.setOrderNo("CD202605200002");
        order.setUserId(100L);
        order.setShopId(200L);
        order.setOrderStatus(OrderStatus.REFUNDING.getCode());
        order.setShipCompany("顺丰");
        order.setShipNo("SF123456789");
        return order;
    }
}
