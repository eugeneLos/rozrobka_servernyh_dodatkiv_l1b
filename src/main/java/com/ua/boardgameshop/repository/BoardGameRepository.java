package com.ua.boardgameshop.repository;

import com.ua.boardgameshop.domain.BoardGame;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

/**
 * Контракт сховища настільних ігор. Сервіс залежить лише від цього інтерфейсу (DIP),
 * тому заміна in-memory реалізації на JPA не торкнулася сервісу й контролера.
 */
public interface BoardGameRepository {
    List<BoardGame> findAll();
    List<BoardGame> findByCategory(String category);
    Optional<BoardGame> findById(Long id);
    BoardGame save(BoardGame game);
    boolean deleteById(Long id);

    /**
     * Сторінка ігор з необов'язковими фільтрами.
     *
     * @param category  точна категорія без урахування регістру; {@code null} — без фільтра
     * @param publisher частина назви видавця без урахування регістру; {@code null} — без фільтра
     */
    Page<BoardGame> findPage(String category, String publisher, Pageable pageable);

    /** Сторінка ігор із SQL-view {@code quick_board_games} (партія до 45 хв). */
    Page<BoardGame> findQuickGames(Pageable pageable);

    /** Кількість ігор у категорії — через збережену функцію {@code count_games_by_category}. */
    long countByCategory(String category);
}
