package com.quizarena.dto;

import jakarta.validation.constraints.NotBlank;

public class PlayerCreateRequest {

    @NotBlank(message = "Player name is required")
    private String name;

    private String email;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
