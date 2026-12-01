package com.api.smartfarm.repositories;

import com.api.smartfarm.entities.Garden;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GardenRepository extends JpaRepository<Garden, String> {

    boolean existsByCodeIgnoreCase(String code);

    List<Garden> findAllByOrderByNameAsc();
}