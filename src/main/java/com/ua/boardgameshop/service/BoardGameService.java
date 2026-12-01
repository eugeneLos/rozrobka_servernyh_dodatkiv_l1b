package com.ua.boardgameshop.service;

import com.ua.boardgameshop.web.dto.BoardGameCardDto;
import com.ua.boardgameshop.web.dto.BoardGameDetailDto;
import com.ua.boardgameshop.web.dto.BoardGameRequest;

import java.util.List;

public interface BoardGameService {
    /** Перелік карток; category == null або порожня — усі ігри. */
    List<BoardGameCardDto> findAll(String category);
    BoardGameDetailDto findById(Long id);
    BoardGameDetailDto create(BoardGameRequest request);
    BoardGameDetailDto update(Long id, BoardGameRequest request);
    void delete(Long id);
}
