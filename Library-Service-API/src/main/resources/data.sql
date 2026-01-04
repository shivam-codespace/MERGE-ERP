-- Insert sample categories
INSERT INTO categories (id, name, description, status, created_at, updated_at) VALUES
('a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11', 'Fiction', 'Fiction books and novels', 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('b0eebc99-9c0b-4ef8-bb6d-6bb9bd380a12', 'Science', 'Science and technology books', 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('c0eebc99-9c0b-4ef8-bb6d-6bb9bd380a13', 'History', 'Historical books and biographies', 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('d0eebc99-9c0b-4ef8-bb6d-6bb9bd380a14', 'Programming', 'Computer programming and software development', 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('e0eebc99-9c0b-4ef8-bb6d-6bb9bd380a15', 'Mathematics', 'Mathematics and statistics books', 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON CONFLICT (id) DO NOTHING;

-- Insert sample books
INSERT INTO books (id, title, author, isbn, category_id, publisher, published_date, available_copies, total_copies, status, created_at, updated_at) VALUES
('f0eebc99-9c0b-4ef8-bb6d-6bb9bd380a16', 'Clean Code', 'Robert C. Martin', '978-0132350884', 'd0eebc99-9c0b-4ef8-bb6d-6bb9bd380a14', 'Prentice Hall', '2008-08-01', 5, 5, 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('10eebc99-9c0b-4ef8-bb6d-6bb9bd380a17', 'The Pragmatic Programmer', 'Andrew Hunt', '978-0201616224', 'd0eebc99-9c0b-4ef8-bb6d-6bb9bd380a14', 'Addison-Wesley', '1999-10-30', 3, 3, 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('20eebc99-9c0b-4ef8-bb6d-6bb9bd380a18', '1984', 'George Orwell', '978-0451524935', 'a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11', 'Signet Classic', '1950-06-08', 10, 10, 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('30eebc99-9c0b-4ef8-bb6d-6bb9bd380a19', 'A Brief History of Time', 'Stephen Hawking', '978-0553380163', 'b0eebc99-9c0b-4ef8-bb6d-6bb9bd380a12', 'Bantam', '1988-04-01', 7, 7, 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('40eebc99-9c0b-4ef8-bb6d-6bb9bd380a20', 'Sapiens', 'Yuval Noah Harari', '978-0062316097', 'c0eebc99-9c0b-4ef8-bb6d-6bb9bd380a13', 'Harper', '2015-02-10', 8, 8, 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('50eebc99-9c0b-4ef8-bb6d-6bb9bd380a21', 'Introduction to Algorithms', 'Thomas H. Cormen', '978-0262033848', 'd0eebc99-9c0b-4ef8-bb6d-6bb9bd380a14', 'MIT Press', '2009-07-31', 4, 4, 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('60eebc99-9c0b-4ef8-bb6d-6bb9bd380a22', 'The Great Gatsby', 'F. Scott Fitzgerald', '978-0743273565', 'a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11', 'Scribner', '1925-04-10', 12, 12, 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('70eebc99-9c0b-4ef8-bb6d-6bb9bd380a23', 'Calculus', 'James Stewart', '978-1285740621', 'e0eebc99-9c0b-4ef8-bb6d-6bb9bd380a15', 'Cengage Learning', '2015-01-01', 6, 6, 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON CONFLICT (isbn) DO NOTHING;
