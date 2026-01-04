package in.mergeerp.library.service;

import in.mergeerp.library.dto.BookCreateRequest;
import in.mergeerp.library.dto.BookResponse;
import in.mergeerp.library.dto.BookUpdateRequest;
import in.mergeerp.library.dto.StatusUpdateRequest;
import in.mergeerp.library.entity.Book;
import in.mergeerp.library.entity.Category;
import in.mergeerp.library.exception.BusinessException;
import in.mergeerp.library.exception.DuplicateResourceException;
import in.mergeerp.library.exception.ResourceNotFoundException;
import in.mergeerp.library.repository.BookRepository;
import in.mergeerp.library.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookService {

    private final BookRepository bookRepository;
    private final CategoryRepository categoryRepository;

    @Transactional
    public BookResponse createBook(BookCreateRequest request) {
        log.info("Creating book with ISBN: {}", request.getIsbn());

        // Validate unique ISBN
        if (bookRepository.findByIsbn(request.getIsbn()).isPresent()) {
            throw new DuplicateResourceException("Book with ISBN " + request.getIsbn() + " already exists");
        }

        // Validate copies logic
        if (request.getAvailableCopies() > request.getTotalCopies()) {
            throw new BusinessException("Available copies cannot exceed total copies");
        }

        // Validate category exists
        Category category = categoryRepository.findByIdAndStatus(request.getCategoryId(), Category.CategoryStatus.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + request.getCategoryId()));

        Book book = Book.builder()
                .title(request.getTitle())
                .author(request.getAuthor())
                .isbn(request.getIsbn())
                .categoryId(request.getCategoryId())
                .publisher(request.getPublisher())
                .publishedDate(request.getPublishedDate())
                .availableCopies(request.getAvailableCopies())
                .totalCopies(request.getTotalCopies())
                .status(Book.BookStatus.ACTIVE)
                .build();

        Book savedBook = bookRepository.save(book);
        log.info("Book created successfully with ID: {}", savedBook.getId());

        return mapToResponse(savedBook, category.getName());
    }

    @Transactional
    public BookResponse updateBook(UUID id, BookUpdateRequest request) {
        log.info("Updating book with ID: {}", id);

        Book book = bookRepository.findByIdAndStatus(id, Book.BookStatus.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with ID: " + id));

        if (request.getTitle() != null) {
            book.setTitle(request.getTitle());
        }
        if (request.getAuthor() != null) {
            book.setAuthor(request.getAuthor());
        }
        if (request.getCategoryId() != null) {
            Category category = categoryRepository.findByIdAndStatus(request.getCategoryId(), Category.CategoryStatus.ACTIVE)
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + request.getCategoryId()));
            book.setCategoryId(request.getCategoryId());
        }
        if (request.getPublisher() != null) {
            book.setPublisher(request.getPublisher());
        }
        if (request.getPublishedDate() != null) {
            book.setPublishedDate(request.getPublishedDate());
        }
        if (request.getAvailableCopies() != null) {
            if (request.getAvailableCopies() > book.getTotalCopies()) {
                throw new BusinessException("Available copies cannot exceed total copies");
            }
            book.setAvailableCopies(request.getAvailableCopies());
        }
        if (request.getTotalCopies() != null) {
            if (book.getAvailableCopies() > request.getTotalCopies()) {
                throw new BusinessException("Total copies cannot be less than available copies");
            }
            book.setTotalCopies(request.getTotalCopies());
        }

        Book updatedBook = bookRepository.save(book);
        log.info("Book updated successfully with ID: {}", updatedBook.getId());

        Category category = categoryRepository.findById(updatedBook.getCategoryId()).orElse(null);
        return mapToResponse(updatedBook, category != null ? category.getName() : null);
    }

    @Transactional
    public void updateBookStatus(UUID id, StatusUpdateRequest request) {
        log.info("Updating book status with ID: {}", id);

        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with ID: " + id));

        try {
            Book.BookStatus status = Book.BookStatus.valueOf(request.getStatus().toUpperCase());
            book.setStatus(status);
            bookRepository.save(book);
            log.info("Book status updated successfully to: {}", status);
        } catch (IllegalArgumentException e) {
            throw new BusinessException("Invalid status value. Must be ACTIVE or INACTIVE");
        }
    }

    @Transactional
    public void deleteBook(UUID id) {
        log.info("Soft deleting book with ID: {}", id);

        Book book = bookRepository.findByIdAndStatus(id, Book.BookStatus.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with ID: " + id));

        book.setStatus(Book.BookStatus.INACTIVE);
        bookRepository.save(book);
        log.info("Book soft deleted successfully with ID: {}", id);
    }

    public BookResponse getBookById(UUID id) {
        log.info("Fetching book with ID: {}", id);

        Book book = bookRepository.findByIdAndStatus(id, Book.BookStatus.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with ID: " + id));

        Category category = categoryRepository.findById(book.getCategoryId()).orElse(null);
        return mapToResponse(book, category != null ? category.getName() : null);
    }

    public Page<BookResponse> searchBooks(String title, String author, UUID categoryId, String status, Pageable pageable) {
        log.info("Searching books with filters - title: {}, author: {}, categoryId: {}, status: {}", 
                title, author, categoryId, status);

        Book.BookStatus bookStatus = null;
        if (status != null) {
            try {
                bookStatus = Book.BookStatus.valueOf(status.toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new BusinessException("Invalid status value. Must be ACTIVE or INACTIVE");
            }
        }

        Page<Book> books = bookRepository.searchBooks(title, author, categoryId, bookStatus, pageable);
        
        return books.map(book -> {
            Category category = categoryRepository.findById(book.getCategoryId()).orElse(null);
            return mapToResponse(book, category != null ? category.getName() : null);
        });
    }

    private BookResponse mapToResponse(Book book, String categoryName) {
        return BookResponse.builder()
                .id(book.getId())
                .title(book.getTitle())
                .author(book.getAuthor())
                .isbn(book.getIsbn())
                .categoryId(book.getCategoryId())
                .categoryName(categoryName)
                .publisher(book.getPublisher())
                .publishedDate(book.getPublishedDate())
                .availableCopies(book.getAvailableCopies())
                .totalCopies(book.getTotalCopies())
                .status(book.getStatus().name())
                .createdAt(book.getCreatedAt())
                .updatedAt(book.getUpdatedAt())
                .build();
    }
}
