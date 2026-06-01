package com.catchdoll.server.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.catchdoll.server.dto.order.OrderAddressRequest;
import com.catchdoll.server.dto.order.OrderCreateItemRequest;
import com.catchdoll.server.dto.order.OrderCreateRequest;
import com.catchdoll.server.dto.order.FreightCalculateRequest;
import com.catchdoll.server.dto.order.FreightConfirmRequest;
import com.catchdoll.server.dto.order.OrderQuery;
import com.catchdoll.server.dto.order.OrderShipRequest;
import com.catchdoll.server.dto.payment.PublicTransferSubmitRequest;
import com.catchdoll.server.entity.Cart;
import com.catchdoll.server.entity.Goods;
import com.catchdoll.server.entity.Order;
import com.catchdoll.server.entity.OrderItem;
import com.catchdoll.server.entity.OrderStatusLog;
import com.catchdoll.server.entity.PublicTransferRecord;
import com.catchdoll.server.entity.UserCoupon;
import com.catchdoll.server.enums.OrderOperatorType;
import com.catchdoll.server.enums.OrderStatus;
import com.catchdoll.server.enums.PaymentStatus;
import com.catchdoll.server.enums.PaymentType;
import com.catchdoll.server.mapper.OrderMapper;
import com.catchdoll.server.security.CurrentUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class OrderService extends ServiceImpl<OrderMapper, Order> {

    private final OrderItemService orderItemService;
    private final OrderStatusLogService orderStatusLogService;
    private final GoodsService goodsService;
    private final CartService cartService;
    private final AuthService authService;
    private final PublicTransferRecordService publicTransferRecordService;
    private final UserCouponService userCouponService;

    public OrderService(
        OrderItemService orderItemService,
        OrderStatusLogService orderStatusLogService,
        GoodsService goodsService,
        CartService cartService,
        AuthService authService,
        PublicTransferRecordService publicTransferRecordService,
        UserCouponService userCouponService
    ) {
        this.orderItemService = orderItemService;
        this.orderStatusLogService = orderStatusLogService;
        this.goodsService = goodsService;
        this.cartService = cartService;
        this.authService = authService;
        this.publicTransferRecordService = publicTransferRecordService;
        this.userCouponService = userCouponService;
    }

    public Page<Map<String, Object>> pageOrders(OrderQuery query) {
        CurrentUser currentUser = authService.currentUser();
        Integer finalStatus = query.getOrderStatus() != null ? query.getOrderStatus() : query.getStatus();

        Page<Order> pageParam = new Page<>(query.getPage(), query.getSize());
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();

        if (currentUser.isAdmin()) {
            if (query.getUserId() != null) {
                wrapper.eq(Order::getUserId, query.getUserId());
            }
            if (query.getShopId() != null) {
                wrapper.eq(Order::getShopId, query.getShopId());
            }
        } else if (currentUser.isMerchant()) {
            Long shopId = query.getShopId();
            if (shopId == null) {
                throw new IllegalArgumentException("商家查询订单必须指定 shopId");
            }
            authService.assertShopAccess(shopId);
            wrapper.eq(Order::getShopId, shopId);
        } else {
            wrapper.eq(Order::getUserId, currentUser.getId());
        }

        if (finalStatus != null && finalStatus >= 0) {
            wrapper.eq(Order::getOrderStatus, finalStatus);
        }
        wrapper.orderByDesc(Order::getCreateTime);

        Page<Order> orderPage = this.page(pageParam, wrapper);
        Page<Map<String, Object>> resultPage = new Page<>(query.getPage(), query.getSize(), orderPage.getTotal());
        resultPage.setRecords(buildOrderViews(orderPage.getRecords()));
        return resultPage;
    }

    public Map<String, Object> getOrderDetail(Long orderId) {
        Order order = getRequiredOrder(orderId);
        authService.assertOrderAccess(order);
        return buildOrderView(order, getOrderItems(order.getId()));
    }

    @Transactional
    public Map<String, Object> createOrder(OrderCreateRequest request) {
        Long userId = authService.currentUserId();
        OrderAddressRequest address = request.getAddress();
        List<OrderCreateItemRequest> items = request.getItems() == null ? Collections.emptyList() : request.getItems();
        List<Long> cartItemIds = request.getCartItemIds() == null ? Collections.emptyList() : request.getCartItemIds();

        if (address == null || items.isEmpty()) {
            throw new IllegalArgumentException("下单参数不完整");
        }

        BigDecimal totalAmount = BigDecimal.ZERO;
        BigDecimal freightAmount = BigDecimal.ZERO;
        Long shopId = null;
        Integer freightType = null;
        List<OrderItem> orderItems = new ArrayList<>();

        for (OrderCreateItemRequest item : items) {
            if (item.getGoodsId() == null || item.getQuantity() == null || item.getQuantity() <= 0) {
                throw new IllegalArgumentException("商品参数不完整");
            }
            Goods goods = goodsService.getById(item.getGoodsId());
            if (goods == null || !Objects.equals(goods.getStatus(), 1)) {
                throw new IllegalArgumentException("商品不存在或未上架");
            }
            if (goods.getStock() == null || goods.getStock() < item.getQuantity()) {
                throw new IllegalArgumentException(goods.getGoodsName() + " 库存不足");
            }

            if (shopId == null) {
                shopId = goods.getShopId();
            } else if (!Objects.equals(shopId, goods.getShopId())) {
                throw new IllegalArgumentException("暂不支持跨店铺合并下单");
            }

            BigDecimal itemTotal = goods.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
            totalAmount = totalAmount.add(itemTotal);
            freightAmount = freightAmount.add(resolveFreight(goods, item.getQuantity()));
            if (freightType == null) {
                freightType = goods.getFreightType();
            } else if (goods.getFreightType() != null && !Objects.equals(goods.getFreightType(), freightType)
                && Objects.equals(goods.getFreightType(), 3)) {
                freightType = 3;
            }

            OrderItem orderItem = new OrderItem();
            orderItem.setGoodsId(goods.getId());
            orderItem.setGoodsName(goods.getGoodsName());
            orderItem.setGoodsImage(getCoverImage(goods));
            orderItem.setPrice(goods.getPrice());
            orderItem.setQuantity(item.getQuantity());
            orderItem.setTotalPrice(itemTotal);
            orderItem.setGoodsType(goods.getGoodsType());
            orderItem.setUnit(goods.getUnit());
            orderItem.setCertificationLabelSnapshot(goods.getCertificationLabel());
            orderItem.setInspectionVideoSnapshot(goods.getInspectionVideoUrl());
            orderItems.add(orderItem);
        }

        BigDecimal discountAmount = applyCoupon(request.getUserCouponId(), userId, totalAmount);

        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setUserId(userId);
        order.setShopId(shopId);
        order.setTotalAmount(totalAmount);
        order.setDiscountAmount(discountAmount);
        order.setFreight(freightAmount);
        order.setPayAmount(calculatePayAmount(totalAmount, discountAmount, freightAmount));
        order.setBuyerUserType(request.getBuyerUserType());
        order.setEnterpriseInvoiceFlag(request.getEnterpriseInvoiceFlag());
        order.setPayType(request.getPayType());
        order.setPayStatus(PaymentStatus.PENDING.getCode());
        order.setFreightStatus(Objects.equals(freightType, 3) ? 1 : 0);
        order.setOrderStatus(resolveInitialOrderStatus(request.getPayType(), freightType));
        order.setReceiverName(address.getReceiverName());
        order.setReceiverPhone(address.getReceiverPhone());
        order.setReceiverAddress(address.getProvince() + address.getCity() + address.getDistrict() + address.getDetailAddress());
        order.setRemark(request.getRemark());
        order.setBuyerRemark(request.getRemark());
        this.save(order);

        for (OrderItem item : orderItems) {
            item.setOrderId(order.getId());
            orderItemService.save(item);
        }

        if (!cartItemIds.isEmpty()) {
            cartService.remove(
                new LambdaQueryWrapper<Cart>()
                    .eq(Cart::getUserId, userId)
                    .in(Cart::getId, cartItemIds)
            );
        }

        markCouponUsed(request.getUserCouponId(), userId, order.getId());

        addStatusLog(
            order.getId(),
            null,
            order.getOrderStatus(),
            userId,
            OrderOperatorType.USER.getCode(),
            "创建订单"
        );
        return buildOrderView(order, orderItems);
    }

    private BigDecimal applyCoupon(Long userCouponId, Long userId, BigDecimal totalAmount) {
        if (userCouponId == null) {
            return BigDecimal.ZERO;
        }
        UserCoupon coupon = userCouponService.getById(userCouponId);
        if (coupon == null || !Objects.equals(coupon.getUserId(), userId) || !Objects.equals(coupon.getStatus(), 0)) {
            throw new IllegalArgumentException("优惠券不可用或不存在");
        }
        LocalDateTime now = LocalDateTime.now();
        if ((coupon.getStartTime() != null && now.isBefore(coupon.getStartTime()))
            || (coupon.getEndTime() != null && now.isAfter(coupon.getEndTime()))) {
            throw new IllegalArgumentException("优惠券不在可用时间内");
        }
        if (coupon.getMinAmount() != null && totalAmount.compareTo(coupon.getMinAmount()) < 0) {
            throw new IllegalArgumentException("订单金额未达到优惠券使用门槛");
        }
        BigDecimal value = coupon.getCouponValue() == null ? BigDecimal.ZERO : coupon.getCouponValue();
        if (Objects.equals(coupon.getCouponType(), 2)) {
            BigDecimal rate = value.divide(BigDecimal.TEN);
            return totalAmount.subtract(totalAmount.multiply(rate)).max(BigDecimal.ZERO).min(totalAmount);
        }
        return value.max(BigDecimal.ZERO).min(totalAmount);
    }

    private void markCouponUsed(Long userCouponId, Long userId, Long orderId) {
        if (userCouponId == null) {
            return;
        }
        boolean updated = userCouponService.update(
            new LambdaUpdateWrapper<UserCoupon>()
                .eq(UserCoupon::getId, userCouponId)
                .eq(UserCoupon::getUserId, userId)
                .eq(UserCoupon::getStatus, 0)
                .set(UserCoupon::getStatus, 1)
                .set(UserCoupon::getUsedTime, LocalDateTime.now())
                .set(UserCoupon::getOrderId, orderId)
        );
        if (!updated) {
            throw new IllegalStateException("优惠券已被使用，请重新选择");
        }
    }

    @Transactional
    public void payOrder(Long orderId, PaymentType paymentType) {
        Order order = getRequiredOrder(orderId);
        authService.assertOrderOwner(order);
        if (paymentType == PaymentType.PUBLIC_TRANSFER) {
            throw new IllegalStateException("对公转账请通过提交凭证流程处理");
        }
        if (!Objects.equals(order.getOrderStatus(), OrderStatus.PENDING_PAYMENT.getCode())) {
            throw new IllegalStateException("订单状态不正确");
        }
        markOrderPaid(order, paymentType, authService.currentUserId(), OrderOperatorType.USER.getCode(), "支付成功");
    }

    public Map<String, Object> calculateFreight(FreightCalculateRequest request) {
        if (request.getGoodsId() == null) {
            throw new IllegalArgumentException("商品不能为空");
        }
        Goods goods = goodsService.getById(request.getGoodsId());
        if (goods == null) {
            throw new IllegalArgumentException("商品不存在");
        }
        int quantity = request.getQuantity() == null || request.getQuantity() <= 0 ? 1 : request.getQuantity();
        BigDecimal freight = resolveFreight(goods, quantity);
        Map<String, Object> result = new HashMap<>();
        result.put("goodsId", goods.getId());
        result.put("freightType", goods.getFreightType());
        result.put("quantity", quantity);
        result.put("freightAmount", freight);
        result.put("pendingConfirm", Objects.equals(goods.getFreightType(), 3));
        result.put("message", Objects.equals(goods.getFreightType(), 3) ? "该商品需要商家确认运费" : "运费已计算");
        return result;
    }

    @Transactional
    public void confirmFreight(Long orderId, FreightConfirmRequest request) {
        Order order = getRequiredOrder(orderId);
        authService.assertShopAccess(order.getShopId());
        if (!Objects.equals(order.getOrderStatus(), OrderStatus.PENDING_FREIGHT_CONFIRM.getCode())) {
            throw new IllegalStateException("当前订单无需确认运费");
        }
        if (request.getFreightAmount() == null || request.getFreightAmount().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("运费金额不正确");
        }
        order.setFreight(request.getFreightAmount());
        order.setPayAmount(calculatePayAmount(order.getTotalAmount(), order.getDiscountAmount(), request.getFreightAmount()));
        order.setFreightStatus(2);
        order.setFreightConfirmTime(LocalDateTime.now());
        order.setFreightConfirmBy(authService.currentUserId());
        order.setMerchantRemark(request.getRemark());
        order.setOrderStatus(OrderStatus.PENDING_PAYMENT.getCode());
        this.updateById(order);
        addStatusLog(order.getId(), OrderStatus.PENDING_FREIGHT_CONFIRM.getCode(),
            OrderStatus.PENDING_PAYMENT.getCode(), authService.currentUserId(),
            OrderOperatorType.MERCHANT.getCode(), "商家确认运费");
    }

    @Transactional
    public PublicTransferRecord submitPublicTransfer(PublicTransferSubmitRequest request) {
        Order order = getRequiredOrder(request.getOrderId());
        authService.assertOrderOwner(order);
        if (!(Objects.equals(order.getOrderStatus(), OrderStatus.PENDING_COLLECTION_CONFIRM.getCode())
            || Objects.equals(order.getOrderStatus(), OrderStatus.PENDING_PAYMENT.getCode()))) {
            throw new IllegalStateException("当前订单不允许提交对公转账");
        }
        BigDecimal amount = request.getTransferAmount() == null ? order.getPayAmount() : request.getTransferAmount();
        if (amount.compareTo(order.getPayAmount()) != 0) {
            throw new IllegalArgumentException("转账金额必须等于订单待支付金额");
        }
        if (request.getVoucherUrl() == null || request.getVoucherUrl().isBlank()) {
            throw new IllegalArgumentException("转账凭证不能为空");
        }
        PublicTransferRecord record = publicTransferRecordService.getOne(
            new LambdaQueryWrapper<PublicTransferRecord>().eq(PublicTransferRecord::getOrderId, order.getId())
        );
        if (record == null) {
            record = new PublicTransferRecord();
            record.setOrderId(order.getId());
            record.setOrderNo(order.getOrderNo());
            record.setUserId(order.getUserId());
            record.setShopId(order.getShopId());
        }
        record.setTransferAmount(amount);
        record.setVoucherUrl(request.getVoucherUrl());
        record.setVoucherRemark(request.getVoucherRemark());
        record.setBankName(request.getBankName());
        record.setBankAccount(request.getBankAccount());
        record.setTransferSerialNo(request.getTransferSerialNo());
        record.setStatus(0);
        publicTransferRecordService.saveOrUpdate(record);

        Integer oldStatus = order.getOrderStatus();
        order.setPayType(PaymentType.PUBLIC_TRANSFER.getCode());
        order.setPayStatus(PaymentStatus.PENDING_AUDIT.getCode());
        order.setPayVoucherUrl(request.getVoucherUrl());
        order.setOrderStatus(OrderStatus.PENDING_COLLECTION_CONFIRM.getCode());
        this.updateById(order);
        if (!Objects.equals(oldStatus, order.getOrderStatus())) {
            addStatusLog(order.getId(), oldStatus, order.getOrderStatus(), authService.currentUserId(),
                OrderOperatorType.USER.getCode(), "用户提交对公转账凭证");
        }
        return record;
    }

    @Transactional
    public void auditPublicTransfer(Long recordId, boolean approved, String remark) {
        authService.requireAdmin();
        PublicTransferRecord record = publicTransferRecordService.getById(recordId);
        if (record == null) {
            throw new IllegalArgumentException("转账记录不存在");
        }
        Order order = getRequiredOrder(record.getOrderId());
        if (!Objects.equals(record.getStatus(), 0)) {
            throw new IllegalStateException("转账凭证已审核，不能重复处理");
        }
        if (!Objects.equals(order.getOrderStatus(), OrderStatus.PENDING_COLLECTION_CONFIRM.getCode())) {
            throw new IllegalStateException("当前订单不是待确认收款状态");
        }
        if (record.getTransferAmount() == null || record.getTransferAmount().compareTo(order.getPayAmount()) != 0) {
            throw new IllegalArgumentException("转账金额与订单应付金额不一致");
        }
        record.setAuditBy(authService.currentUserId());
        record.setAuditTime(LocalDateTime.now());
        record.setAuditRemark(remark);
        if (approved) {
            record.setStatus(1);
            publicTransferRecordService.updateById(record);
            order.setPayStatus(PaymentStatus.PAID.getCode());
            order.setPayVoucherUrl(record.getVoucherUrl());
            markOrderPaid(order, PaymentType.PUBLIC_TRANSFER, authService.currentUserId(),
                OrderOperatorType.SYSTEM.getCode(), "管理员确认对公收款");
            order.setPayConfirmBy(authService.currentUserId());
            order.setPayConfirmTime(LocalDateTime.now());
            this.updateById(order);
            return;
        }
        record.setStatus(2);
        publicTransferRecordService.updateById(record);
        Integer oldStatus = order.getOrderStatus();
        order.setPayStatus(PaymentStatus.REJECTED.getCode());
        order.setOrderStatus(OrderStatus.PENDING_PAYMENT.getCode());
        order.setMerchantRemark(remark);
        this.updateById(order);
        if (!Objects.equals(oldStatus, order.getOrderStatus())) {
            addStatusLog(order.getId(), oldStatus, order.getOrderStatus(), authService.currentUserId(),
                OrderOperatorType.SYSTEM.getCode(), "管理员拒绝对公收款: " + remark);
        }
    }

    public Page<PublicTransferRecord> pagePublicTransferRecords(Integer page, Integer size, Integer status) {
        authService.requireAdmin();
        Page<PublicTransferRecord> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<PublicTransferRecord> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(PublicTransferRecord::getStatus, status);
        }
        wrapper.orderByDesc(PublicTransferRecord::getCreateTime);
        return publicTransferRecordService.page(pageParam, wrapper);
    }

    public PublicTransferRecord getPublicTransferRecord(Long orderId, Long recordId) {
        PublicTransferRecord record;
        if (recordId != null) {
            record = publicTransferRecordService.getById(recordId);
        } else if (orderId != null) {
            record = publicTransferRecordService.getOne(
                new LambdaQueryWrapper<PublicTransferRecord>().eq(PublicTransferRecord::getOrderId, orderId)
            );
        } else {
            throw new IllegalArgumentException("必须指定订单或转账记录");
        }
        if (record == null) {
            throw new IllegalArgumentException("转账记录不存在");
        }
        Order order = getRequiredOrder(record.getOrderId());
        authService.assertOrderAccess(order);
        return record;
    }

    @Transactional
    public void markOrderPaidByOrderNo(String orderNo, PaymentType paymentType, Long callbackAmount) {
        Order order = this.getOne(new LambdaQueryWrapper<Order>().eq(Order::getOrderNo, orderNo));
        if (order == null) {
            throw new IllegalArgumentException("订单不存在");
        }
        long expectedAmount = order.getPayAmount().multiply(BigDecimal.valueOf(100)).longValue();
        if (callbackAmount != null && expectedAmount != callbackAmount) {
            throw new IllegalArgumentException("支付金额校验失败");
        }
        if (Objects.equals(order.getOrderStatus(), OrderStatus.PENDING_SHIPMENT.getCode())
            || Objects.equals(order.getOrderStatus(), OrderStatus.PENDING_RECEIPT.getCode())
            || Objects.equals(order.getOrderStatus(), OrderStatus.COMPLETED.getCode())) {
            return;
        }
        if (!Objects.equals(order.getOrderStatus(), OrderStatus.PENDING_PAYMENT.getCode())) {
            throw new IllegalStateException("当前订单状态不允许支付");
        }
        markOrderPaid(order, paymentType, null, OrderOperatorType.SYSTEM.getCode(), "支付回调成功");
    }

    @Transactional
    public void cancelOrder(Long orderId) {
        Order order = getRequiredOrder(orderId);
        authService.assertOrderOwner(order);
        if (!Objects.equals(order.getOrderStatus(), OrderStatus.PENDING_PAYMENT.getCode())) {
            throw new IllegalStateException("订单状态不正确，无法取消");
        }
        addStatusLog(
            order.getId(),
            order.getOrderStatus(),
            OrderStatus.CANCELLED.getCode(),
            authService.currentUserId(),
            OrderOperatorType.USER.getCode(),
            "用户取消订单"
        );
        order.setOrderStatus(OrderStatus.CANCELLED.getCode());
        this.updateById(order);
    }

    @Transactional
    public void confirmOrder(Long orderId) {
        Order order = getRequiredOrder(orderId);
        authService.assertOrderOwner(order);
        if (!Objects.equals(order.getOrderStatus(), OrderStatus.PENDING_RECEIPT.getCode())) {
            throw new IllegalStateException("订单状态不正确");
        }
        addStatusLog(
            order.getId(),
            order.getOrderStatus(),
            OrderStatus.COMPLETED.getCode(),
            authService.currentUserId(),
            OrderOperatorType.USER.getCode(),
            "确认收货"
        );
        order.setOrderStatus(OrderStatus.COMPLETED.getCode());
        this.updateById(order);
    }

    @Transactional
    public void shipOrder(Long orderId, OrderShipRequest request) {
        Order order = getRequiredOrder(orderId);
        authService.assertShopAccess(order.getShopId());
        if (!Objects.equals(order.getOrderStatus(), OrderStatus.PENDING_SHIPMENT.getCode())) {
            throw new IllegalStateException("订单状态不正确，无法发货");
        }
        if (request.getShipCompany() == null || request.getShipCompany().isBlank()
            || request.getShipNo() == null || request.getShipNo().isBlank()) {
            throw new IllegalArgumentException("物流信息不完整");
        }

        addStatusLog(
            order.getId(),
            order.getOrderStatus(),
            OrderStatus.PENDING_RECEIPT.getCode(),
            authService.currentUserId(),
            OrderOperatorType.MERCHANT.getCode(),
            "商家发货"
        );
        order.setShipCompany(request.getShipCompany());
        order.setShipNo(request.getShipNo());
        order.setShipTime(LocalDateTime.now());
        order.setOrderStatus(OrderStatus.PENDING_RECEIPT.getCode());
        this.updateById(order);
    }

    public List<OrderStatusLog> getOrderLogs(Long orderId) {
        Order order = getRequiredOrder(orderId);
        authService.assertOrderAccess(order);
        return orderStatusLogService.list(
            new LambdaQueryWrapper<OrderStatusLog>()
                .eq(OrderStatusLog::getOrderId, orderId)
                .orderByAsc(OrderStatusLog::getCreateTime)
        );
    }

    private void markOrderPaid(Order order, PaymentType paymentType, Long operatorId, Integer operatorType, String remark) {
        addStatusLog(
            order.getId(),
            order.getOrderStatus(),
            OrderStatus.PENDING_SHIPMENT.getCode(),
            operatorId,
            operatorType,
            remark
        );
        order.setPayType(paymentType.getCode());
        order.setPayStatus(PaymentStatus.PAID.getCode());
        order.setPayTime(LocalDateTime.now());
        order.setOrderStatus(OrderStatus.PENDING_SHIPMENT.getCode());
        this.updateById(order);
    }

    private Order getRequiredOrder(Long orderId) {
        Order order = this.getById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("订单不存在");
        }
        return order;
    }

    private List<OrderItem> getOrderItems(Long orderId) {
        return orderItemService.list(
            new LambdaQueryWrapper<OrderItem>()
                .eq(OrderItem::getOrderId, orderId)
                .orderByAsc(OrderItem::getCreateTime)
        );
    }

    private List<Map<String, Object>> buildOrderViews(List<Order> orders) {
        if (orders.isEmpty()) {
            return Collections.emptyList();
        }
        Map<Long, List<OrderItem>> itemMap = orderItemService.list(
            new LambdaQueryWrapper<OrderItem>()
                .in(OrderItem::getOrderId, orders.stream().map(Order::getId).collect(Collectors.toSet()))
                .orderByAsc(OrderItem::getCreateTime)
        ).stream().collect(Collectors.groupingBy(OrderItem::getOrderId));

        List<Map<String, Object>> result = new ArrayList<>();
        for (Order order : orders) {
            result.add(buildOrderView(order, itemMap.getOrDefault(order.getId(), Collections.emptyList())));
        }
        return result;
    }

    private Map<String, Object> buildOrderView(Order order, List<OrderItem> items) {
        Map<String, Object> data = new HashMap<>();
        data.put("id", order.getId());
        data.put("orderNo", order.getOrderNo());
        data.put("userId", order.getUserId());
        data.put("shopId", order.getShopId());
        data.put("totalAmount", order.getTotalAmount());
        data.put("discountAmount", order.getDiscountAmount());
        data.put("payAmount", order.getPayAmount());
        data.put("freight", order.getFreight());
        data.put("payType", order.getPayType());
        data.put("payStatus", order.getPayStatus());
        data.put("payVoucherUrl", order.getPayVoucherUrl());
        data.put("payTime", order.getPayTime());
        data.put("payConfirmTime", order.getPayConfirmTime());
        data.put("payConfirmBy", order.getPayConfirmBy());
        data.put("orderStatus", order.getOrderStatus());
        data.put("freightStatus", order.getFreightStatus());
        data.put("freightConfirmTime", order.getFreightConfirmTime());
        data.put("freightConfirmBy", order.getFreightConfirmBy());
        data.put("buyerUserType", order.getBuyerUserType());
        data.put("enterpriseInvoiceFlag", order.getEnterpriseInvoiceFlag());
        data.put("shipCompany", order.getShipCompany());
        data.put("shipNo", order.getShipNo());
        data.put("shipTime", order.getShipTime());
        data.put("receiverName", order.getReceiverName());
        data.put("receiverPhone", order.getReceiverPhone());
        data.put("receiverAddress", order.getReceiverAddress());
        data.put("remark", order.getRemark());
        data.put("buyerRemark", order.getBuyerRemark());
        data.put("merchantRemark", order.getMerchantRemark());
        data.put("closeReason", order.getCloseReason());
        data.put("createTime", order.getCreateTime());
        data.put("updateTime", order.getUpdateTime());
        data.put("items", items);
        if (!items.isEmpty()) {
            OrderItem first = items.get(0);
            data.put("goodsImage", first.getGoodsImage());
            data.put("goodsName", first.getGoodsName());
            data.put("price", first.getPrice());
            data.put("quantity", first.getQuantity());
        }
        return data;
    }

    private void addStatusLog(Long orderId, Integer oldStatus, Integer newStatus, Long operatorId, Integer operatorType, String remark) {
        OrderStatusLog log = new OrderStatusLog();
        log.setOrderId(orderId);
        log.setOldStatus(oldStatus);
        log.setNewStatus(newStatus);
        log.setOperatorId(operatorId);
        log.setOperatorType(operatorType);
        log.setRemark(remark);
        orderStatusLogService.save(log);
    }

    private String getCoverImage(Goods goods) {
        if (goods.getImages() == null || goods.getImages().isBlank()) {
            return "";
        }
        return goods.getImages().split(",")[0].trim();
    }

    private String generateOrderNo() {
        return "CD" + System.currentTimeMillis() + (int) (Math.random() * 1000);
    }

    private BigDecimal resolveFreight(Goods goods, Integer quantity) {
        if (Objects.equals(goods.getFreightType(), 3)) {
            return BigDecimal.ZERO;
        }
        if (Objects.equals(goods.getFreightType(), 1)) {
            return goods.getFixedFreightAmount() == null ? BigDecimal.ZERO : goods.getFixedFreightAmount();
        }
        if (goods.getFixedFreightAmount() != null && goods.getFixedFreightAmount().compareTo(BigDecimal.ZERO) > 0) {
            return goods.getFixedFreightAmount();
        }
        return BigDecimal.ZERO;
    }

    private Integer resolveInitialOrderStatus(Integer payType, Integer freightType) {
        if (Objects.equals(freightType, 3)) {
            return OrderStatus.PENDING_FREIGHT_CONFIRM.getCode();
        }
        return OrderStatus.PENDING_PAYMENT.getCode();
    }

    private BigDecimal calculatePayAmount(BigDecimal totalAmount, BigDecimal discountAmount, BigDecimal freightAmount) {
        BigDecimal total = totalAmount == null ? BigDecimal.ZERO : totalAmount;
        BigDecimal discount = discountAmount == null ? BigDecimal.ZERO : discountAmount;
        BigDecimal freight = freightAmount == null ? BigDecimal.ZERO : freightAmount;
        return total.subtract(discount).max(BigDecimal.ZERO).add(freight);
    }
}
