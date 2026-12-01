package com.ua.boardgameshop.repository;

import com.ua.boardgameshop.domain.BoardGame;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Spring Data репозиторій. Реалізацію генерує Spring Data JPA.
 */
public interface BoardGameJpaRepository extends JpaRepository<BoardGame, Long> {

    // ---- похідні методи (derived queries) ----

    List<BoardGame> findByCategoryIgnoreCaseOrderByIdAsc(String category);

    Page<BoardGame> findByCategoryIgnoreCase(String category, Pageable pageable);

    Page<BoardGame> findByPublisherContainingIgnoreCase(String publisher, Pageable pageable);

    Page<BoardGame> findByCategoryIgnoreCaseAndPublisherContainingIgnoreCase(
            String category, String publisher, Pageable pageable);

    // ---- SQL-view та збережена функція (нативні запити) ----

    @Query(value = "SELECT * FROM quick_board_games",
            countQuery = "SELECT count(*) FROM quick_board_games",
            nativeQuery = true)
    Page<BoardGame> findQuickGames(Pageable pageable);

    @Query(value = "SELECT count_games_by_category(:category)", nativeQuery = true)
    long countByCategoryFunction(@Param("category") String category);
}
