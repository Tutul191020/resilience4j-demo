package com.example.resilience.order.client;

import com.example.resilience.order.model.UserDto;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@RequiredArgsConstructor
public class UserClient {

    private final RestClient paymentRestClient;

    @Retry(name = "userService", fallbackMethod = "getUserFallback")
    public UserDto getUser(Long id) {
        return paymentRestClient.get()
                .uri("/api/users/{id}", id)
                .retrieve()
                .body(UserDto.class);
    }

    @SuppressWarnings("unused")
    public UserDto getUserFallback(Long id, Throwable t) {
        return new UserDto(id, "UNKNOWN");
    }
}
