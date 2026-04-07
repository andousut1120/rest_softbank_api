package com.example.userapi.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;


public class CreateUserRequest {

    @JsonProperty("user_id")
    @NotBlank
    @Size(min = 6, max = 20)
    @Pattern(regexp = "^[a-zA-Z0-9]+$")
    private String user_id;

    @NotBlank
    @Size(min = 8, max = 20)
    @Pattern(regexp = "^[\\x21-\\x7E]+$")
    private String password;

    public String getUser_Id() { return user_id; }
    public void setUser_Id(String user_id) { this.user_id = user_id; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}