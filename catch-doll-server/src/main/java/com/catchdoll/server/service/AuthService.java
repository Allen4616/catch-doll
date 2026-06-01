package com.catchdoll.server.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.catchdoll.server.entity.Goods;
import com.catchdoll.server.entity.Order;
import com.catchdoll.server.entity.ShopInfo;
import com.catchdoll.server.enums.UserRole;
import com.catchdoll.server.security.AuthContext;
import com.catchdoll.server.security.CurrentUser;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
public class AuthService {

    private final ShopInfoService shopInfoService;

    public AuthService(ShopInfoService shopInfoService) {
        this.shopInfoService = shopInfoService;
    }

    public CurrentUser currentUser() {
        return AuthContext.getCurrentUser();
    }

    public void requireAdmin() {
        CurrentUser currentUser = currentUser();
        if (!currentUser.isAdmin()) {
            throw new AccessDeniedException("需要管理员权限");
        }
    }

    public void requireMerchantOrAdmin() {
        CurrentUser currentUser = currentUser();
        if (!currentUser.isAdmin() && !currentUser.isMerchant()) {
            throw new AccessDeniedException("需要商家或管理员权限");
        }
    }

    public void requireInspectorOrAdmin() {
        CurrentUser currentUser = currentUser();
        if (!currentUser.isAdmin() && !currentUser.isInspector()) {
            throw new AccessDeniedException("需要验机师或管理员权限");
        }
    }

    public void assertShopAccess(Long shopId) {
        CurrentUser currentUser = currentUser();
        if (currentUser.isAdmin()) {
            return;
        }
        if (!currentUser.isMerchant()) {
            throw new AccessDeniedException("无权访问该店铺");
        }
        ShopInfo shopInfo = shopInfoService.getById(shopId);
        if (shopInfo == null || !Objects.equals(shopInfo.getUserId(), currentUser.getId())) {
            throw new AccessDeniedException("无权访问该店铺");
        }
    }

    public void assertGoodsAccess(Goods goods) {
        if (goods == null) {
            throw new IllegalArgumentException("商品不存在");
        }
        assertShopAccess(goods.getShopId());
    }

    public boolean canAccessOrder(Order order) {
        CurrentUser currentUser = currentUser();
        if (currentUser.isAdmin()) {
            return true;
        }
        if (Objects.equals(order.getUserId(), currentUser.getId())) {
            return true;
        }
        if (currentUser.isMerchant()) {
            ShopInfo shopInfo = shopInfoService.getOne(
                new LambdaQueryWrapper<ShopInfo>()
                    .eq(ShopInfo::getId, order.getShopId())
                    .eq(ShopInfo::getUserId, currentUser.getId())
            );
            return shopInfo != null;
        }
        return false;
    }

    public void assertOrderAccess(Order order) {
        if (!canAccessOrder(order)) {
            throw new AccessDeniedException("无权访问该订单");
        }
    }

    public void assertOrderOwner(Order order) {
        if (order == null || !Objects.equals(order.getUserId(), currentUserId())) {
            throw new AccessDeniedException("Only the order owner can perform this action");
        }
    }

    public Integer currentUserType() {
        return currentUser().getUserType();
    }

    public Long currentUserId() {
        return currentUser().getId();
    }

    public boolean isAdmin() {
        return UserRole.ADMIN.getCode().equals(currentUserType());
    }
}
