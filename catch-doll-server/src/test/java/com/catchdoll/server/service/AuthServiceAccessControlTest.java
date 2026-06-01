package com.catchdoll.server.service;

import com.catchdoll.server.entity.Order;
import com.catchdoll.server.entity.ShopInfo;
import com.catchdoll.server.enums.UserRole;
import com.catchdoll.server.security.CurrentUser;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceAccessControlTest {

    @Mock
    private ShopInfoService shopInfoService;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(shopInfoService);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void merchantCanAccessOnlyOwnedShop() {
        currentUser(20L, UserRole.MERCHANT);
        ShopInfo shop = shop(30L, 20L);
        when(shopInfoService.getById(30L)).thenReturn(shop);

        assertThatCode(() -> authService.assertShopAccess(30L)).doesNotThrowAnyException();
    }

    @Test
    void merchantCannotAccessAnotherShop() {
        currentUser(20L, UserRole.MERCHANT);
        ShopInfo shop = shop(30L, 99L);
        when(shopInfoService.getById(30L)).thenReturn(shop);

        assertThatThrownBy(() -> authService.assertShopAccess(30L))
            .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void adminCanAccessAnyShopWithoutOwnershipLookup() {
        currentUser(1L, UserRole.ADMIN);

        assertThatCode(() -> authService.assertShopAccess(30L)).doesNotThrowAnyException();
    }

    @Test
    void merchantCanViewOwnedShopOrderButCannotPerformBuyerAction() {
        currentUser(20L, UserRole.MERCHANT);
        Order order = order(10L, 30L);
        when(shopInfoService.getOne(any())).thenReturn(shop(30L, 20L));

        assertThat(authService.canAccessOrder(order)).isTrue();
        assertThatThrownBy(() -> authService.assertOrderOwner(order))
            .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void buyerCanPerformBuyerActionOnlyOnOwnOrder() {
        currentUser(10L, UserRole.BUYER);
        Order ownOrder = order(10L, 30L);
        Order otherOrder = order(99L, 30L);

        assertThatCode(() -> authService.assertOrderOwner(ownOrder)).doesNotThrowAnyException();
        assertThatThrownBy(() -> authService.assertOrderOwner(otherOrder))
            .isInstanceOf(AccessDeniedException.class);
    }

    private void currentUser(Long id, UserRole role) {
        CurrentUser principal = new CurrentUser(id, "user" + id, role.getCode(), List.of(role.name()));
        SecurityContextHolder.getContext().setAuthentication(
            new UsernamePasswordAuthenticationToken(principal, null, List.of())
        );
    }

    private ShopInfo shop(Long id, Long userId) {
        ShopInfo shop = new ShopInfo();
        shop.setId(id);
        shop.setUserId(userId);
        return shop;
    }

    private Order order(Long userId, Long shopId) {
        Order order = new Order();
        order.setId(1L);
        order.setUserId(userId);
        order.setShopId(shopId);
        return order;
    }
}
