package com.ua.boardgameshop.web.error;

import java.util.List;

/**
 * Єдиний формат тіла помилки для всіх ендпоінтів.
 */
public record ErrorResponse(int status, String error, String message, List<String> details) {
}
