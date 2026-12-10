package com.example.bookstore.service;

import com.example.bookstore.dto.DiscountInfo;
import com.example.bookstore.dto.PriceQuoteResponse;

import java.util.List;

/**
 * Contract for pricing a book purchase — see {@link BookService}
 * for why the service layer is split into interface + Impl. The
 * single implementation is
 * {@code com.example.bookstore.service.impl.PricingServiceImpl}.
 *
 * <p>Rules the implementation enforces: an unknown book is a 404,
 * an unknown discount code is a 400 (IllegalArgumentException),
 * and discount-code matching is case-insensitive.
 */
public interface PricingService {

    PriceQuoteResponse calculateQuote(Long bookId, int quantity, String discountCode);

    List<DiscountInfo> availableDiscounts();
}
