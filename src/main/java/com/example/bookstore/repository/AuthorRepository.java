package com.example.bookstore.repository;

import com.example.bookstore.model.Author;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA derives the implementation from the interface at
 * runtime — no SQL is written for these. Method names are parsed
 * into queries (existsByEmail -> "select count ... where email = ?").
 */
@Repository
public interface AuthorRepository extends JpaRepository<Author, Long> {

    boolean existsByEmail(String email);
}
