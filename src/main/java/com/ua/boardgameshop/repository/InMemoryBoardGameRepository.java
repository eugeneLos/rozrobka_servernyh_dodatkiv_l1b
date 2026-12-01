package com.ua.boardgameshop.repository;

import com.ua.boardgameshop.domain.BoardGame;
import com.ua.boardgameshop.exception.UnsupportedSortException;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * Сховище в пам'яті з Модуля 1. Лишається як альтернатива під профілем {@code inmemory}
 * ({@code --spring.profiles.active=inmemory}); за замовчуванням працює JPA-адаптер.
 */
@Repository
@Profile("inmemory")
public class InMemoryBoardGameRepository implements BoardGameRepository {

    static final int QUICK_GAME_MAX_MINUTES = 45;

    private static final Map<String, Function<BoardGame, Comparable<?>>> SORTABLE = Map.of(
            "id", BoardGame::getId,
            "name", BoardGame::getName,
            "publisher", BoardGame::getPublisher,
            "price", BoardGame::getPrice,
            "playersRange", BoardGame::getPlayersRange,
            "playTimeMinutes", BoardGame::getPlayTimeMinutes,
            "category", BoardGame::getCategory);

    private final Map<Long, BoardGame> storage = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(0);

    @Override
    public List<BoardGame> findAll() {
        return storage.values().stream()
                .sorted(Comparator.comparing(BoardGame::getId))
                .toList();
    }

    @Override
    public List<BoardGame> findByCategory(String category) {
        return storage.values().stream()
                .filter(g -> category.equalsIgnoreCase(g.getCategory()))
                .sorted(Comparator.comparing(BoardGame::getId))
                .toList();
    }

    @Override
    public Optional<BoardGame> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public BoardGame save(BoardGame game) {
        if (game.getId() == null) {
            game.setId(sequence.incrementAndGet());
        }
        storage.put(game.getId(), game);
        return game;
    }

    @Override
    public boolean deleteById(Long id) {
        return storage.remove(id) != null;
    }

    @Override
    public Page<BoardGame> findPage(String category, String publisher, Pageable pageable) {
        Predicate<BoardGame> filter = g -> true;
        if (category != null && !category.isBlank()) {
            filter = filter.and(g -> category.equalsIgnoreCase(g.getCategory()));
        }
        if (publisher != null && !publisher.isBlank()) {
            String needle = publisher.toLowerCase();
            filter = filter.and(g -> g.getPublisher() != null
                    && g.getPublisher().toLowerCase().contains(needle));
        }
        return page(filter, pageable);
    }

    @Override
    public Page<BoardGame> findQuickGames(Pageable pageable) {
        return page(g -> g.getPlayTimeMinutes() != null
                && g.getPlayTimeMinutes() <= QUICK_GAME_MAX_MINUTES, pageable);
    }

    @Override
    public long countByCategory(String category) {
        return storage.values().stream()
                .filter(g -> category != null && category.equalsIgnoreCase(g.getCategory()))
                .count();
    }

    private Page<BoardGame> page(Predicate<BoardGame> filter, Pageable pageable) {
        List<BoardGame> all = storage.values().stream()
                .filter(filter)
                .sorted(comparator(pageable.getSort()))
                .toList();
        if (pageable.isUnpaged()) {
            return new PageImpl<>(all);
        }
        int from = (int) Math.min(pageable.getOffset(), all.size());
        int to = Math.min(from + pageable.getPageSize(), all.size());
        return new PageImpl<>(all.subList(from, to), pageable, all.size());
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Comparator<BoardGame> comparator(Sort sort) {
        Comparator<BoardGame> result = null;
        for (Sort.Order order : sort) {
            Function<BoardGame, Comparable<?>> key = SORTABLE.get(order.getProperty());
            if (key == null) {
                throw new UnsupportedSortException(order.getProperty());
            }
            Comparator<BoardGame> c = (a, b) -> compareNullsLast(
                    (Comparable) key.apply(a), (Comparable) key.apply(b));
            if (order.isDescending()) {
                c = c.reversed();
            }
            result = result == null ? c : result.thenComparing(c);
        }
        Comparator<BoardGame> byId = Comparator.comparing(BoardGame::getId);
        return result == null ? byId : result.thenComparing(byId);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static int compareNullsLast(Comparable x, Comparable y) {
        if (x == null) {
            return y == null ? 0 : 1;
        }
        if (y == null) {
            return -1;
        }
        return x.compareTo(y);
    }
}
