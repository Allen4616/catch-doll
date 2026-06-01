package com.catchdoll.server.security;

import com.catchdoll.server.config.CorsConfig;
import org.junit.jupiter.api.Test;
import org.springframework.web.cors.CorsConfiguration;
import org.yaml.snakeyaml.Yaml;

import java.io.InputStream;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class SecurityConfigurationReviewTest {

    @Test
    void publicPathsDoNotExposeH2Console() {
        assertThat(SecurityPaths.isPublicPath("/h2-console/")).isFalse();
        assertThat(SecurityPaths.isPublicPath("/h2-console/login.do")).isFalse();
    }

    @Test
    void publicPathsStillAllowAnonymousCatalogAndAuthEndpoints() {
        assertThat(SecurityPaths.isPublicPath("/api/user/login")).isTrue();
        assertThat(SecurityPaths.isPublicPath("/api/user/register")).isTrue();
        assertThat(SecurityPaths.isPublicPath("/api/goods/list")).isTrue();
        assertThat(SecurityPaths.isPublicPath("/api/notice/detail")).isTrue();
    }

    @Test
    void corsConfigurationUsesExplicitOriginWhitelistWhenCredentialsAreAllowed() {
        CorsConfig corsConfig = new CorsConfig(List.of("https://admin.example.com", "https://mini.example.com"));

        CorsConfiguration configuration = corsConfig.buildCorsConfiguration();

        assertThat(configuration.getAllowCredentials()).isTrue();
        assertThat(configuration.getAllowedOriginPatterns()).doesNotContain("*");
        assertThat(configuration.getAllowedOriginPatterns())
            .containsExactly("https://admin.example.com", "https://mini.example.com");
    }

    @Test
    void applicationYamlDoesNotShipWithDevProfileHardcodedJwtSecretOrSqlStdoutLogging() {
        Map<String, Object> applicationYaml = loadYaml("application.yml");

        Map<String, Object> spring = map(applicationYaml.get("spring"));
        Map<String, Object> profiles = map(spring.get("profiles"));
        assertThat(profiles.get("active")).as("default profile").isNotEqualTo("dev");

        Map<String, Object> jwt = map(applicationYaml.get("jwt"));
        assertThat(String.valueOf(jwt.get("secret"))).contains("JWT_SECRET");

        Map<String, Object> mybatisPlus = map(applicationYaml.get("mybatis-plus"));
        Map<String, Object> configuration = map(mybatisPlus.get("configuration"));
        assertThat(configuration).doesNotContainKey("log-impl");
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> loadYaml(String resourceName) {
        Yaml yaml = new Yaml();
        try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream(resourceName)) {
            assertThat(inputStream).as(resourceName).isNotNull();
            return yaml.load(inputStream);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to load " + resourceName, e);
        }
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> map(Object value) {
        assertThat(value).isInstanceOf(Map.class);
        return (Map<String, Object>) value;
    }
}
