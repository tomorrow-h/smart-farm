package com.api.smartfarm.specifications;

import com.api.smartfarm.dto.request.sensor.SensorReadingFilterRequest;
import com.api.smartfarm.dto.request.shared.DateRangeRequest;
import com.api.smartfarm.entities.SensorReading;
import com.api.smartfarm.enums.Parameter;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class SensorReadingSpecification {

    private SensorReadingSpecification() {
    }

    public static Specification<SensorReading> filter(
            SensorReadingFilterRequest filter,
            String keyword
    ) {
        Specification<SensorReading> specification =
                Specification.unrestricted();

        if (filter != null) {
            specification = specification
                    .and(hasDeviceId(filter.getDeviceId()))
                    .and(hasGardenId(filter.getGardenId()))
                    .and(hasParameter(filter.getParameter()))
                    .and(hasDateRange(filter.getDateRange()));
        }

        return specification.and(hasKeyword(keyword));
    }

    private static Specification<SensorReading> hasDeviceId(
            String deviceId
    ) {
        return (root, query, cb) -> {
            if (deviceId == null || deviceId.isBlank()) {
                return cb.conjunction();
            }

            return cb.equal(
                    root.join("device", JoinType.INNER).get("id"),
                    deviceId
            );
        };
    }

    private static Specification<SensorReading> hasGardenId(
            String gardenId
    ) {
        return (root, query, cb) -> {
            if (gardenId == null || gardenId.isBlank()) {
                return cb.conjunction();
            }

            return cb.equal(
                    root.join("device", JoinType.INNER)
                            .join("garden", JoinType.INNER)
                            .get("id"),
                    gardenId
            );
        };
    }

    private static Specification<SensorReading> hasParameter(
            Parameter parameter
    ) {
        return (root, query, cb) -> {
            if (parameter == null) {
                return cb.conjunction();
            }

            return cb.equal(root.get("parameter"), parameter);
        };
    }

    private static Specification<SensorReading> hasDateRange(
            DateRangeRequest dateRange
    ) {
        return (root, query, cb) -> {
            if (dateRange == null) {
                return cb.conjunction();
            }

            LocalDate startDate = dateRange.getStartDate();
            LocalDate endDate = dateRange.getEndDate();

            if (startDate != null && endDate != null) {
                LocalDateTime start = startDate.atStartOfDay();
                LocalDateTime endExclusive =
                        endDate.plusDays(1).atStartOfDay();

                return cb.and(
                        cb.greaterThanOrEqualTo(
                                root.get("recordedAt"), start
                        ),
                        cb.lessThan(
                                root.get("recordedAt"), endExclusive
                        )
                );
            }

            if (startDate != null) {
                return cb.greaterThanOrEqualTo(
                        root.get("recordedAt"),
                        startDate.atStartOfDay()
                );
            }

            if (endDate != null) {
                return cb.lessThan(
                        root.get("recordedAt"),
                        endDate.plusDays(1).atStartOfDay()
                );
            }

            return cb.conjunction();
        };
    }

    private static Specification<SensorReading> hasKeyword(
            String keyword
    ) {
        return (root, query, cb) -> {
            if (keyword == null || keyword.isBlank()) {
                return cb.conjunction();
            }

            String pattern =
                    "%" + keyword.trim().toLowerCase() + "%";

            return cb.or(
                    cb.like(
                            cb.lower(root.get("parameter").as(String.class)),
                            pattern
                    ),
                    cb.like(
                            cb.lower(root.get("device").get("name")),
                            pattern
                    ),
                    cb.like(
                            cb.lower(
                                    root.get("device")
                                            .get("garden")
                                            .get("name")
                            ),
                            pattern
                    )
            );
        };
    }
}