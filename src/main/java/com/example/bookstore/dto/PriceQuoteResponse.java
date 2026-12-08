package com.example.bookstore.dto;

import java.math.BigDecimal;

/**
 * A price quote for buying {@code quantity} copies of a book with a
 * discount applied. discountAmount is subtotal minus total, so
 * totalPrice = unitPrice * quantity - discountAmount always holds.
 */
public record PriceQuoteResponse(
        Long bookId,
        String title,
        BigDecimal unitPrice,
        int quantity,
        String discountCode,
        BigDecimal discountAmount,
        BigDecimal totalPrice
) {
}
