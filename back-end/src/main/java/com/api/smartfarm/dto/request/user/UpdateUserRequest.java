package com.api.smartfarm.dto.request.user;

import com.api.smartfarm.common.constants.ValidationRule;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class UpdateUserRequest {
    private String fullName;

    @NotBlank
    @Pattern(regexp = ValidationRule.Email.REGEX,
            message = ValidationRule.Email.MESSAGE)
    private String email;

    @Pattern(regexp = ValidationRule.Phone.REGEX,
            message = ValidationRule.Phone.MESSAGE)
    private String phone;
}