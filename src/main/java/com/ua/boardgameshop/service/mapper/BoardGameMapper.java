package com.ua.boardgameshop.service.mapper;

import com.ua.boardgameshop.domain.BoardGame;
import com.ua.boardgameshop.web.dto.BoardGameCardDto;
import com.ua.boardgameshop.web.dto.BoardGameDetailDto;
import com.ua.boardgameshop.web.dto.BoardGameRequest;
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

    public BoardGame toDomain(BoardGameRequest request) {
        BoardGame game = new BoardGame();
        game.setName(request.name());
        game.setPublisher(request.publisher());
        game.setPrice(request.price());
        game.setPlayersRange(request.playersRange());
        game.setPlayTimeMinutes(request.playTimeMinutes());
        game.setThumbnailUrl(request.thumbnailUrl());
        game.setRulesSummary(request.rulesSummary());
        game.setCategory(request.category());
        return game;   // id тут не встановлюємо
    }
}
