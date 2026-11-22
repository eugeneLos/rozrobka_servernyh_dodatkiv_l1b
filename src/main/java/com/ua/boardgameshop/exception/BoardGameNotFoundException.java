package com.ua.boardgameshop.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class BoardGameNotFoundException extends RuntimeException {
    public BoardGameNotFoundException(Long id) {
        super("Настільну гру з id=" + id + " не знайдено");
    }
}
