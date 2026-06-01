package com.catchdoll.server.task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.catchdoll.server.entity.Order;
import com.catchdoll.server.entity.OrderStatusLog;
import com.catchdoll.server.service.OrderService;
import com.catchdoll.server.service.OrderStatusLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单定时任务
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OrderScheduledTask {

    private final OrderService orderService;
    private final OrderStatusLogService orderStatusLogService;

    // 订单状态常量
    private static final int STATUS_PENDING_PAY = 0;
    private static final int STATUS_PENDING_RECEIVE = 2;
    private static final int STATUS_COMPLETED = 3;
    private static final int STATUS_CANCELLED = 4;
    private static final int ARCHIVED_YES = 1;

    /**
     * 订单超时30分钟自动取消
     */
    @Scheduled(fixedRate = 60000)
    public void autoCancelOrder() {
        log.info("开始执行订单超时自动取消任务...");
        LocalDateTime expireTime = LocalDateTime.now().minusMinutes(30);

        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getOrderStatus, STATUS_PENDING_PAY)
               .lt(Order::getCreateTime, expireTime);

        List<Order> expiredOrders = orderService.list(wrapper);
        for (Order order : expiredOrders) {
            try {
                OrderStatusLog statusLog = new OrderStatusLog();
                statusLog.setOrderId(order.getId());
                statusLog.setOldStatus(STATUS_PENDING_PAY);
                statusLog.setNewStatus(STATUS_CANCELLED);
                statusLog.setOperatorType(3);
                statusLog.setRemark("订单超时30分钟自动取消");
                orderStatusLogService.save(statusLog);

                order.setOrderStatus(STATUS_CANCELLED);
                orderService.updateById(order);
                log.info("订单{}已自动取消", order.getOrderNo());
            } catch (Exception e) {
                log.error("订单{}自动取消失败: {}", order.getOrderNo(), e.getMessage());
            }
        }
    }

    /**
     * 已发货7天未收货自动确认完成
     */
    @Scheduled(fixedRate = 3600000)
    public void autoConfirmOrder() {
        log.info("开始执行订单自动确认任务...");
        LocalDateTime expireTime = LocalDateTime.now().minusDays(7);

        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getOrderStatus, STATUS_PENDING_RECEIVE)
               .lt(Order::getShipTime, expireTime);

        List<Order> orders = orderService.list(wrapper);
        for (Order order : orders) {
            try {
                OrderStatusLog statusLog = new OrderStatusLog();
                statusLog.setOrderId(order.getId());
                statusLog.setOldStatus(STATUS_PENDING_RECEIVE);
                statusLog.setNewStatus(STATUS_COMPLETED);
                statusLog.setOperatorType(3);
                statusLog.setRemark("发货7天未收货自动确认完成");
                orderStatusLogService.save(statusLog);

                order.setOrderStatus(STATUS_COMPLETED);
                orderService.updateById(order);
                log.info("订单{}已自动确认完成", order.getOrderNo());
            } catch (Exception e) {
                log.error("订单{}自动确认失败: {}", order.getOrderNo(), e.getMessage());
            }
        }
    }

    /**
     * 已完成7天自动归档
     */
    @Scheduled(fixedRate = 3600000)
    public void autoArchiveOrder() {
        log.info("开始执行订单自动归档任务...");
        LocalDateTime expireTime = LocalDateTime.now().minusDays(7);

        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getOrderStatus, STATUS_COMPLETED)
               .and(w -> w.isNull(Order::getArchived).or().eq(Order::getArchived, 0))
               .lt(Order::getUpdateTime, expireTime);

        List<Order> orders = orderService.list(wrapper);
        for (Order order : orders) {
            try {
                if (order.getOrderStatus() == null || order.getOrderStatus() != STATUS_COMPLETED) {
                    log.warn("跳过非已完成订单归档: orderNo={}, status={}", order.getOrderNo(), order.getOrderStatus());
                    continue;
                }
                order.setArchived(ARCHIVED_YES);
                orderService.updateById(order);
                log.info("订单{}已自动归档", order.getOrderNo());
            } catch (Exception e) {
                log.error("订单{}自动归档失败: {}", order.getOrderNo(), e.getMessage());
            }
        }
    }
}
