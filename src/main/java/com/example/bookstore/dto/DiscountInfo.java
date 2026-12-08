package com.example.bookstore.dto;

/** One entry of GET /api/pricing/discounts: code + what it does. */
public record DiscountInfo(
        String code,
        String description
) {
}
