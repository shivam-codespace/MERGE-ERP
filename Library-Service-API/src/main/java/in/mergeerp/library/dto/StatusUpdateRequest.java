package in.mergeerp.library.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StatusUpdateRequest {

    @NotBlank(message = "Status is required")
    private String status;

    // Manual Builder
    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String status;

        public Builder status(String status) {
            this.status = status;
            return this;
        }

        public StatusUpdateRequest build() {
            StatusUpdateRequest request = new StatusUpdateRequest();
            request.status = this.status;
            return request;
        }
    }
}
