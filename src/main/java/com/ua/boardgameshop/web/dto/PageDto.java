package com.ua.boardgameshop.web.dto;

import org.springframework.data.domain.Page;

import java.util.List;
import java.util.function.Function;

/**
 * Вузький контракт сторінки для клієнта замість Spring-типу {@link Page}
 * (у якого багато службових полів).
 *
 * @param content       елементи поточної сторінки
 * @param page          номер сторінки (з 0)
 * @param size          розмір сторінки
 * @param totalElements загальна кількість записів
 * @param totalPages    загальна кількість сторінок
 */
public record PageDto<T>(List<T> content, int page, int size, long totalElements, int totalPages) {

    public static <E, T> PageDto<T> from(Page<E> page, Function<E, T> mapper) {
        return new PageDto<>(
                page.getContent().stream().map(mapper).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages());
    }
}
