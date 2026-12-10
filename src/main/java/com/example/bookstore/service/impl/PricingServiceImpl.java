package com.example.bookstore.service.impl;

import com.example.bookstore.dto.DiscountInfo;
import com.example.bookstore.dto.PriceQuoteResponse;
import com.example.bookstore.exception.ResourceNotFoundException;
import com.example.bookstore.model.Book;
import com.example.bookstore.pricing.DiscountPolicy;
import com.example.bookstore.repository.BookRepository;
import com.example.bookstore.service.PricingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

/**
 * The single implementation of {@link PricingService}. It depends on
 * the {@link DiscountPolicy} interface, and Spring injects every
 * @Component that implements it as a List — so adding a new discount
 * means adding one class, never touching this service. The discount
 * is picked by code (case-insensitive); an unknown code is a 400,
 * an unknown book is a 404.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PricingServiceImpl implements PricingService {

    private final BookRepository bookRepository;
    private final List<DiscountPolicy> discountPolicies;

    @Override
    public PriceQuoteResponse calculateQuote(Long bookId, int quantity, String discountCode) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id " + bookId));
        DiscountPolicy policy = findPolicyOrThrow(discountCode);
        BigDecimal unitPrice = book.getPrice();
        BigDecimal subtotal = unitPrice.multiply(BigDecimal.valueOf(quantity));
        BigDecimal total = policy.apply(unitPrice, quantity);
        return new PriceQuoteResponse(
                book.getId(),
                book.getTitle(),
                unitPrice,
                quantity,
                policy.getCode(),
                subtotal.subtract(total),
                total);
    }

    @Override
    public List<DiscountInfo> availableDiscounts() {
        return discountPolicies.stream()
                .sorted(Comparator.comparing(DiscountPolicy::getCode))
                .map(p -> new DiscountInfo(p.getCode(), p.description()))
                .toList();
    }

    private DiscountPolicy findPolicyOrThrow(String discountCode) {
        String code = discountCode == null ? "NONE" : discountCode.trim();
        return discountPolicies.stream()
                .filter(p -> p.getCode().equalsIgnoreCase(code))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown discount code '" + discountCode + "'"));
    }
}
