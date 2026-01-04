package in.mergeerp.library.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.PastOrPresent;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookUpdateRequest {

    private String title;
    private String author;
    private UUID categoryId;
    private String publisher;
    
    @PastOrPresent(message = "Published date cannot be in the future")
    private LocalDate publishedDate;
    
    @Min(value = 0, message = "Available copies cannot be negative")
    private Integer availableCopies;
    
    @Min(value = 1, message = "Total copies must be at least 1")
    private Integer totalCopies;

    // Manual Builder
    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String title;
        private String author;
        private UUID categoryId;
        private String publisher;
        private LocalDate publishedDate;
        private Integer availableCopies;
        private Integer totalCopies;

        public Builder title(String title) {
            this.title = title;
            return this;
        }

        public Builder author(String author) {
            this.author = author;
            return this;
        }

        public Builder categoryId(UUID categoryId) {
            this.categoryId = categoryId;
            return this;
        }

        public Builder publisher(String publisher) {
            this.publisher = publisher;
            return this;
        }

        public Builder publishedDate(LocalDate publishedDate) {
            this.publishedDate = publishedDate;
            return this;
        }

        public Builder availableCopies(Integer availableCopies) {
            this.availableCopies = availableCopies;
            return this;
        }

        public Builder totalCopies(Integer totalCopies) {
            this.totalCopies = totalCopies;
            return this;
        }

        public BookUpdateRequest build() {
            BookUpdateRequest request = new BookUpdateRequest();
            request.title = this.title;
            request.author = this.author;
            request.categoryId = this.categoryId;
            request.publisher = this.publisher;
            request.publishedDate = this.publishedDate;
            request.availableCopies = this.availableCopies;
            request.totalCopies = this.totalCopies;
            return request;
        }
    }
}
