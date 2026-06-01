package com.catchdoll.server.controller;

import com.catchdoll.server.common.Result;
import com.catchdoll.server.entity.Order;
import com.catchdoll.server.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/express")
@RequiredArgsConstructor
public class ExpressController {

    private final OrderService orderService;

    /**
     * 查询物流信息
     */
    @GetMapping("/query")
    public Result<Map<String, Object>> query(@RequestParam Long orderId) {
        Order order = orderService.getById(orderId);
        if (order == null) {
            return Result.error("订单不存在");
        }

        Map<String, Object> result = new HashMap<>();
        result.put("orderId", orderId);
        result.put("orderNo", order.getOrderNo());
        result.put("shipCompany", order.getShipCompany());
        result.put("shipNo", order.getShipNo());
        result.put("shipTime", order.getShipTime());

        // 生成模拟物流轨迹
        List<Map<String, Object>> traces = generateMockTraces(order);
        result.put("traces", traces);

        return Result.success(result);
    }

    /**
     * 生成模拟物流轨迹
     */
    private List<Map<String, Object>> generateMockTraces(Order order) {
        List<Map<String, Object>> traces = new ArrayList<>();

        if (order.getShipTime() == null) {
            return traces;
        }

        // 模拟物流轨迹
        String company = order.getShipCompany();
        String[] statusList;
        if (company != null && company.contains("顺丰")) {
            statusList = new String[]{"已收取快递", "运输中", "到达目的地", "快递员正在派送", "已签收"};
        } else {
            statusList = new String[]{"已揽收", "运输中", "到达", "派送中", "已签收"};
        }

        for (int i = 0; i < statusList.length; i++) {
            Map<String, Object> trace = new HashMap<>();
            trace.put("status", statusList[i]);
            trace.put("time", order.getShipTime().plusHours(i * 6));
            trace.put("location", "深圳");
            traces.add(trace);
        }

        return traces;
    }
}