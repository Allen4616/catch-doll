package com.catchdoll.server.security;

import java.util.List;

public final class SecurityPaths {

    public static final List<String> PUBLIC_PATHS = List.of(
        "/api/user/login",
        "/api/user/register",
        "/api/category/list",
        "/api/category/tree",
        "/api/category/detail",
        "/api/category/all",
        "/api/goods/list",
        "/api/goods/detail",
        "/api/goods/recommend",
        "/api/home/module/active",
        "/api/banner/list",
        "/api/notice/list",
        "/api/notice/detail",
        "/api/coupon/all",
        "/api/pay/callback/wechat",
        "/api/pay/callback/alipay",
        "/static/**",
        "/uploads/**"
    );

    private SecurityPaths() {
    }

    public static boolean isPublicPath(String uri) {
        return PUBLIC_PATHS.stream().anyMatch(path -> {
            if (path.endsWith("/**")) {
                return uri.startsWith(path.substring(0, path.length() - 3));
            }
            return uri.equals(path) || uri.startsWith(path + "/");
        });
    }
}
