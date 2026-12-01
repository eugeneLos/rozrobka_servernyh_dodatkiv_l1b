package com.ua.boardgameshop.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Перевіряє, що на чистій базі схему створив Liquibase (а Hibernate у режимі validate
 * її прийняв — інакше контекст не піднявся б).
 */
class LiquibaseMigrationIntegrationTest extends AbstractPostgresIntegrationTest {

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void allChangeSetsAppliedOnceInOrder() {
        List<String> ids = jdbc.queryForList(
                "SELECT id FROM databasechangelog ORDER BY orderexecuted", String.class);

        assertThat(ids).containsExactly(
                "001-create-board-games",
                "002-seed-board-games",
                "003-seed-more-board-games",
                "004-create-view-quick-board-games",
                "004-create-function-count-games-by-category",
                "005-fill-missing-thumbnails");
    }

    @Test
    void viewAndFunctionExist() {
        Integer views = jdbc.queryForObject(
                "SELECT count(*) FROM information_schema.views WHERE table_name = 'quick_board_games'",
                Integer.class);
        Integer functions = jdbc.queryForObject(
                "SELECT count(*) FROM pg_proc WHERE proname = 'count_games_by_category'", Integer.class);

        assertThat(views).isEqualTo(1);
        assertThat(functions).isEqualTo(1);
    }

    @Test
    void identityRestartedAfterSeed_newRowGetsFreeId() {
        // seed задав id 1..23 явно і зсунув лічильник на 24 — новий рядок не конфліктує
        Long id = saveGame("Нова", "X", "100", 30, "Сімейна стратегія").getId();
        assertThat(id).isGreaterThanOrEqualTo(24L);
    }
}
