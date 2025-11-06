package com.ahmedyassin.TravelSmart.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SignupResponse {
    private String message;
    private String username;
    private String email;
    private String errorMessage;

    public SignupResponse(String message, String username, String email) {
        this.message = message;
        this.username = username;
        this.email = email;
    }
}
