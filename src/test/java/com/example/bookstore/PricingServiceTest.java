package com.example.bookstore;

import com.example.bookstore.dto.PriceQuoteResponse;
import com.example.bookstore.exception.ResourceNotFoundException;
import com.example.bookstore.model.Book;
import com.example.bookstore.pricing.BulkDiscountPolicy;
import com.example.bookstore.pricing.DiscountPolicy;
import com.example.bookstore.pricing.NoDiscountPolicy;
import com.example.bookstore.pricing.StudentDiscountPolicy;
import com.example.bookstore.repository.BookRepository;
import com.example.bookstore.service.PricingService;
import com.example.bookstore.service.impl.PricingServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

/**
 * Unit test for the pricing feature: the policies are real (they
 * are plain classes with no dependencies), the repository is mocked.
 * The expected values are hand-computed so a rounding mistake in
 * the abstract class shows up here, not in production.
 */
@ExtendWith(MockitoExtension.class)
class PricingServiceTest {

    @Mock
    private BookRepository bookRepository;

    private PricingService pricingService;

    private Book cleanCode;

    @BeforeEach
    void setUp() {
        List<DiscountPolicy> policies = List.of(
                new NoDiscountPolicy(),
                new StudentDiscountPolicy(),
                new BulkDiscountPolicy());
        pricingService = new PricingServiceImpl(bookRepository, policies);
        cleanCode = Book.builder().id(1L).title("Clean Code").price(new BigDecimal("42.99")).build();
    }

    @Test
    void quote_studentDiscount() {
        when(bookRepository.findById(1L)).thenReturn(Optional.of(cleanCode));

        PriceQuoteResponse quote = pricingService.calculateQuote(1L, 2, "STUDENT");

        // 42.99 x 2 = 85.98; 10% = 8.60; total 77.38.
        assertThat(quote.totalPrice()).isEqualByComparingTo("77.38");
        assertThat(quote.discountAmount()).isEqualByComparingTo("8.60");
        assertThat(quote.discountCode()).isEqualTo("STUDENT");
    }

    @Test
    void quote_bulkDiscount_atThreshold() {
        when(bookRepository.findById(1L)).thenReturn(Optional.of(cleanCode));

        PriceQuoteResponse quote = pricingService.calculateQuote(1L, 5, "BULK");

        // 42.99 x 5 = 214.95; 15% = 32.24; total 182.71.
        assertThat(quote.totalPrice()).isEqualByComparingTo("182.71");
        assertThat(quote.discountAmount()).isEqualByComparingTo("32.24");
    }

    @Test
    void quote_bulkDiscount_belowThreshold_noDiscount() {
        when(bookRepository.findById(1L)).thenReturn(Optional.of(cleanCode));

        PriceQuoteResponse quote = pricingService.calculateQuote(1L, 4, "BULK");

        assertThat(quote.totalPrice()).isEqualByComparingTo("171.96");
        assertThat(quote.discountAmount()).isEqualByComparingTo("0");
    }

    @Test
    void quote_noDiscount_fullPrice() {
        when(bookRepository.findById(1L)).thenReturn(Optional.of(cleanCode));

        PriceQuoteResponse quote = pricingService.calculateQuote(1L, 3, "NONE");

        assertThat(quote.totalPrice()).isEqualByComparingTo("128.97");
        assertThat(quote.discountAmount()).isEqualByComparingTo("0");
    }

    @Test
    void quote_discountCode_caseInsensitive() {
        when(bookRepository.findById(1L)).thenReturn(Optional.of(cleanCode));

        PriceQuoteResponse quote = pricingService.calculateQuote(1L, 1, "student");

        // 42.99 x 1 = 42.99; 10% = 4.30; total 38.69.
        assertThat(quote.discountCode()).isEqualTo("STUDENT");
        assertThat(quote.totalPrice()).isEqualByComparingTo("38.69");
    }

    @Test
    void quote_unknownDiscountCode_throws() {
        when(bookRepository.findById(1L)).thenReturn(Optional.of(cleanCode));

        assertThatThrownBy(() -> pricingService.calculateQuote(1L, 1, "VIP"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("VIP");
    }

    @Test
    void quote_unknownBook_throws() {
        when(bookRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> pricingService.calculateQuote(99L, 1, "NONE"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void quote_quantityZero_throws() {
        when(bookRepository.findById(1L)).thenReturn(Optional.of(cleanCode));

        assertThatThrownBy(() -> pricingService.calculateQuote(1L, 0, "NONE"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("quantity");
    }

    @Test
    void availableDiscounts_listsAllThree() {
        assertThat(pricingService.availableDiscounts())
                .extracting("code")
                .containsExactly("BULK", "NONE", "STUDENT");
    }
}
