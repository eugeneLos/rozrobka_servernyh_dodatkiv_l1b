package com.ua.boardgameshop.integration;

import com.ua.boardgameshop.domain.BoardGame;
import com.ua.boardgameshop.repository.BoardGameJpaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import java.math.BigDecimal;

/**
 * Базовий клас інтеграційних тестів. Усі нащадки мають однакову конфігурацію, тому Spring
 * кешує один контекст і один контейнер PostgreSQL на весь прогін.
 * <p>
 * Тести автономні: {@link #cleanDatabase()} очищає таблицю перед кожним тестом
 * (зокрема дані, які вставив Liquibase), і кожен тест сам створює потрібні записи.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
public abstract class AbstractPostgresIntegrationTest {

    @Autowired
    protected BoardGameJpaRepository jpa;

    @BeforeEach
    void cleanDatabase() {
        jpa.deleteAllInBatch();
    }

    protected BoardGame saveGame(String name, String publisher, String price, int minutes, String category) {
        return jpa.save(new BoardGame(null, name, publisher, new BigDecimal(price), "2–4", minutes,
                "/images/games/test.jpg", "Опис " + name, category));
    }
}
