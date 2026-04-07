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

    @GetMapping("/users/{user_id}")
    public ApiResponse<UserResponse> getByUser_Id(
            @PathVariable String user_id,
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader) {

        Credentials credentials = parseBasicAuthorization(authorizationHeader);

        User user = service.getByUserIdWithAuthentication(
                user_id,
                credentials.user_id(),
                credentials.password()
        );

        return new ApiResponse<>(
                "User details by user_id",
                toResponse(user)
        );
    }

    @PatchMapping("/users/{user_id}")
    public ApiResponse<UserResponse> updateByUserId(
            @PathVariable String user_id,
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader,
            @RequestBody UpdateUserRequest request) {

        Credentials credentials = parseBasicAuthorization(authorizationHeader);

        User user = service.updateByUserId(
                user_id,
                credentials.user_id(),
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
                credentials.user_id(),
                credentials.password()
        );

        return new ApiResponse<>("Account and user successfully removed");
    }

    private UserResponse toResponse(User user) {
        String responseNickname = isBlank(user.getNickname()) ? user.getUser_id() : user.getNickname();

        return new UserResponse(
                user.getId(),
                user.getUser_id(),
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

            String user_id = decoded.substring(0, separatorIndex);
            String password = decoded.substring(separatorIndex + 1);

            if (user_id.isEmpty() || password.isEmpty()) {
                throw new UnauthorizedException("Authentication failed");
            }

            return new Credentials(user_id, password);
        } catch (IllegalArgumentException e) {
            throw new UnauthorizedException("Authentication failed");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private record Credentials(String user_id, String password) {
    }
}