package in.mergeerp.library.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class IssueResponse {

    private UUID id;
    private UUID memberId;
    private String memberName;
    private UUID bookId;
    private String bookTitle;
    private LocalDate issueDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private Double fineAmount;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Manual Builder
    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private UUID id;
        private UUID memberId;
        private String memberName;
        private UUID bookId;
        private String bookTitle;
        private LocalDate issueDate;
        private LocalDate dueDate;
        private LocalDate returnDate;
        private Double fineAmount;
        private String status;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public Builder id(UUID id) {
            this.id = id;
            return this;
        }

        public Builder memberId(UUID memberId) {
            this.memberId = memberId;
            return this;
        }

        public Builder memberName(String memberName) {
            this.memberName = memberName;
            return this;
        }

        public Builder bookId(UUID bookId) {
            this.bookId = bookId;
            return this;
        }

        public Builder bookTitle(String bookTitle) {
            this.bookTitle = bookTitle;
            return this;
        }

        public Builder issueDate(LocalDate issueDate) {
            this.issueDate = issueDate;
            return this;
        }

        public Builder dueDate(LocalDate dueDate) {
            this.dueDate = dueDate;
            return this;
        }

        public Builder returnDate(LocalDate returnDate) {
            this.returnDate = returnDate;
            return this;
        }

        public Builder fineAmount(Double fineAmount) {
            this.fineAmount = fineAmount;
            return this;
        }

        public Builder status(String status) {
            this.status = status;
            return this;
        }

        public Builder createdAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public Builder updatedAt(LocalDateTime updatedAt) {
            this.updatedAt = updatedAt;
            return this;
        }

        public IssueResponse build() {
            IssueResponse response = new IssueResponse();
            response.id = this.id;
            response.memberId = this.memberId;
            response.memberName = this.memberName;
            response.bookId = this.bookId;
            response.bookTitle = this.bookTitle;
            response.issueDate = this.issueDate;
            response.dueDate = this.dueDate;
            response.returnDate = this.returnDate;
            response.fineAmount = this.fineAmount;
            response.status = this.status;
            response.createdAt = this.createdAt;
            response.updatedAt = this.updatedAt;
            return response;
        }
    }
}
