package com.ua.boardgameshop.web.dto;

/**
 * Результат збереженої функції {@code count_games_by_category}.
 */
public record CategoryCountDto(String category, long count) {
}
