package com.catchdoll.server.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.catchdoll.server.common.Result;
import com.catchdoll.server.entity.HomeModule;
import com.catchdoll.server.service.AuthService;
import com.catchdoll.server.service.HomeModuleService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HomeModuleControllerTest {

    @Mock
    private HomeModuleService homeModuleService;
    @Mock
    private AuthService authService;

    private HomeModuleController homeModuleController;

    @BeforeEach
    void setUp() {
        homeModuleController = new HomeModuleController(homeModuleService, authService);
    }

    @Test
    void activeModulesReturnEnabledModulesInSortOrder() {
        HomeModule video = module("VIDEO", 1);
        HomeModule goods = module("GOODS_GRID", 2);
        when(homeModuleService.list(any(LambdaQueryWrapper.class))).thenReturn(List.of(video, goods));

        Result<List<HomeModule>> result = homeModuleController.active();

        assertThat(result.getData()).extracting(HomeModule::getModuleType)
            .containsExactly("VIDEO", "GOODS_GRID");
    }

    @Test
    void addModuleRequiresAdminAndDefaultsEnabledStatus() {
        doNothing().when(authService).requireAdmin();
        HomeModule module = module("VIDEO", 10);
        module.setStatus(null);

        homeModuleController.add(module);

        assertThat(module.getStatus()).isEqualTo(1);
        verify(homeModuleService).save(module);
    }

    @Test
    void sortModulesRequiresAdminAndUpdatesEachModuleSort() {
        doNothing().when(authService).requireAdmin();
        Map<String, Object> request = Map.of(
            "items",
            List.of(
                Map.of("id", 10L, "sort", 1),
                Map.of("id", 20L, "sort", 2)
            )
        );

        homeModuleController.sort(request);

        verify(authService).requireAdmin();
        verify(homeModuleService).updateById(argThat(module ->
            Long.valueOf(10L).equals(module.getId()) && Integer.valueOf(1).equals(module.getSort())
        ));
        verify(homeModuleService).updateById(argThat(module ->
            Long.valueOf(20L).equals(module.getId()) && Integer.valueOf(2).equals(module.getSort())
        ));
    }

    @Test
    void copyModuleRequiresAdminAndSavesDuplicatedModuleAfterSource() {
        doNothing().when(authService).requireAdmin();
        HomeModule source = module("VIDEO", 10);
        source.setId(30L);
        source.setModuleCode("home-video-source");
        when(homeModuleService.getById(30L)).thenReturn(source);
        ArgumentCaptor<HomeModule> captor = ArgumentCaptor.forClass(HomeModule.class);

        Result<?> result = homeModuleController.copy(30L);

        verify(authService).requireAdmin();
        verify(homeModuleService).save(captor.capture());
        HomeModule copy = captor.getValue();
        assertThat(result.getCode()).isEqualTo(200);
        assertThat(copy.getId()).isNull();
        assertThat(copy.getModuleCode()).isNotEqualTo(source.getModuleCode());
        assertThat(copy.getModuleCode()).startsWith("home-video-");
        assertThat(copy.getTitle()).isEqualTo("VIDEO title副本");
        assertThat(copy.getSort()).isEqualTo(11);
        assertThat(copy.getModuleType()).isEqualTo(source.getModuleType());
        assertThat(copy.getContentJson()).isEqualTo(source.getContentJson());
    }

    @Test
    void copyModuleReturnsErrorWhenSourceDoesNotExist() {
        doNothing().when(authService).requireAdmin();
        when(homeModuleService.getById(404L)).thenReturn(null);

        Result<?> result = homeModuleController.copy(404L);

        verify(authService).requireAdmin();
        verify(homeModuleService, never()).save(any(HomeModule.class));
        assertThat(result.getCode()).isEqualTo(500);
        assertThat(result.getMessage()).isEqualTo("模块不存在");
    }

    private HomeModule module(String type, Integer sort) {
        HomeModule module = new HomeModule();
        module.setModuleCode("home-" + type.toLowerCase());
        module.setModuleType(type);
        module.setTitle(type + " title");
        module.setContentJson("{}");
        module.setSort(sort);
        module.setStatus(1);
        return module;
    }
}
