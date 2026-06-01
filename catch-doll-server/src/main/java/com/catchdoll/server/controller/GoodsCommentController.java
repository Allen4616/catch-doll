package com.catchdoll.server.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.catchdoll.server.common.Result;
import com.catchdoll.server.entity.GoodsComment;
import com.catchdoll.server.entity.User;
import com.catchdoll.server.service.AuthService;
import com.catchdoll.server.service.GoodsCommentService;
import com.catchdoll.server.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/comment")
@RequiredArgsConstructor
public class GoodsCommentController {

    private final GoodsCommentService goodsCommentService;
    private final UserService userService;
    private final AuthService authService;

    /**
     * 获取商品评价列表
     */
    @GetMapping("/list")
    public Result<Map<String, Object>> list(@RequestParam Long goodsId) {
        List<GoodsComment> comments = goodsCommentService.list(
            new LambdaQueryWrapper<GoodsComment>()
                .eq(GoodsComment::getGoodsId, goodsId)
                .orderByDesc(GoodsComment::getCreateTime)
        );

        // 获取用户信息
        List<Map<String, Object>> list = new ArrayList<>();
        for (GoodsComment comment : comments) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", comment.getId());
            item.put("goodsId", comment.getGoodsId());
            item.put("orderId", comment.getOrderId());
            item.put("score", comment.getScore());
            item.put("content", comment.getContent());
            item.put("images", comment.getImages());
            item.put("createTime", comment.getCreateTime());

            // 获取用户信息
            User user = userService.getById(comment.getUserId());
            if (user != null) {
                item.put("userId", user.getId());
                item.put("nickname", user.getNickname());
                item.put("avatar", user.getAvatar());
            } else {
                item.put("userId", null);
                item.put("nickname", "匿名用户");
                item.put("avatar", "");
            }

            list.add(item);
        }

        Map<String, Object> data = new HashMap<>();
        data.put("list", list);
        data.put("total", list.size());
        return Result.success(data);
    }

    /**
     * 提交评价
     */
    @PostMapping("/add")
    public Result<?> add(@RequestBody Map<String, Object> params) {
        Long goodsId = Long.parseLong(params.get("goodsId").toString());
        Long userId = authService.currentUserId();
        Long orderId = Long.parseLong(params.get("orderId").toString());
        Integer score = Integer.parseInt(params.get("score").toString());
        String content = params.get("content").toString();
        String images = params.containsKey("images") ? params.get("images").toString() : null;

        // 校验评分
        if (score < 1 || score > 5) {
            return Result.error("评分应为1-5分");
        }

        // 校验内容
        if (content == null || content.trim().isEmpty()) {
            return Result.error("评价内容不能为空");
        }

        GoodsComment comment = new GoodsComment();
        comment.setGoodsId(goodsId);
        comment.setUserId(userId);
        comment.setOrderId(orderId);
        comment.setScore(score);
        comment.setContent(content);
        comment.setImages(images);

        goodsCommentService.save(comment);
        return Result.success();
    }
}
