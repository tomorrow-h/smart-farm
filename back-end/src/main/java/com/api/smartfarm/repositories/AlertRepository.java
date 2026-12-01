package com.api.smartfarm.repositories;

import com.api.smartfarm.entities.Alert;
import com.api.smartfarm.dto.response.alert.DeviceAlertGroup;
import com.api.smartfarm.enums.Parameter;
import com.api.smartfarm.enums.AlertStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface AlertRepository extends JpaRepository<Alert, String>, JpaSpecificationExecutor<Alert> {
    Optional<Alert> findFirstByThreshold_IdAndParameterAndEpisodeManagedTrueAndEndedAtIsNull(String thresholdId, Parameter parameter);
    Optional<Alert> findFirstByDevice_IdOrderByLastViolatedAtDescTriggeredAtDescIdDesc(String deviceId);
    Optional<Alert> findFirstByDevice_IdAndStatusOrderByLastViolatedAtDescTriggeredAtDescIdDesc(String deviceId, AlertStatus status);

    @Query(value = """
        select a.device.id as deviceId, a.device.name as deviceName, a.device.deviceCode as deviceCode,
            a.device.garden.name as gardenName, count(a) as alertCount,
            sum(case when a.status = com.api.smartfarm.enums.AlertStatus.ACTIVE then 1 else 0 end) as activeCount,
            sum(case when a.episodeManaged = true and a.endedAt is null then 1 else 0 end) as openCount,
            max(a.lastViolatedAt) as latestAt
        from alerts a where (:status is null or a.status = :status)
        group by a.device.id, a.device.name, a.device.deviceCode, a.device.garden.name
        order by max(a.lastViolatedAt) desc, a.device.id asc
        """, countQuery = "select count(distinct a.device.id) from alerts a where (:status is null or a.status = :status)")
    Page<DeviceAlertGroup> groupByDevice(@Param("status") AlertStatus status, Pageable pageable);
    @Query("""
        SELECT a
        FROM alerts a
        WHERE (:deviceId IS NULL OR a.device.id = :deviceId)
          AND (:status IS NULL OR a.status = :status)
          AND (:from IS NULL OR a.triggeredAt >= :from)
          AND (:to IS NULL OR a.triggeredAt <= :to)
        ORDER BY a.triggeredAt DESC
        """)
    Page<Alert> searchAlerts(
            @Param("deviceId") String deviceId,
            @Param("status") AlertStatus status,
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to,
            Pageable pageable
    );

    Optional<Alert> findById(String id);

    long countByStatus(AlertStatus status);
    @Query("select count(distinct a.device.id) from alerts a")
    long countDevicesWithAlerts();
    long countByEpisodeManagedTrueAndEndedAtIsNull();
}
