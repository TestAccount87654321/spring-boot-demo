package com.example.bookstore;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point. @SpringBootApplication is a shortcut for
 * @Configuration + @EnableAutoConfiguration + @ComponentScan —
 * auto-configuration is what makes a Spring Boot app start with
 * almost no setup (it configures Tomcat, Jackson, JPA, etc.
 * from the starters on the classpath).
 */
@SpringBootApplication
public class BookstoreApplication {

    public static void main(String[] args) {
        SpringApplication.run(BookstoreApplication.class, args);
    }
}
