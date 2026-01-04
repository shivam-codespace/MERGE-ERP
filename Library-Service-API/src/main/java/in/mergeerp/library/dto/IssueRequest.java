package in.mergeerp.library.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class IssueRequest {

    @NotNull(message = "Member ID is required")
    private UUID memberId;

    @NotNull(message = "Book ID is required")
    private UUID bookId;

    // Manual Builder
    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private UUID memberId;
        private UUID bookId;

        public Builder memberId(UUID memberId) {
            this.memberId = memberId;
            return this;
        }

        public Builder bookId(UUID bookId) {
            this.bookId = bookId;
            return this;
        }

        public IssueRequest build() {
            IssueRequest request = new IssueRequest();
            request.memberId = this.memberId;
            request.bookId = this.bookId;
            return request;
        }
    }
}
