package com.api.smartfarm.repositories;

import com.api.smartfarm.entities.DeviceSchedule;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DeviceScheduleRepository extends JpaRepository<DeviceSchedule, String> {
    @EntityGraph(attributePaths = {"device", "daysOfWeek"})
    List<DeviceSchedule> findByDevice_IdOrderByCreatedAtDesc(String deviceId);
    @EntityGraph(attributePaths = {"device", "daysOfWeek"})
    List<DeviceSchedule> findAllByOrderByCreatedAtDesc();
    boolean existsByDevice_IdAndEnabledTrue(String deviceId);
}
