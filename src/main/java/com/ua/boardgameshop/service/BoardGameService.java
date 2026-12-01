package com.ua.boardgameshop.service;

import com.ua.boardgameshop.web.dto.BoardGameCardDto;
import com.ua.boardgameshop.web.dto.BoardGameDetailDto;
import com.ua.boardgameshop.web.dto.BoardGameRequest;
import com.ua.boardgameshop.web.dto.CategoryCountDto;
import com.ua.boardgameshop.web.dto.PageDto;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface BoardGameService {
    /** Перелік карток; category == null або порожня — усі ігри. */
    List<BoardGameCardDto> findAll(String category);
    BoardGameDetailDto findById(Long id);
    BoardGameDetailDto create(BoardGameRequest request);
    BoardGameDetailDto update(Long id, BoardGameRequest request);
    void delete(Long id);

    /** Сторінка карток з необов'язковими фільтрами за категорією та видавцем. */
    PageDto<BoardGameCardDto> findPage(String category, String publisher, Pageable pageable);

    /** Сторінка «швидких» ігор (SQL-view quick_board_games). */
    PageDto<BoardGameCardDto> findQuickGames(Pageable pageable);

    /** Кількість ігор у категорії (збережена функція count_games_by_category). */
    CategoryCountDto countByCategory(String category);
}
