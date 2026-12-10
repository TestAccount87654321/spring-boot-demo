package com.example.bookstore.service.impl;

import com.example.bookstore.dto.BookResponse;
import com.example.bookstore.mapper.BookMapper;
import com.example.bookstore.model.Book;
import com.example.bookstore.repository.BookRepository;
import com.example.bookstore.service.StreamDemoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Comparator;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * The single implementation of {@link StreamDemoService}. A showcase
 * of the Stream API operations EPAM interviews test most.
 *
 * <p>All reads run inside a read-only transaction so the LAZY author
 * association can be touched safely — without it, touching
 * {@code book.getAuthor()} outside a transaction throws
 * LazyInitializationException. That is also why the mapper's
 * {@code toResponse} is only ever called from inside a service method.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StreamDemoServiceImpl implements StreamDemoService {

    private final BookRepository bookRepository;
    private final BookMapper bookMapper;

    private List<Book> allBooks() {
        return bookRepository.findAll();
    }

    @Override
    public List<String> titlesAbovePrice(BigDecimal minPrice) {
        return allBooks().stream()
                .filter(b -> b.getPrice().compareTo(minPrice) > 0)
                .map(Book::getTitle)
                .toList();
    }

    @Override
    public List<String> allTitles() {
        return allBooks().stream()
                .map(Book::getTitle)
                .toList();
    }

    @Override
    public List<BookResponse> booksSortedByPrice(boolean descending) {
        Comparator<Book> byPrice = Comparator.comparing(Book::getPrice);
        if (descending) {
            byPrice = byPrice.reversed();
        }
        return allBooks().stream()
                .sorted(byPrice)
                .map(bookMapper::toResponse)
                .toList();
    }

    @Override
    public Map<String, List<String>> titlesGroupedByAuthor() {
        return allBooks().stream()
                .collect(Collectors.groupingBy(
                        b -> b.getAuthor().getName(),
                        Collectors.mapping(Book::getTitle, Collectors.toList())));
    }

    @Override
    public Map<String, Long> bookCountByAuthor() {
        return allBooks().stream()
                .collect(Collectors.groupingBy(
                        b -> b.getAuthor().getName(),
                        Collectors.counting()));
    }

    @Override
    public Optional<BookResponse> mostExpensiveBook() {
        return allBooks().stream()
                .max(Comparator.comparing(Book::getPrice))
                .map(bookMapper::toResponse);
    }

    @Override
    public Optional<BookResponse> cheapestBook() {
        return allBooks().stream()
                .min(Comparator.comparing(Book::getPrice))
                .map(bookMapper::toResponse);
    }

    @Override
    public Optional<BookResponse> secondMostExpensiveBook() {
        return allBooks().stream()
                .sorted(Comparator.comparing(Book::getPrice).reversed())
                .skip(1)
                .findFirst()
                .map(bookMapper::toResponse);
    }

    @Override
    public BigDecimal totalPrice() {
        return allBooks().stream()
                .map(Book::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    public DoubleSummaryStatistics priceStats() {
        return allBooks().stream()
                .collect(Collectors.summarizingDouble(b -> b.getPrice().doubleValue()));
    }

    @Override
    public String titlesJoined() {
        return allBooks().stream()
                .map(Book::getTitle)
                .collect(Collectors.joining(", "));
    }

    @Override
    public Map<Boolean, List<BookResponse>> booksPartitionedByPrice(BigDecimal threshold) {
        return allBooks().stream()
                .collect(Collectors.partitioningBy(
                        b -> b.getPrice().compareTo(threshold) > 0,
                        Collectors.mapping(bookMapper::toResponse, Collectors.toList())));
    }

    @Override
    public List<String> distinctAuthorNames() {
        return allBooks().stream()
                .map(b -> b.getAuthor().getName())
                .distinct()
                .toList();
    }

    @Override
    public boolean anyBookAbovePrice(BigDecimal minPrice) {
        return allBooks().stream()
                .anyMatch(b -> b.getPrice().compareTo(minPrice) > 0);
    }

    @Override
    public boolean allBooksAbovePrice(BigDecimal minPrice) {
        return allBooks().stream()
                .allMatch(b -> b.getPrice().compareTo(minPrice) > 0);
    }

    @Override
    public Optional<BookResponse> firstBookWithTitlePrefix(String prefix) {
        return allBooks().stream()
                .filter(b -> b.getTitle().startsWith(prefix))
                .findFirst()
                .map(bookMapper::toResponse);
    }

    @Override
    public List<String> distinctWordsInTitles() {
        return allBooks().stream()
                .map(Book::getTitle)
                .flatMap(title -> Arrays.stream(title.split("\\s+")))
                .map(String::toLowerCase)
                .distinct()
                .sorted()
                .toList();
    }

    @Override
    public List<BookResponse> topNMostExpensive(int n) {
        return allBooks().stream()
                .sorted(Comparator.comparing(Book::getPrice).reversed())
                .limit(n)
                .map(bookMapper::toResponse)
                .toList();
    }

    @Override
    public List<String> distinctWordsInTitlesParallel() {
        return allBooks().stream()
                .parallel()
                .map(Book::getTitle)
                .flatMap(title -> Arrays.stream(title.split("\\s+")))
                .map(String::toLowerCase)
                .distinct()
                .sorted()
                .toList();
    }
}
