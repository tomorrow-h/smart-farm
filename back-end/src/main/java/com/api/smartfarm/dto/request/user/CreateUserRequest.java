package com.api.smartfarm.dto.request.user;

import com.api.smartfarm.common.constants.ValidationRule;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class CreateUserRequest {
    @NotBlank
    @Pattern(regexp = ValidationRule.Username.REGEX,
            message = ValidationRule.Username.MESSAGE)
    private String username;

    @NotBlank
    @Pattern(regexp = ValidationRule.Password.REGEX,
            message = ValidationRule.Password.MESSAGE)
    private String password;

    private String fullName;

    @NotBlank
    @Pattern(regexp = ValidationRule.Email.REGEX,
            message = ValidationRule.Email.MESSAGE)
    private String email;

    @Pattern(regexp = ValidationRule.Phone.REGEX,
            message = ValidationRule.Phone.MESSAGE)
    private String phone;

    @NotBlank
    private String role;
}