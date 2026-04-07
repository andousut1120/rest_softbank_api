package com.example.userapi.model;

import java.time.OffsetDateTime;
import java.util.UUID;

public class User {

    private UUID id;              // 内部ID
    private String user_id;        // 外部ID（ユーザー指定）
    private String password;
    private String nickname;
    private String comment;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;

    public User() {}

    public User(UUID id, String user_id, String password,
                String nickname, String comment,
                OffsetDateTime createdAt, OffsetDateTime updatedAt) {
        this.id = id;
        this.user_id = user_id;
        this.password = password;
        this.nickname = nickname;
        this.comment = comment;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getUser_id() { return user_id; }
    public void setUser_id(String user_id) { this.user_id = user_id; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }

    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }

    public OffsetDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(OffsetDateTime updatedAt) { this.updatedAt = updatedAt; }
}