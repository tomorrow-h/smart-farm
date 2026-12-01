package com.api.smartfarm.entities;

import com.api.smartfarm.enums.GardenStatus;

import jakarta.persistence.*;
import lombok.*;

import java.util.Set;

@Entity(name = "gardens")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Garden extends BaseEntity{

    @Column(nullable = false, columnDefinition = "VARCHAR(255)")
    private String name;

    @Column(unique = true, nullable = false, columnDefinition = "VARCHAR(10)")
    private String code;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private GardenStatus status;

    @OneToMany(mappedBy = "garden")
    private Set<Device> devices;
}
