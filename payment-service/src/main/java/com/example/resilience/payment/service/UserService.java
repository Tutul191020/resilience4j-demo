package com.example.resilience.payment.service;

import com.example.resilience.payment.model.UserDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final ServiceBehavior serviceBehavior;

    public UserDto getUser(Long id) {
        if (serviceBehavior.shouldFailUserCall()) {
            throw new ServiceUnavailableException("Transient user service failure (demo)");
        }
        return new UserDto(id, "User-" + id);
    }
}
