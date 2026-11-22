package com.ua.boardgameshop.service;

import com.ua.boardgameshop.domain.BoardGame;
import com.ua.boardgameshop.exception.BoardGameNotFoundException;
import com.ua.boardgameshop.repository.BoardGameRepository;
import com.ua.boardgameshop.service.mapper.BoardGameMapper;
import com.ua.boardgameshop.web.dto.BoardGameCardDto;
import com.ua.boardgameshop.web.dto.BoardGameDetailDto;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BoardGameServiceImpl implements BoardGameService {

    private final BoardGameRepository repository;
    private final BoardGameMapper mapper;

    public BoardGameServiceImpl(BoardGameRepository repository, BoardGameMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public List<BoardGameCardDto> findAll() {
        return repository.findAll().stream()
                .map(mapper::toCard)
                .toList();
    }

    @Override
    public BoardGameDetailDto findById(Long id) {
        BoardGame game = repository.findById(id)
                .orElseThrow(() -> new BoardGameNotFoundException(id));
        return mapper.toDetail(game);
    }
}
