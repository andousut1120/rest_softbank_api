package com.example.userapi.service;

import com.example.userapi.dto.CreateUserRequest;
import com.example.userapi.dto.UpdateUserRequest;
import com.example.userapi.exception.UnauthorizedException;
import com.example.userapi.exception.UserNotFoundException;
import com.example.userapi.model.User;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class UserService {

    private final Map<UUID, User> store = new ConcurrentHashMap<>();

    public User create(CreateUserRequest request) {

        boolean exists = store.values().stream()
                .anyMatch(u -> u.getUser_id().equals(request.getUser_Id()));

        if (exists) {
            throw new IllegalArgumentException("user_id already exists");
        }

        OffsetDateTime now = OffsetDateTime.now();

        User user = new User(
                UUID.randomUUID(),
                request.getUser_Id(),
                request.getPassword(),
                request.getUser_Id(),
                null,
                now,
                now
        );

        store.put(user.getId(), user);
        return user;
    }

    public User getByUserId(String user_id) {
        return store.values().stream()
                .filter(u -> u.getUser_id().equals(user_id))
                .findFirst()
                .orElseThrow(() -> new UserNotFoundException("No user found"));
    }

    public User getByUserIdWithAuthentication(String pathUserId, String authUserId, String password) {
        User user = getByUserId(pathUserId);

        if (!user.getUser_id().equals(authUserId) || !user.getPassword().equals(password)) {
            throw new UnauthorizedException("Authentication failed");
        }

        return user;
    }

    public User updateByUserId(String pathUserId, String authUserId, String authPassword, UpdateUserRequest request) {
        User user = getByUserId(pathUserId);

        if (!user.getUser_id().equals(authUserId) || !user.getPassword().equals(authPassword)) {
            throw new UnauthorizedException("Authentication failed");
        }

        validatePatchRequest(request);

        if (request.getNickname() != null) {
            if (request.getNickname().isEmpty()) {
                user.setNickname(user.getUser_id());
            } else {
                user.setNickname(request.getNickname());
            }
        }

        if (request.getComment() != null) {
            if (request.getComment().isEmpty()) {
                user.setComment(null);
            } else {
                user.setComment(request.getComment());
            }
        }

        user.setUpdatedAt(OffsetDateTime.now());
        return user;
    }

    private void validatePatchRequest(UpdateUserRequest request) {
        boolean nicknameProvided = request.getNickname() != null;
        boolean commentProvided = request.getComment() != null;

        if (!nicknameProvided && !commentProvided) {
            throw new IllegalArgumentException("nickname or comment is required");
        }

        if (nicknameProvided) {
            validateNickname(request.getNickname());
        }

        if (commentProvided) {
            validateComment(request.getComment());
        }
    }

    private void validateNickname(String nickname) {
        if (nickname.length() > 30) {
            throw new IllegalArgumentException("nickname is too long");
        }
        if (containsControlCharacter(nickname)) {
            throw new IllegalArgumentException("nickname contains invalid characters");
        }
    }

    private void validateComment(String comment) {
        if (comment.length() > 100) {
            throw new IllegalArgumentException("comment is too long");
        }
        if (containsControlCharacter(comment)) {
            throw new IllegalArgumentException("comment contains invalid characters");
        }
    }

    private boolean containsControlCharacter(String value) {
        for (int i = 0; i < value.length(); i++) {
            if (Character.isISOControl(value.charAt(i))) {
                return true;
            }
        }
        return false;
    }

    public void close(String authUserId, String authPassword) {
        User user = getByUserId(authUserId);

        if (!user.getPassword().equals(authPassword)) {
            throw new UnauthorizedException("Authentication failed");
        }

        store.remove(user.getId());
    }
}