
package com.api.smartfarm.specifications;

import com.api.smartfarm.dto.request.activitylog.ActivityLogFilterRequest;
import com.api.smartfarm.dto.request.shared.DateRangeRequest;
import com.api.smartfarm.entities.ActivityLog;
import com.api.smartfarm.enums.ActivityType;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.Locale;

public final class ActivityLogSpecification {

    private ActivityLogSpecification() {
    }

    public static Specification<ActivityLog> filter(
        ActivityLogFilterRequest filter,
        String keyword
    ) {
        Specification<ActivityLog> specification =
                (root, query, cb) -> cb.conjunction();

        if (filter != null) {
            specification = specification
                .and(hasUser(filter.getUserId()))
                .and(hasDevice(filter.getDeviceId()))
                .and(hasActivityType(filter.getActivityType()))
                .and(hasAction(filter.getAction()))
                .and(hasDateRange(filter.getDateRange()));
        }

        return specification.and(hasKeyword(keyword));
    }

    private static Specification<ActivityLog> hasUser(String userId) {
        return (root, query, cb) -> {
            if (!StringUtils.hasText(userId)) {
                return cb.conjunction();
            }

            return cb.equal(
                root.join("user", JoinType.LEFT).get("id"),
                userId.trim()
            );
        };
    }

    private static Specification<ActivityLog> hasDevice(String deviceId) {
        return (root, query, cb) -> {
            if (!StringUtils.hasText(deviceId)) {
                return cb.conjunction();
            }

            return cb.equal(
                root.join("device", JoinType.LEFT).get("id"),
                deviceId.trim()
            );
        };
    }

    private static Specification<ActivityLog> hasActivityType(
        ActivityType activityType
    ) {
        return (root, query, cb) -> {
            if (activityType == null) {
                return cb.conjunction();
            }

            return cb.equal(
                root.get("activityType"),
                activityType
            );
        };
    }

    private static Specification<ActivityLog> hasAction(String action) {
        return (root, query, cb) -> {
            if (!StringUtils.hasText(action)) {
                return cb.conjunction();
            }

            return cb.like(
                cb.lower(root.get("action")),
                "%" + action.trim().toLowerCase(Locale.ROOT) + "%"
            );
        };
    }

    private static Specification<ActivityLog> hasDateRange(
        DateRangeRequest dateRange
    ) {
        return (root, query, cb) -> {
            if (dateRange == null) {
                return cb.conjunction();
            }

            LocalDate startDate = dateRange.getStartDate();
            LocalDate endDate = dateRange.getEndDate();

            if (startDate != null && endDate != null) {
                return cb.and(
                    cb.greaterThanOrEqualTo(
                            root.get("createdAt"),
                            startDate.atStartOfDay()
                    ),
                    cb.lessThan(
                            root.get("createdAt"),
                            endDate.plusDays(1).atStartOfDay()
                    )
                );
            }

            if (startDate != null) {
                return cb.greaterThanOrEqualTo(
                    root.get("createdAt"),
                    startDate.atStartOfDay()
                );
            }

            if (endDate != null) {
                return cb.lessThan(
                    root.get("createdAt"),
                    endDate.plusDays(1).atStartOfDay()
                );
            }

            return cb.conjunction();
        };
    }

    private static Specification<ActivityLog> hasKeyword(String keyword) {
        return (root, query, cb) -> {
            if (!StringUtils.hasText(keyword)) {
                return cb.conjunction();
            }

            String pattern = "%"
                + keyword.trim().toLowerCase(Locale.ROOT)
                + "%";

            return cb.or(
                cb.like(cb.lower(root.get("action")), pattern),
                cb.like(cb.lower(root.get("description")), pattern),
                cb.like(cb.lower(root.get("metadata")), pattern),
                cb.like(
                    cb.lower(
                        root.join("device", JoinType.LEFT)
                            .get("name")
                    ),
                    pattern
                ),
                cb.like(
                    cb.lower(
                        root.join("device", JoinType.LEFT)
                            .get("deviceCode")
                    ),
                    pattern
                ),
                cb.like(
                    cb.lower(
                        root.join("user", JoinType.LEFT)
                            .get("username")
                    ),
                    pattern
                ),
                cb.like(
                    cb.lower(
                        root.join("user", JoinType.LEFT)
                            .get("fullName")
                    ),
                    pattern
                )
            );
        };
    }
}
