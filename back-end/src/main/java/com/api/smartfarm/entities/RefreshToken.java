package com.api.smartfarm.entities;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity(name = "refresh_tokens")
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RefreshToken extends BaseEntity {
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "expired_time")
    private LocalDateTime expiredTime;

    @Column(name = "is_revoked")
    private boolean isRevoked;

    @Column(name = "refresh_token", columnDefinition = "VARCHAR(60)", unique = true, nullable = false)
    private String token;

    @Column(name = "revoked_at")
    private LocalDateTime revokedAt;
}