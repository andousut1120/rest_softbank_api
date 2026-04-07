package com.example.userapi.controller;

import com.example.userapi.dto.*;
import com.example.userapi.exception.UnauthorizedException;
import com.example.userapi.model.User;
import com.example.userapi.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

@RestController
public class UserController {

    private final UserService service;

    public UserController(UserService service) {
        this.service = service;
    }

    @PostMapping("/signup")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<UserResponse> create(@Valid @RequestBody CreateUserRequest request) {

        User user = service.create(request);

        return new ApiResponse<>(
                "Account successfully created",
                toResponse(user)
        );
    }

    @GetMapping("/users/{userId}")
    public ApiResponse<UserResponse> getByUserId(
            @PathVariable String userId,
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader) {

        Credentials credentials = parseBasicAuthorization(authorizationHeader);

        User user = service.getByUserIdWithAuthentication(
                userId,
                credentials.userId(),
                credentials.password()
        );

        return new ApiResponse<>(
                "User details by user_id",
                toResponse(user)
        );
    }

    @PatchMapping("/users/{userId}")
    public ApiResponse<UserResponse> updateByUserId(
            @PathVariable String userId,
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader,
            @RequestBody UpdateUserRequest request) {

        Credentials credentials = parseBasicAuthorization(authorizationHeader);

        User user = service.updateByUserId(
                userId,
                credentials.userId(),
                credentials.password(),
                request
        );

        return new ApiResponse<>(
                "User successfully updated",
                toResponse(user)
        );
    }

    @PostMapping("/close")
    public ApiResponse<Void> close(
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader) {

        Credentials credentials = parseBasicAuthorization(authorizationHeader);

        service.close(
                credentials.userId(),
                credentials.password()
        );

        return new ApiResponse<>("Account and user successfully removed");
    }

    private UserResponse toResponse(User user) {
        String responseNickname = isBlank(user.getNickname()) ? user.getUserId() : user.getNickname();

        return new UserResponse(
                user.getId(),
                user.getUserId(),
                responseNickname,
                user.getComment(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }

    private Credentials parseBasicAuthorization(String authorizationHeader) {
        if (authorizationHeader == null || !authorizationHeader.startsWith("Basic ")) {
            throw new UnauthorizedException("Authentication failed");
        }

        try {
            String base64Part = authorizationHeader.substring("Basic ".length());
            String decoded = new String(Base64.getDecoder().decode(base64Part), StandardCharsets.UTF_8);

            int separatorIndex = decoded.indexOf(':');
            if (separatorIndex < 0) {
                throw new UnauthorizedException("Authentication failed");
            }

            String userId = decoded.substring(0, separatorIndex);
            String password = decoded.substring(separatorIndex + 1);

            if (userId.isEmpty() || password.isEmpty()) {
                throw new UnauthorizedException("Authentication failed");
            }

            return new Credentials(userId, password);
        } catch (IllegalArgumentException e) {
            throw new UnauthorizedException("Authentication failed");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private record Credentials(String userId, String password) {
    }
}