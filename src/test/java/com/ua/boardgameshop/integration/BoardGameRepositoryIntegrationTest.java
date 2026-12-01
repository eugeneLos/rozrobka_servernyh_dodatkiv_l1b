package com.ua.boardgameshop.integration;

import com.ua.boardgameshop.domain.BoardGame;
import com.ua.boardgameshop.exception.UnsupportedSortException;
import com.ua.boardgameshop.repository.BoardGameRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * JPA-адаптер {@link BoardGameRepository} проти справжнього PostgreSQL (Testcontainers).
 */
class BoardGameRepositoryIntegrationTest extends AbstractPostgresIntegrationTest {

    @Autowired
    private BoardGameRepository repository;

    @Test
    void contextUsesJpaAdapter() {
        assertThat(repository.getClass().getSimpleName()).contains("JpaBoardGameRepositoryAdapter");
    }

    @Test
    void save_assignsIdAndPersists() {
        BoardGame saved = repository.save(new BoardGame(null, "Каркассон", "Plan B Games",
                new BigDecimal("1120.00"), "2–5", 45, null, "Опис", "Класична гра"));

        assertThat(saved.getId()).isNotNull();
        BoardGame loaded = repository.findById(saved.getId()).orElseThrow();
        assertThat(loaded.getName()).isEqualTo("Каркассон");
        assertThat(loaded.getPrice()).isEqualByComparingTo("1120.00");
    }

    @Test
    void findByCategory_isCaseInsensitive() {
        saveGame("Пандемія", "Z-Man Games", "1390", 45, "Кооперативна");
        saveGame("Азул", "Plan B Games", "1150", 40, "Класична гра");

        assertThat(repository.findByCategory("КООПЕРАТИВНА"))
                .extracting(BoardGame::getName).containsExactly("Пандемія");
    }

    @Test
    void deleteById_returnsFalseForMissing() {
        BoardGame saved = saveGame("Азул", "Plan B Games", "1150", 40, "Класична гра");

        assertThat(repository.deleteById(saved.getId())).isTrue();
        assertThat(repository.deleteById(saved.getId())).isFalse();
        assertThat(repository.findById(saved.getId())).isEmpty();
    }

    @Test
    void findPage_25records_size10_givesThreePages() {
        for (int i = 1; i <= 25; i++) {
            saveGame("Гра " + i, "Видавець", String.valueOf(100 + i), 30, "Сімейна");
        }

        Page<BoardGame> first = repository.findPage(null, null, PageRequest.of(0, 10, Sort.by("id")));
        Page<BoardGame> last = repository.findPage(null, null, PageRequest.of(2, 10, Sort.by("id")));

        assertThat(first.getContent()).hasSize(10);
        assertThat(first.getTotalElements()).isEqualTo(25);
        assertThat(first.getTotalPages()).isEqualTo(3);
        assertThat(last.getContent()).hasSize(5);
        assertThat(last.isLast()).isTrue();
    }

    @Test
    void findPage_sortsByPriceDesc() {
        saveGame("Дешева", "A", "100", 30, "Сімейна");
        saveGame("Дорога", "A", "900", 30, "Сімейна");
        saveGame("Середня", "A", "500", 30, "Сімейна");

        Page<BoardGame> page = repository.findPage(null, null,
                PageRequest.of(0, 2, Sort.by(Sort.Direction.DESC, "price")));

        assertThat(page.getContent()).extracting(BoardGame::getName).containsExactly("Дорога", "Середня");
    }

    @Test
    void findPage_filtersByCategoryAndPublisher() {
        saveGame("Агрікола", "Lookout Games", "2290", 120, "Економічна стратегія");
        saveGame("Печворк", "Lookout Games", "790", 30, "Дуельна стратегія");
        saveGame("Крила", "Stonemaier Games", "2190", 70, "Економічна стратегія");

        assertThat(repository.findPage("економічна стратегія", null, PageRequest.of(0, 10)).getTotalElements())
                .isEqualTo(2);
        assertThat(repository.findPage(null, "lookout", PageRequest.of(0, 10)).getTotalElements())
                .isEqualTo(2);
        assertThat(repository.findPage("Економічна стратегія", "LOOKOUT", PageRequest.of(0, 10)).getContent())
                .extracting(BoardGame::getName).containsExactly("Агрікола");
    }

    @Test
    void findQuickGames_readsFromView() {
        saveGame("Кодові імена", "CGE", "590", 15, "Вечірня");
        saveGame("Каркассон", "Plan B", "1120", 45, "Класична гра");
        saveGame("Агрікола", "Lookout", "2290", 120, "Економічна стратегія");

        Page<BoardGame> page = repository.findQuickGames(
                PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "playTimeMinutes")));

        assertThat(page.getTotalElements()).isEqualTo(2);
        assertThat(page.getContent()).extracting(BoardGame::getName)
                .containsExactly("Каркассон", "Кодові імена");
    }

    @Test
    void findQuickGames_unknownSort_throws() {
        assertThatThrownBy(() -> repository.findQuickGames(PageRequest.of(0, 10, Sort.by("foo"))))
                .isInstanceOf(UnsupportedSortException.class);
    }

    @Test
    void countByCategory_callsStoredFunction() {
        saveGame("Пандемія", "Z-Man Games", "1390", 45, "Кооперативна");
        saveGame("Острів духів", "Greater Than Games", "2490", 120, "Кооперативна");
        saveGame("Азул", "Plan B Games", "1150", 40, "Класична гра");

        assertThat(repository.countByCategory("кооперативна")).isEqualTo(2);
        assertThat(repository.countByCategory("Немає такої")).isZero();
    }
}
