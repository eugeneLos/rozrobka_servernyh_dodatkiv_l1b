package com.ua.boardgameshop.service;

import com.ua.boardgameshop.web.dto.BoardGameCardDto;
import com.ua.boardgameshop.web.dto.BoardGameDetailDto;

import java.util.List;

public interface BoardGameService {
    List<BoardGameCardDto> findAll();
    BoardGameDetailDto findById(Long id);
}
