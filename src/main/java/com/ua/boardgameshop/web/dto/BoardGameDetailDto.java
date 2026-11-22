package com.ua.boardgameshop.web.dto;

import java.math.BigDecimal;

public record BoardGameDetailDto(
        Long id,
        String name,
        String publisher,
        BigDecimal price,
        String playersRange,
        Integer playTimeMinutes,
        String thumbnailUrl,
        String rulesSummary,
        String category
) {
}
