package com.ua.boardgameshop.exception;

/**
 * Поле сортування, яке не підтримує запит (напр. до SQL-view або in-memory сховища).
 * Обробляється {@link com.ua.boardgameshop.web.error.GlobalExceptionHandler} як 400.
 */
public class UnsupportedSortException extends RuntimeException {
    public UnsupportedSortException(String property) {
        super("Некоректне поле сортування '" + property + "'");
    }
}
