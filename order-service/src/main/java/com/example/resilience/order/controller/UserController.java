package com.example.resilience.order.controller;

import com.example.resilience.order.client.UserClient;
import com.example.resilience.order.model.UserDto;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserClient userClient;

    @GetMapping("/{id}")
    public UserDto getUser(@PathVariable Long id) {
        return userClient.getUser(id);
    }
}
