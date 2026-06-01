package com.catchdoll.server.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.catchdoll.server.dto.order.FreightConfirmRequest;
import com.catchdoll.server.dto.order.OrderShipRequest;
import com.catchdoll.server.dto.payment.PublicTransferSubmitRequest;
import com.catchdoll.server.entity.Order;
import com.catchdoll.server.entity.OrderStatusLog;
import com.catchdoll.server.entity.PublicTransferRecord;
import com.catchdoll.server.enums.OrderStatus;
import com.catchdoll.server.enums.PaymentType;
import com.catchdoll.server.mapper.OrderMapper;
import com.catchdoll.server.task.OrderScheduledTask;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceReliabilityTest {

    @Mock
    private OrderMapper orderMapper;
    @Mock
    private OrderItemService orderItemService;
    @Mock
    private OrderStatusLogService orderStatusLogService;
    @Mock
    private GoodsService goodsService;
    @Mock
    private CartService cartService;
    @Mock
    private AuthService authService;
    @Mock
    private PublicTransferRecordService publicTransferRecordService;
    @Mock
    private UserCouponService userCouponService;
    @Mock
    private OrderService scheduledOrderService;
    @Mock
    private OrderStatusLogService scheduledOrderStatusLogService;

    private OrderService orderService;

    @BeforeEach
    void setUp() {
        orderService = new OrderService(
            orderItemService,
            orderStatusLogService,
            goodsService,
            cartService,
            authService,
            publicTransferRecordService,
            userCouponService
        );
        ReflectionTestUtils.setField(orderService, "baseMapper", orderMapper);
    }

    @Test
    void submitPublicTransferRejectsAmountThatDoesNotMatchOrderPayAmount() {
        Order order = pendingCollectionConfirmOrder();
        when(orderMapper.selectById(1L)).thenReturn(order);
        doNothing().when(authService).assertOrderOwner(order);

        PublicTransferSubmitRequest request = new PublicTransferSubmitRequest();
        request.setOrderId(1L);
        request.setTransferAmount(new BigDecimal("99.99"));
        request.setVoucherUrl("https://cdn.example.com/voucher.png");

        assertThatThrownBy(() -> orderService.submitPublicTransfer(request))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("转账金额");
        verify(publicTransferRecordService, never()).saveOrUpdate(any(PublicTransferRecord.class));
    }

    @Test
    void merchantAccessCannotCancelCustomerOrder() {
        Order order = pendingPaymentOrder();
        when(orderMapper.selectById(1L)).thenReturn(order);
        doThrow(new AccessDeniedException("only owner"))
            .when(authService).assertOrderOwner(order);

        assertThatThrownBy(() -> orderService.cancelOrder(1L))
            .isInstanceOf(AccessDeniedException.class);
        verify(orderMapper, never()).updateById(any(Order.class));
    }

    @Test
    void merchantAccessCannotConfirmCustomerReceipt() {
        Order order = pendingReceiptOrder();
        when(orderMapper.selectById(1L)).thenReturn(order);
        doThrow(new AccessDeniedException("only owner"))
            .when(authService).assertOrderOwner(order);

        assertThatThrownBy(() -> orderService.confirmOrder(1L))
            .isInstanceOf(AccessDeniedException.class);
        verify(orderMapper, never()).updateById(any(Order.class));
    }

    @Test
    void merchantAccessCannotSubmitCustomerPublicTransferVoucher() {
        Order order = pendingPaymentOrder();
        when(orderMapper.selectById(1L)).thenReturn(order);
        doThrow(new AccessDeniedException("only owner"))
            .when(authService).assertOrderOwner(order);

        PublicTransferSubmitRequest request = new PublicTransferSubmitRequest();
        request.setOrderId(1L);
        request.setTransferAmount(new BigDecimal("100.00"));
        request.setVoucherUrl("https://cdn.example.com/voucher.png");

        assertThatThrownBy(() -> orderService.submitPublicTransfer(request))
            .isInstanceOf(AccessDeniedException.class);
        verify(publicTransferRecordService, never()).saveOrUpdate(any(PublicTransferRecord.class));
    }

    @Test
    void onlinePaymentCallbackMarksPaymentStatusPaidOnce() {
        Order order = new Order();
        order.setId(1L);
        order.setOrderNo("CD202605080001");
        order.setPayAmount(new BigDecimal("120.00"));
        order.setOrderStatus(OrderStatus.PENDING_PAYMENT.getCode());
        order.setPayStatus(0);

        when(orderMapper.selectOne(any(), eq(true))).thenReturn(order);

        orderService.markOrderPaidByOrderNo(order.getOrderNo(), PaymentType.WECHAT, 12000L);

        ArgumentCaptor<Order> captor = ArgumentCaptor.forClass(Order.class);
        verify(orderMapper).updateById(captor.capture());
        assertThat(captor.getValue().getOrderStatus()).isEqualTo(OrderStatus.PENDING_SHIPMENT.getCode());
        assertThat(captor.getValue().getPayStatus()).isEqualTo(2);
        assertThat(captor.getValue().getPayType()).isEqualTo(PaymentType.WECHAT.getCode());
    }

    @Test
    void onlinePaymentRejectsPendingFreightConfirmOrder() {
        Order order = pendingFreightConfirmOrder();
        when(orderMapper.selectById(1L)).thenReturn(order);
        doNothing().when(authService).assertOrderOwner(order);

        assertThatThrownBy(() -> orderService.payOrder(1L, PaymentType.WECHAT))
            .isInstanceOf(IllegalStateException.class)
            .hasMessageContaining("订单状态");
        verify(orderMapper, never()).updateById(any(Order.class));
        verify(orderStatusLogService, never()).save(any(OrderStatusLog.class));
    }

    @Test
    void merchantCannotShipPendingPaymentOrder() {
        Order order = pendingPaymentOrder();
        when(orderMapper.selectById(1L)).thenReturn(order);
        doNothing().when(authService).assertShopAccess(order.getShopId());

        OrderShipRequest request = new OrderShipRequest();
        request.setShipCompany("SF");
        request.setShipNo("SF123456789");

        assertThatThrownBy(() -> orderService.shipOrder(1L, request))
            .isInstanceOf(IllegalStateException.class)
            .hasMessageContaining("订单状态");
        verify(orderMapper, never()).updateById(any(Order.class));
        verify(orderStatusLogService, never()).save(any(OrderStatusLog.class));
    }

    @Test
    void merchantCannotConfirmFreightForPendingPaymentOrder() {
        Order order = pendingPaymentOrder();
        when(orderMapper.selectById(1L)).thenReturn(order);
        doNothing().when(authService).assertShopAccess(order.getShopId());

        FreightConfirmRequest request = new FreightConfirmRequest();
        request.setFreightAmount(new BigDecimal("20.00"));

        assertThatThrownBy(() -> orderService.confirmFreight(1L, request))
            .isInstanceOf(IllegalStateException.class)
            .hasMessageContaining("无需确认运费");
        verify(orderMapper, never()).updateById(any(Order.class));
        verify(orderStatusLogService, never()).save(any(OrderStatusLog.class));
    }

    @Test
    void confirmFreightKeepsCouponDiscountWhenRecalculatingPayAmount() {
        Order order = pendingFreightConfirmOrder();
        order.setTotalAmount(new BigDecimal("200.00"));
        order.setDiscountAmount(new BigDecimal("30.00"));
        order.setPayAmount(new BigDecimal("170.00"));

        when(orderMapper.selectById(1L)).thenReturn(order);
        doNothing().when(authService).assertShopAccess(order.getShopId());
        when(authService.currentUserId()).thenReturn(99L);

        FreightConfirmRequest request = new FreightConfirmRequest();
        request.setFreightAmount(new BigDecimal("20.00"));

        orderService.confirmFreight(1L, request);

        ArgumentCaptor<Order> captor = ArgumentCaptor.forClass(Order.class);
        verify(orderMapper).updateById(captor.capture());
        assertThat(captor.getValue().getPayAmount()).isEqualTo(new BigDecimal("190.00"));
        assertThat(captor.getValue().getDiscountAmount()).isEqualTo(new BigDecimal("30.00"));
    }

    @Test
    void submitPublicTransferWritesOrderStatusLogWhenOrderMovesToPendingCollectionConfirm() {
        Order order = pendingPaymentOrder();
        when(orderMapper.selectById(1L)).thenReturn(order);
        doNothing().when(authService).assertOrderOwner(order);
        when(publicTransferRecordService.getOne(any())).thenReturn(null);

        PublicTransferSubmitRequest request = new PublicTransferSubmitRequest();
        request.setOrderId(1L);
        request.setTransferAmount(new BigDecimal("100.00"));
        request.setVoucherUrl("https://cdn.example.com/voucher.png");

        orderService.submitPublicTransfer(request);

        ArgumentCaptor<OrderStatusLog> logCaptor = ArgumentCaptor.forClass(OrderStatusLog.class);
        verify(orderStatusLogService).save(logCaptor.capture());
        assertThat(logCaptor.getValue().getOldStatus()).isEqualTo(OrderStatus.PENDING_PAYMENT.getCode());
        assertThat(logCaptor.getValue().getNewStatus()).isEqualTo(OrderStatus.PENDING_COLLECTION_CONFIRM.getCode());
    }

    @Test
    void rejectPublicTransferWritesOrderStatusLogWhenOrderReturnsToPendingPayment() {
        Order order = pendingCollectionConfirmOrder();
        PublicTransferRecord record = new PublicTransferRecord();
        record.setId(3L);
        record.setOrderId(order.getId());
        record.setVoucherUrl("https://cdn.example.com/voucher.png");
        record.setTransferAmount(order.getPayAmount());
        record.setStatus(0);

        when(publicTransferRecordService.getById(3L)).thenReturn(record);
        when(orderMapper.selectById(order.getId())).thenReturn(order);
        doNothing().when(authService).requireAdmin();
        when(authService.currentUserId()).thenReturn(99L);

        orderService.auditPublicTransfer(3L, false, "amount not received");

        ArgumentCaptor<OrderStatusLog> logCaptor = ArgumentCaptor.forClass(OrderStatusLog.class);
        verify(orderStatusLogService).save(logCaptor.capture());
        assertThat(logCaptor.getValue().getOldStatus()).isEqualTo(OrderStatus.PENDING_COLLECTION_CONFIRM.getCode());
        assertThat(logCaptor.getValue().getNewStatus()).isEqualTo(OrderStatus.PENDING_PAYMENT.getCode());
    }

    @Test
    void autoArchiveOrderKeepsCompletedStatusInsteadOfReusingPendingFreightCode() {
        Order completedOrder = new Order();
        completedOrder.setId(2L);
        completedOrder.setOrderNo("CD202605080002");
        completedOrder.setOrderStatus(OrderStatus.COMPLETED.getCode());
        completedOrder.setUpdateTime(LocalDateTime.now().minusDays(8));

        when(scheduledOrderService.list(any(LambdaQueryWrapper.class))).thenReturn(List.of(completedOrder));

        OrderScheduledTask task = new OrderScheduledTask(scheduledOrderService, scheduledOrderStatusLogService);
        task.autoArchiveOrder();

        ArgumentCaptor<Order> captor = ArgumentCaptor.forClass(Order.class);
        verify(scheduledOrderService).updateById(captor.capture());
        assertThat(captor.getValue().getOrderStatus()).isEqualTo(OrderStatus.COMPLETED.getCode());
        verify(scheduledOrderStatusLogService, never()).save(any(OrderStatusLog.class));
    }

    @Test
    void autoArchiveOrderSkipsPendingFreightConfirmOrders() {
        Order pendingFreightOrder = new Order();
        pendingFreightOrder.setId(4L);
        pendingFreightOrder.setOrderNo("CD202605080004");
        pendingFreightOrder.setOrderStatus(OrderStatus.PENDING_FREIGHT_CONFIRM.getCode());
        pendingFreightOrder.setUpdateTime(LocalDateTime.now().minusDays(8));

        when(scheduledOrderService.list(any(LambdaQueryWrapper.class))).thenReturn(List.of(pendingFreightOrder));

        OrderScheduledTask task = new OrderScheduledTask(scheduledOrderService, scheduledOrderStatusLogService);
        task.autoArchiveOrder();

        verify(scheduledOrderService, never()).updateById(any(Order.class));
    }

    private Order pendingCollectionConfirmOrder() {
        Order order = new Order();
        order.setId(1L);
        order.setOrderNo("CD202605080001");
        order.setUserId(10L);
        order.setShopId(20L);
        order.setPayAmount(new BigDecimal("100.00"));
        order.setOrderStatus(OrderStatus.PENDING_COLLECTION_CONFIRM.getCode());
        order.setPayStatus(5);
        return order;
    }

    private Order pendingPaymentOrder() {
        Order order = pendingCollectionConfirmOrder();
        order.setOrderStatus(OrderStatus.PENDING_PAYMENT.getCode());
        order.setPayStatus(0);
        return order;
    }

    private Order pendingFreightConfirmOrder() {
        Order order = pendingCollectionConfirmOrder();
        order.setOrderStatus(OrderStatus.PENDING_FREIGHT_CONFIRM.getCode());
        order.setPayStatus(0);
        return order;
    }

    private Order pendingReceiptOrder() {
        Order order = pendingCollectionConfirmOrder();
        order.setOrderStatus(OrderStatus.PENDING_RECEIPT.getCode());
        order.setPayStatus(2);
        return order;
    }
}
