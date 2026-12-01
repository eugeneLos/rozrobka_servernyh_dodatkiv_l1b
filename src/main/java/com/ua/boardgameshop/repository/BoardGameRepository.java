package com.ua.boardgameshop.repository;

import com.ua.boardgameshop.domain.BoardGame;

import java.util.List;
import java.util.Optional;

public interface BoardGameRepository {
    List<BoardGame> findAll();
    List<BoardGame> findByCategory(String category);
    Optional<BoardGame> findById(Long id);
    BoardGame save(BoardGame game);
    boolean deleteById(Long id);
}
