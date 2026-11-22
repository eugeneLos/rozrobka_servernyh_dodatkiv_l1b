package com.ua.boardgameshop.service.mapper;

import com.ua.boardgameshop.domain.BoardGame;
import com.ua.boardgameshop.web.dto.BoardGameCardDto;
import com.ua.boardgameshop.web.dto.BoardGameDetailDto;
import org.springframework.stereotype.Component;

@Component
public class BoardGameMapper {

    public BoardGameCardDto toCard(BoardGame game) {
        return new BoardGameCardDto(
                game.getId(),
                game.getName(),
                game.getPublisher(),
                game.getPrice(),
                game.getThumbnailUrl()
        );
    }

    public BoardGameDetailDto toDetail(BoardGame game) {
        return new BoardGameDetailDto(
                game.getId(),
                game.getName(),
                game.getPublisher(),
                game.getPrice(),
                game.getPlayersRange(),
                game.getPlayTimeMinutes(),
                game.getThumbnailUrl(),
                game.getRulesSummary(),
                game.getCategory()
        );
    }
}
