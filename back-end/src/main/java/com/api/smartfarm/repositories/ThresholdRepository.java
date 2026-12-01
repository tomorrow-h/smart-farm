package com.api.smartfarm.repositories;

import com.api.smartfarm.entities.Threshold;
import com.api.smartfarm.enums.Parameter;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ThresholdRepository extends JpaRepository<Threshold, String> {
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select t from thresholds t where t.device.id = :deviceId and t.parameter = :parameter")
    Optional<Threshold> lockForAlertEvaluation(
            @org.springframework.data.repository.query.Param("deviceId") String deviceId,
            @org.springframework.data.repository.query.Param("parameter") Parameter parameter);
    Optional<Threshold> findByDeviceIdAndParameter(
            String deviceId,
            Parameter parameter
    );

    List<Threshold> findAllByOrderByCreatedAtDesc();

    List<Threshold> findAllByDevice_IdOrderByCreatedAtDesc(
            String deviceId
    );

    List<Threshold> findAllByUser_IdOrderByCreatedAtDesc(
            String userId
    );

    List<Threshold> findAllByUser_IdAndDevice_IdOrderByCreatedAtDesc(
            String userId,
            String deviceId
    );

    Optional<Threshold> findByIdAndUser_Id(
            String id,
            String userId
    );

    boolean existsByDevice_IdAndParameter(
            String deviceId,
            Parameter parameter
    );

    boolean existsByDevice_IdAndParameterAndIdNot(
            String deviceId,
            Parameter parameter,
            String id
    );
}
