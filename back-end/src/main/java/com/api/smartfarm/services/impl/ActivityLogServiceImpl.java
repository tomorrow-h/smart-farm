package com.api.smartfarm.services.impl;

import com.api.smartfarm.dto.request.activitylog.ActivityLogFilterRequest;
import com.api.smartfarm.dto.request.shared.PaginationRequest;
import com.api.smartfarm.dto.request.shared.SearchRequest;
import com.api.smartfarm.dto.request.shared.SortRequest;
import com.api.smartfarm.dto.response.activitylog.ActivityLogResponse;
import com.api.smartfarm.entities.ActivityLog;
import com.api.smartfarm.entities.Device;
import com.api.smartfarm.enums.ActivityType;
import com.api.smartfarm.enums.SortDirection;
import com.api.smartfarm.events.SensorReadingCreatedEvent;
import com.api.smartfarm.mappers.ActivityLogMapper;
import com.api.smartfarm.repositories.ActivityLogRepository;
import com.api.smartfarm.repositories.DeviceRepository;
import com.api.smartfarm.services.ActivityLogService;
import com.api.smartfarm.specifications.ActivityLogSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ActivityLogServiceImpl implements ActivityLogService {
    private final ActivityLogRepository activityLogRepository;
    private final DeviceRepository deviceRepository;
    private final ActivityLogMapper activityLogMapper;

    @Override
    @Transactional
    public ActivityLog createSensorReadingLog(
            SensorReadingCreatedEvent event
    ) {

        Device device = deviceRepository.getReferenceById(
                event.deviceId()
        );

        ActivityLog activityLog = ActivityLog.builder()
                .user(null)
                .device(device)
                .activityType(ActivityType.DATA_RECEIVED)
                .action("RECEIVE_SENSOR_DATA")
                .description(
                        String.format(
                                "Received %s reading: %s %s",
                                event.parameter(),
                                event.value(),
                                event.unit()
                        )
                )
                .build();

        return activityLogRepository.save(activityLog);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ActivityLogResponse> search(
            SearchRequest<ActivityLogFilterRequest> request
    ) {

        Pageable pageable = buildPageable(request);

        Specification<ActivityLog> specification =
                ActivityLogSpecification.filter(
                        request.getFilter(),
                        request.getSearchedBy()
                );

        return activityLogRepository
                .findAll(specification, pageable)
                .map(activityLogMapper::toResponse);
    }

    private Pageable buildPageable(
            SearchRequest<ActivityLogFilterRequest> request
    ) {

        PaginationRequest pagination =
                request.getPagination();

        List<SortRequest> sortedBy =
                request.getSortedBy();

        if (sortedBy == null || sortedBy.isEmpty()) {

            return pagination.toPageable();
        }

        List<Sort.Order> orders = sortedBy.stream()
                .map(sort -> new Sort.Order(
                        convertDirection(sort.getSort()),
                        sort.getField()
                ))
                .toList();

        return PageRequest.of(
                pagination.getPage(),
                pagination.getPageSize(),
                Sort.by(orders)
        );
    }

    private Sort.Direction convertDirection(
            SortDirection direction
    ) {

        return direction == SortDirection.ASC
                ? Sort.Direction.ASC
                : Sort.Direction.DESC;
    }

}
