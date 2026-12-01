package com.api.smartfarm.repositories;

import com.api.smartfarm.entities.Device;
import com.api.smartfarm.enums.DeviceStatus;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface DeviceRepository extends JpaRepository<Device, String>, JpaSpecificationExecutor<Device> {
    long countByGarden_Id(String gardenId);
    boolean existsByDeviceCode(String deviceCode);
    boolean existsByDeviceCodeAndIdNot(String deviceCode, String id);
    Optional<Device> findByDeviceCode(String deviceCode);

    @Modifying
    @Query("update devices d set d.status = :online, d.lastSeenAt = :seenAt " +
            "where d.id = :deviceId and d.status <> :inactive")
    int markAdafruitReading(@Param("deviceId") String deviceId,
                            @Param("seenAt") LocalDateTime seenAt,
                            @Param("online") DeviceStatus online,
                            @Param("inactive") DeviceStatus inactive);

    @Modifying
    @Query("update devices d set d.status = :offline " +
            "where d.status = :online and (d.lastSeenAt is null or d.lastSeenAt < :cutoff)")
    int markStaleDevicesOffline(@Param("cutoff") LocalDateTime cutoff,
                                @Param("online") DeviceStatus online,
                                @Param("offline") DeviceStatus offline);
}