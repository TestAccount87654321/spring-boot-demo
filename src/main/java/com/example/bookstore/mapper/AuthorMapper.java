package com.example.bookstore.mapper;

import com.example.bookstore.dto.AuthorRequest;
import com.example.bookstore.dto.AuthorResponse;
import com.example.bookstore.model.Author;
import org.springframework.stereotype.Component;

/**
 * Manual mapping, kept in one place. Explicit mapping is verbose but
 * transparent — in an interview you can explain exactly what happens,
 * unlike generated mappers. It is also where the entity/DTO boundary
 * is enforced: the service never hands an entity to the web layer.
 */
@Component
public class AuthorMapper {

    public Author toEntity(AuthorRequest request) {
        return Author.builder()
                .name(request.name())
                .email(request.email())
                .bio(request.bio())
                .build();
    }

    public AuthorResponse toResponse(Author author) {
        return new AuthorResponse(
                author.getId(),
                author.getName(),
                author.getEmail(),
                author.getBio(),
                author.getCreatedAt(),
                author.getUpdatedAt()
        );
    }

    /** Full replace (PUT semantics): overwrite every mutable field. */
    public void updateEntity(Author author, AuthorRequest request) {
        author.setName(request.name());
        author.setEmail(request.email());
        author.setBio(request.bio());
    }
}
