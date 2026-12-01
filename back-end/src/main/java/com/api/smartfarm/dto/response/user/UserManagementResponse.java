package com.api.smartfarm.dto.response.user;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserManagementResponse {
    private String id;
    private String username;
    private String fullName;
    private String email;
    private String phone;
    private boolean active;
    private String role;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}