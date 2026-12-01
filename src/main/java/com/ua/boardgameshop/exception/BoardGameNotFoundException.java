package com.ua.boardgameshop.exception;

/**
 * Статус 404 і тіло відповіді формує {@link com.ua.boardgameshop.web.error.GlobalExceptionHandler}.
 */
public class BoardGameNotFoundException extends RuntimeException {
    public BoardGameNotFoundException(Long id) {
        super("Настільну гру з id=" + id + " не знайдено");
    }
}
