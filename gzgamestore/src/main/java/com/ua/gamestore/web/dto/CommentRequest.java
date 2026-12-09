package com.ua.gamestore.web.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CommentRequest(
        @NotBlank(message = "автор обов'язковий") String author,
        @NotNull(message = "рейтинг обов'язковий")
        @Min(value = 1, message = "рейтинг від 1 до 5")
        @Max(value = 5, message = "рейтинг від 1 до 5") Integer rating,
        @NotBlank(message = "текст обов'язковий") String text) {
}
