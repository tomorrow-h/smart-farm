package com.api.smartfarm.dto.request.auth;

import com.api.smartfarm.common.constants.ValidationRule;

import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RegisterRequest {

    @Pattern(regexp = ValidationRule.Username.REGEX, message = ValidationRule.Username.MESSAGE)
    private String username;

    @Pattern(regexp = ValidationRule.Password.REGEX, message = ValidationRule.Password.MESSAGE)
    private String password;

    private String fullName;

    @Pattern(regexp = ValidationRule.Email.REGEX, message = ValidationRule.Email.MESSAGE)
    private String email;

    @Pattern(regexp = ValidationRule.Phone.REGEX, message = ValidationRule.Phone.MESSAGE)
    private String phone;
}