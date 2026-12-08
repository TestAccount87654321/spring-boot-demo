-- Seed data: runs on every startup (create-drop + defer-datasource-initialization).
-- IDs are explicit so the curl examples in the README are stable.

INSERT INTO authors (id, name, email, bio, created_at, updated_at) VALUES
(1, 'Robert C. Martin', 'uncle.bob@example.com', 'Author of Clean Code and Clean Architecture.', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 'Joshua Bloch', 'joshua.bloch@example.com', 'Author of Effective Java; former Google and Sun engineer.', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO books (id, title, isbn, price, published_date, author_id, created_at, updated_at) VALUES
(1, 'Clean Code', '9780132350884', 42.99, '2008-08-01', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 'Clean Architecture', '9780134494166', 39.99, '2017-09-10', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(3, 'Effective Java', '9780134685991', 49.99, '2018-01-06', 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
