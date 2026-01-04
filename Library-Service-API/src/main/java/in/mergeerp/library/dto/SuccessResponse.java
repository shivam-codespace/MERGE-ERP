package in.mergeerp.library.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SuccessResponse<T> {

    private LocalDateTime timestamp;
    private int status;
    private String message;
    private T data;

    // Manual Builder
    public static <T> Builder<T> builder() {
        return new Builder<>();
    }

    public static class Builder<T> {
        private LocalDateTime timestamp;
        private int status;
        private String message;
        private T data;

        public Builder<T> timestamp(LocalDateTime timestamp) {
            this.timestamp = timestamp;
            return this;
        }

        public Builder<T> status(int status) {
            this.status = status;
            return this;
        }

        public Builder<T> message(String message) {
            this.message = message;
            return this;
        }

        public Builder<T> data(T data) {
            this.data = data;
            return this;
        }

        public SuccessResponse<T> build() {
            SuccessResponse<T> response = new SuccessResponse<>();
            response.timestamp = this.timestamp;
            response.status = this.status;
            response.message = this.message;
            response.data = this.data;
            return response;
        }
    }
}
