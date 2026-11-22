package com.ua.boardgameshop.web.dto;

import java.math.BigDecimal;

public record BoardGameCardDto(
        Long id,
        String name,
        String publisher,
        BigDecimal price,
        String thumbnailUrl
) {
}
