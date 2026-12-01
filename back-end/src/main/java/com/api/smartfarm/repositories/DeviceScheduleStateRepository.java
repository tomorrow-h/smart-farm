package com.api.smartfarm.repositories;

import com.api.smartfarm.entities.DeviceScheduleState;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface DeviceScheduleStateRepository extends JpaRepository<DeviceScheduleState, String> {
    Optional<DeviceScheduleState> findByDevice_Id(String deviceId);
    @Modifying
    @Query(value = "insert into device_schedule_states (id, created_at, updated_at, device_id, last_command_on) " +
            "values (:id, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, :deviceId, false) on conflict (device_id) do nothing", nativeQuery = true)
    void initialize(@Param("id") String id, @Param("deviceId") String deviceId);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from device_schedule_states s where s.device.id = :deviceId")
    Optional<DeviceScheduleState> lockByDeviceId(@Param("deviceId") String deviceId);
    @Query("select s.device.id from device_schedule_states s")
    List<String> findDeviceIds();
}
