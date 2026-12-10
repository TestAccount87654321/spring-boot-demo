package com.example.bookstore.service;

import com.example.bookstore.dto.BookRequest;
import com.example.bookstore.dto.BookResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Contract for book business logic. Controllers and other services
 * depend on this interface, never on the implementation — that is
 * the point of the split, and it is also a favourite interview
 * question ("why interface + Impl?"):
 *
 * <ul>
 *   <li><b>Decoupling:</b> callers code to the contract. The
 *   implementation can be swapped (a cached variant, a stub for a
 *   demo) without touching a single controller.</li>
 *   <li><b>Testing:</b> a controller test mocks this interface with
 *   Mockito — mocking an interface is trivial, and the test never
 *   pulls in repositories or JPA.</li>
 *   <li><b>Spring proxies:</b> @Transactional, @Cacheable, @Async
 *   and @PreAuthorize all work through a proxy built around the
 *   interface. With one implementation Spring uses a JDK dynamic
 *   proxy; the bean you inject IS the interface type.</li>
 * </ul>
 *
 * <p>The single implementation lives in
 * {@code com.example.bookstore.service.impl.BookServiceImpl}.
 * Transaction boundaries live on the implementation, not here:
 * @Transactional on an interface method is honoured by a JDK proxy
 * but silently ignored by a CGLIB proxy on the concrete class, so
 * annotating the impl is the only placement that always works.
 *
 * <p>Rules the implementation enforces: the author must exist,
 * ISBNs are unique, and a missing book is a 404
 * (ResourceNotFoundException) rather than an empty result.
 */
public interface BookService {

    Page<BookResponse> listBooks(Pageable pageable);

    Page<BookResponse> searchBooks(String title, Pageable pageable);

    Page<BookResponse> listBooksByAuthor(Long authorId, Pageable pageable);

    BookResponse getBook(Long id);

    BookResponse createBook(BookRequest request);

    /**
     * PUT = full replace: every field in the request overwrites the
     * stored book (a missing field becomes null). For a partial update
     * you would use PATCH with a different DTO — keeping the two
     * separate is a common interview talking point.
     */
    BookResponse updateBook(Long id, BookRequest request);

    void deleteBook(Long id);
}
