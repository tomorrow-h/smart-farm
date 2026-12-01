package com.api.smartfarm.repositories;

import com.api.smartfarm.entities.DeviceLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DeviceLogRepository extends JpaRepository<DeviceLog, String> {
    Page<DeviceLog> findByDeviceId(String deviceId, Pageable pageable);
}