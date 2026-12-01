package com.ua.boardgameshop.repository;

import com.ua.boardgameshop.domain.BoardGame;
import com.ua.boardgameshop.exception.UnsupportedSortException;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Простий модульний тест in-memory сховища (без Spring).
 */
class InMemoryBoardGameRepositoryTest {

    private final InMemoryBoardGameRepository repository = new InMemoryBoardGameRepository();

    private static BoardGame game(String name, String category) {
        return game(name, category, "100", 30);
    }

    private static BoardGame game(String name, String category, String price, int minutes) {
        return new BoardGame(null, name, "Publisher", new BigDecimal(price), "2–4", minutes,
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

    @Test
    void findPage_slicesAndSorts() {
        for (int i = 1; i <= 25; i++) {
            repository.save(game("Гра " + i, "Сімейна", String.valueOf(100 + i), 30));
        }

        Page<BoardGame> page = repository.findPage(null, null,
                PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "price")));

        assertThat(page.getContent()).hasSize(10);
        assertThat(page.getTotalElements()).isEqualTo(25);
        assertThat(page.getTotalPages()).isEqualTo(3);
        assertThat(page.getContent().get(0).getName()).isEqualTo("Гра 25");
        assertThat(repository.findPage(null, null, PageRequest.of(2, 10)).getContent()).hasSize(5);
    }

    @Test
    void findQuickGames_returnsOnlyShortGames() {
        repository.save(game("Коротка", "Сімейна", "100", 30));
        repository.save(game("Довга", "Сімейна", "100", 120));

        assertThat(repository.findQuickGames(PageRequest.of(0, 10)).getContent())
                .extracting(BoardGame::getName).containsExactly("Коротка");
    }

    @Test
    void findPage_unknownSortProperty_throws() {
        repository.save(game("A", "Сімейна"));

        assertThatThrownBy(() -> repository.findPage(null, null, PageRequest.of(0, 10, Sort.by("foo"))))
                .isInstanceOf(UnsupportedSortException.class);
    }
}
