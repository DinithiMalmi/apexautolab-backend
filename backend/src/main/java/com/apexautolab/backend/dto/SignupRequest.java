package com.apexautolab.backend.dto;

import lombok.Data;

@Data
public class SignupRequest {
    private String fullName;
    private String phone;   // use phone instead of email
    private String password;
}
