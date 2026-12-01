package com.api.smartfarm.dto.request.garden;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CreateGardenRequest {

    @NotBlank(message = "Garden name is required")
    @Size(max = 255, message = "Garden name must not exceed 255 characters")
    private String name;

    @NotBlank(message = "Garden code is required")
    @Size(max = 10, message = "Garden code must not exceed 10 characters")
    private String code;

    private String description;
}