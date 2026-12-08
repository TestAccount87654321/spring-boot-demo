package com.example.bookstore.controller;

import com.example.bookstore.dto.DiscountInfo;
import com.example.bookstore.dto.PriceQuoteResponse;
import com.example.bookstore.service.PricingService;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Pricing endpoints — the live demo of the DiscountPolicy interface
 * and AbstractDiscountPolicy. The quote endpoint picks a discount by
 * code and applies it; the discounts endpoint lists what exists.
 * New discounts appear in /discounts automatically, because the
 * service injects every DiscountPolicy bean.
 *
 * <p>Seed data: Clean Code 42.99 (id 1), Clean Architecture 39.99
 * (id 2), Effective Java 49.99 (id 3).
 */
@RestController
@RequestMapping("/api/pricing")
@RequiredArgsConstructor
@Validated
public class PricingController {

    private final PricingService pricingService;

    /** Price a purchase: unit price x quantity, minus the discount. */
    @GetMapping("/quote")
    public ResponseEntity<PriceQuoteResponse> quote(
            @RequestParam Long bookId,
            @RequestParam(defaultValue = "1") @Positive int quantity,
            @RequestParam(defaultValue = "NONE") String discountCode) {
        return ResponseEntity.ok(pricingService.calculateQuote(bookId, quantity, discountCode));
    }

    /** Every discount code the API accepts, with a description. */
    @GetMapping("/discounts")
    public ResponseEntity<List<DiscountInfo>> discounts() {
        return ResponseEntity.ok(pricingService.availableDiscounts());
    }
}
