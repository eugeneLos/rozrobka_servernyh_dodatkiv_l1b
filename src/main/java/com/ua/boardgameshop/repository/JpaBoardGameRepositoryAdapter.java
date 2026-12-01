package com.ua.boardgameshop.repository;

import com.ua.boardgameshop.domain.BoardGame;
import com.ua.boardgameshop.exception.UnsupportedSortException;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Адаптер: реалізує наш контракт {@link BoardGameRepository}, делегуючи у Spring Data
 * {@link BoardGameJpaRepository}. Активний завжди, крім профілю {@code inmemory}.
 */
@Repository
@Primary
@Profile("!inmemory")
public class JpaBoardGameRepositoryAdapter implements BoardGameRepository {

    /** Назви полів сутності → назви колонок (нативний запит до view сортується за колонками). */
    private static final Map<String, String> COLUMNS = Map.of(
            "id", "id",
            "name", "name",
            "publisher", "publisher",
            "price", "price",
            "playersRange", "players_range",
            "playTimeMinutes", "play_time_minutes",
            "category", "category");

    private final BoardGameJpaRepository jpa;

    public JpaBoardGameRepositoryAdapter(BoardGameJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public List<BoardGame> findAll() {
        return jpa.findAll(Sort.by("id"));
    }

    @Override
    public List<BoardGame> findByCategory(String category) {
        return jpa.findByCategoryIgnoreCaseOrderByIdAsc(category);
    }

    @Override
    public Optional<BoardGame> findById(Long id) {
        return jpa.findById(id);
    }

    @Override
    public BoardGame save(BoardGame game) {
        return jpa.save(game);
    }

    @Override
    public boolean deleteById(Long id) {
        if (!jpa.existsById(id)) {
            return false;
        }
        jpa.deleteById(id);
        return true;
    }

    @Override
    public Page<BoardGame> findPage(String category, String publisher, Pageable pageable) {
        boolean byCategory = category != null && !category.isBlank();
        boolean byPublisher = publisher != null && !publisher.isBlank();
        if (byCategory && byPublisher) {
            return jpa.findByCategoryIgnoreCaseAndPublisherContainingIgnoreCase(category, publisher, pageable);
        }
        if (byCategory) {
            return jpa.findByCategoryIgnoreCase(category, pageable);
        }
        if (byPublisher) {
            return jpa.findByPublisherContainingIgnoreCase(publisher, pageable);
        }
        return jpa.findAll(pageable);
    }

    @Override
    public Page<BoardGame> findQuickGames(Pageable pageable) {
        return jpa.findQuickGames(toColumnSort(pageable));
    }

    @Override
    public long countByCategory(String category) {
        return jpa.countByCategoryFunction(category);
    }

    private static Pageable toColumnSort(Pageable pageable) {
        if (pageable.getSort().isUnsorted()) {
            return pageable;
        }
        Sort sort = Sort.by(pageable.getSort().stream()
                .map(order -> {
                    String column = COLUMNS.get(order.getProperty());
                    if (column == null) {
                        throw new UnsupportedSortException(order.getProperty());
                    }
                    return new Sort.Order(order.getDirection(), column);
                })
                .toList());
        return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sort);
    }
}
