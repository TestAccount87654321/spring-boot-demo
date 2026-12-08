package com.example.bookstore;

import com.example.bookstore.controller.BookController;
import com.example.bookstore.dto.BookResponse;
import com.example.bookstore.service.BookService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Web slice test: only the web layer starts (controller + advice +
 * Jackson + validation), the service is mocked. This verifies routing,
 * JSON serialisation, status codes and validation — without a DB or
 * a running server. Faster than @SpringBootTest, more realistic than
 * a plain unit test.
 */
@WebMvcTest(BookController.class)
class BookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BookService bookService;

    @Test
    void listBooks_returns200WithPage() throws Exception {
        BookResponse book = new BookResponse(
                1L, "Clean Code", "9780132350884", new BigDecimal("42.99"),
                LocalDate.of(2008, 8, 1), 1L, "Robert C. Martin", null, null);
        when(bookService.listBooks(any())).thenReturn(new PageImpl<>(List.of(book), PageRequest.of(0, 10), 1));

        mockMvc.perform(get("/api/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].title").value("Clean Code"))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void listBooks_withTitleSearch_delegatesToSearch() throws Exception {
        when(bookService.searchBooks(any(), any())).thenReturn(new PageImpl<>(List.of(), PageRequest.of(0, 10), 0));

        mockMvc.perform(get("/api/books").param("title", "clean"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(0));
    }

    @Test
    void createBook_invalidBody_returns400() throws Exception {
        // Blank title, short ISBN, negative price, missing authorId —
        // every constraint violated at once.
        String invalidJson = """
                {
                  "title": "",
                  "isbn": "123",
                  "price": -5.00,
                  "publishedDate": "2008-08-01"
                }
                """;

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.errors.title").exists())
                .andExpect(jsonPath("$.errors.isbn").exists())
                .andExpect(jsonPath("$.errors.price").exists())
                .andExpect(jsonPath("$.errors.authorId").exists());
    }
}
