package com.api.smartfarm.repositories;

import com.api.smartfarm.entities.SensorReading;
import com.api.smartfarm.enums.Parameter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface SensorReadingRepository extends JpaRepository<SensorReading, String>,
        JpaSpecificationExecutor<SensorReading> {
    @Query("""
        SELECT sr
        FROM sensor_readings sr
        JOIN sr.device d
        WHERE NOT EXISTS (
            SELECT newer.id
            FROM sensor_readings newer
            WHERE newer.device = sr.device
              AND newer.parameter = sr.parameter
              AND (
                  newer.recordedAt > sr.recordedAt
                  OR (
                      newer.recordedAt = sr.recordedAt
                      AND newer.id > sr.id
                  )
              )
        )
        ORDER BY sr.recordedAt DESC
        """)
    List<SensorReading> findLatestReadings();

    @Query("""
        SELECT sr
        FROM sensor_readings sr
        JOIN sr.device d
        WHERE d.garden.id = :gardenId
          AND NOT EXISTS (
              SELECT newer.id
              FROM sensor_readings newer
              WHERE newer.device = sr.device
                AND newer.parameter = sr.parameter
                AND (
                    newer.recordedAt > sr.recordedAt
                    OR (
                        newer.recordedAt = sr.recordedAt
                        AND newer.id > sr.id
                    )
                )
          )
        ORDER BY sr.recordedAt DESC
        """)
    List<SensorReading> findLatestReadingsByGardenId(
            @Param("gardenId") String gardenId
    );

    @Query("""
        SELECT sr
        FROM sensor_readings sr
        WHERE sr.device.id = :deviceId
          AND sr.parameter = :parameter
          AND sr.recordedAt >= :startDate
          AND sr.recordedAt <= :endDate
        ORDER BY sr.recordedAt ASC
        """)
    List<SensorReading> findChartData(
            @Param("deviceId") String deviceId,
            @Param("parameter") Parameter parameter,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );

    Optional<SensorReading> findFirstByDevice_IdOrderByRecordedAtDesc(String deviceId);
}
