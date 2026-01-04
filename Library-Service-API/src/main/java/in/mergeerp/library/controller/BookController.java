package in.mergeerp.library.controller;

import in.mergeerp.library.dto.*;
import in.mergeerp.library.service.BookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.UUID;

@RestController
@RequestMapping("/books")
@RequiredArgsConstructor
@Tag(name = "Book Management", description = "APIs for managing library books")
public class BookController {

    private final BookService bookService;

    @PostMapping
    @Operation(summary = "Create a new book", description = "Add a new book to the library")
    public ResponseEntity<SuccessResponse<BookResponse>> createBook(@Valid @RequestBody BookCreateRequest request) {
        BookResponse response = bookService.createBook(request);
        SuccessResponse<BookResponse> successResponse = SuccessResponse.<BookResponse>builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.CREATED.value())
                .message("Book created successfully")
                .data(response)
                .build();
        return new ResponseEntity<>(successResponse, HttpStatus.CREATED);
    }

    @GetMapping
    @Operation(summary = "Search books", description = "Search books with filters and pagination")
    public ResponseEntity<SuccessResponse<Page<BookResponse>>> searchBooks(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String author,
            @RequestParam(required = false) UUID categoryId,
            @RequestParam(required = false) String status,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        Page<BookResponse> response = bookService.searchBooks(title, author, categoryId, status, pageable);
        SuccessResponse<Page<BookResponse>> successResponse = SuccessResponse.<Page<BookResponse>>builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.OK.value())
                .message("Books retrieved successfully")
                .data(response)
                .build();
        return ResponseEntity.ok(successResponse);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get book by ID", description = "Retrieve a specific book by its ID")
    public ResponseEntity<SuccessResponse<BookResponse>> getBookById(@PathVariable UUID id) {
        BookResponse response = bookService.getBookById(id);
        SuccessResponse<BookResponse> successResponse = SuccessResponse.<BookResponse>builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.OK.value())
                .message("Book retrieved successfully")
                .data(response)
                .build();
        return ResponseEntity.ok(successResponse);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update book", description = "Update an existing book")
    public ResponseEntity<SuccessResponse<BookResponse>> updateBook(
            @PathVariable UUID id,
            @Valid @RequestBody BookUpdateRequest request) {
        BookResponse response = bookService.updateBook(id, request);
        SuccessResponse<BookResponse> successResponse = SuccessResponse.<BookResponse>builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.OK.value())
                .message("Book updated successfully")
                .data(response)
                .build();
        return ResponseEntity.ok(successResponse);
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Update book status", description = "Activate or deactivate a book")
    public ResponseEntity<SuccessResponse<Void>> updateBookStatus(
            @PathVariable UUID id,
            @Valid @RequestBody StatusUpdateRequest request) {
        bookService.updateBookStatus(id, request);
        SuccessResponse<Void> successResponse = SuccessResponse.<Void>builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.OK.value())
                .message("Book status updated successfully")
                .build();
        return ResponseEntity.ok(successResponse);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete book", description = "Soft delete a book (set status to INACTIVE)")
    public ResponseEntity<SuccessResponse<Void>> deleteBook(@PathVariable UUID id) {
        bookService.deleteBook(id);
        SuccessResponse<Void> successResponse = SuccessResponse.<Void>builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.OK.value())
                .message("Book deleted successfully")
                .build();
        return ResponseEntity.ok(successResponse);
    }
}
