package com.ua.gamestore.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record GameRequest(
        @NotBlank(message = "назва обов'язкова") String title,
        @NotBlank(message = "розробник обов'язковий") String developer,
        @Positive(message = "ціна має бути додатною") BigDecimal price,
        Integer year,
        String genre,
        String coverUrl,
        String description,
        String platform) {
}
