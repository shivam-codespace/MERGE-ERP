package in.mergeerp.library.client;

import in.mergeerp.library.exception.BusinessException;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class AuthServiceClientFallback implements AuthServiceClient {

    @Override
    public UserResponse getUserById(UUID userId) {
        throw new BusinessException("Auth service is currently unavailable. Please try again later.");
    }
}
