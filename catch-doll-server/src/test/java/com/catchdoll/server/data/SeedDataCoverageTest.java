package com.catchdoll.server.data;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("dev")
class SeedDataCoverageTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void topLevelCategoriesUseDistinctClearIcons() {
        List<String> icons = jdbcTemplate.queryForList(
            "SELECT icon FROM goods_category WHERE parent_id = 0 AND status = 1 ORDER BY sort",
            String.class
        );

        assertThat(icons)
            .hasSizeGreaterThanOrEqualTo(5)
            .doesNotContain("/static/category-preview-grid.png")
            .doesNotHaveDuplicates()
            .allSatisfy(icon -> assertThat(icon).startsWith("/static/category-"));
    }

    @Test
    void everyLeafCategoryHasAtLeastTenActiveGoods() {
        List<Map<String, Object>> sparseCategories = jdbcTemplate.queryForList("""
            SELECT c.id, c.name, COUNT(g.id) AS goods_count
            FROM goods_category c
            LEFT JOIN goods_category child ON child.parent_id = c.id AND child.deleted = 0 AND child.status = 1
            LEFT JOIN goods g ON g.category_id = c.id AND g.deleted = 0 AND g.status = 1
            WHERE c.deleted = 0 AND c.status = 1
            GROUP BY c.id, c.name
            HAVING COUNT(child.id) = 0 AND COUNT(g.id) < 10
            ORDER BY c.id
            """);

        assertThat(sparseCategories).isEmpty();
    }
}
