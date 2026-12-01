package com.ua.boardgameshop.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

/**
 * Вхідний DTO для POST/PUT — без id (його призначає сервер).
 */
public record BoardGameRequest(
        @NotBlank(message = "назва обов'язкова") String name,
        @NotBlank(message = "видавець обов'язковий") String publisher,
        @NotNull(message = "ціна обов'язкова")
        @Positive(message = "ціна має бути додатною") BigDecimal price,
        @NotBlank(message = "кількість гравців обов'язкова") String playersRange,
        @NotNull(message = "тривалість партії обов'язкова")
        @Positive(message = "тривалість партії має бути додатною") Integer playTimeMinutes,
        String thumbnailUrl,
        String rulesSummary,
        @NotBlank(message = "категорія обов'язкова") String category
) {
}
