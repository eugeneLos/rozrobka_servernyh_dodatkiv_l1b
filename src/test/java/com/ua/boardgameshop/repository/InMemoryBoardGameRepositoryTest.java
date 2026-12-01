package com.ua.boardgameshop.repository;

import com.ua.boardgameshop.domain.BoardGame;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Простий модульний тест in-memory сховища (без Spring).
 */
class InMemoryBoardGameRepositoryTest {

    private final InMemoryBoardGameRepository repository = new InMemoryBoardGameRepository();

    private static BoardGame game(String name, String category) {
        return new BoardGame(null, name, "Publisher", new BigDecimal("100"), "2–4", 30,
                null, null, category);
    }

    @Test
    void save_assignsSequentialIds() {
        BoardGame first = repository.save(game("A", "Сімейна"));
        BoardGame second = repository.save(game("B", "Сімейна"));

        assertThat(first.getId()).isEqualTo(1L);
        assertThat(second.getId()).isEqualTo(2L);
        assertThat(repository.findAll()).extracting(BoardGame::getId).containsExactly(1L, 2L);
    }

    @Test
    void findByCategory_isCaseInsensitive() {
        repository.save(game("A", "Дуельна"));
        repository.save(game("B", "Сімейна"));

        assertThat(repository.findByCategory("дуельна"))
                .extracting(BoardGame::getName).containsExactly("A");
    }

    @Test
    void deleteById_returnsTrueOnlyForExisting() {
        BoardGame saved = repository.save(game("A", "Сімейна"));

        assertThat(repository.deleteById(saved.getId())).isTrue();
        assertThat(repository.deleteById(saved.getId())).isFalse();
        assertThat(repository.findById(saved.getId())).isEmpty();
    }
}
