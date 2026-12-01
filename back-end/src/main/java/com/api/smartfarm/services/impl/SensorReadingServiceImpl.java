package com.api.smartfarm.services.impl;

import com.api.smartfarm.dto.request.sensor.SensorReadingFilterRequest;
import com.api.smartfarm.dto.request.sensor.SensorReadingRequest;
import com.api.smartfarm.dto.request.shared.PaginationRequest;
import com.api.smartfarm.dto.request.shared.SearchRequest;
import com.api.smartfarm.dto.request.shared.SortRequest;
import com.api.smartfarm.dto.response.sensor.SensorReadingResponse;
import com.api.smartfarm.entities.Device;
import com.api.smartfarm.entities.SensorReading;
import com.api.smartfarm.enums.ErrorCode;
import com.api.smartfarm.enums.Parameter;
import com.api.smartfarm.enums.SortDirection;
import com.api.smartfarm.events.SensorReadingCreatedEvent;
import com.api.smartfarm.exceptions.AppException;
import com.api.smartfarm.repositories.DeviceRepository;
import com.api.smartfarm.repositories.SensorReadingRepository;
import com.api.smartfarm.services.SensorReadingService;
import com.api.smartfarm.specifications.SensorReadingSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SensorReadingServiceImpl
        implements SensorReadingService {

    private final SensorReadingRepository sensorReadingRepository;
    private final DeviceRepository deviceRepository;
    private final ApplicationEventPublisher eventPublisher;

    private static final Map<String, String> SORT_FIELDS = Map.of(
            "recordedAt", "recordedAt",
            "value", "value",
            "parameter", "parameter"
    );

    @Override
    @Transactional
    public SensorReadingResponse create(SensorReadingRequest sensorReadingRequest) {

        Device device = deviceRepository.getReferenceById(sensorReadingRequest.getDeviceId());

        Parameter parameter = Parameter.fromValue(sensorReadingRequest.getParameter());

        SensorReading sensorReading = SensorReading.builder()
                .device(device)
                .parameter(parameter)
                .value(sensorReadingRequest.getValue())
                .recordedAt(LocalDateTime.now())
                .build();

        SensorReading saved =
                sensorReadingRepository.save(sensorReading);

        eventPublisher.publishEvent(
                new SensorReadingCreatedEvent(
                        saved.getId(),
                        saved.getDevice().getId(),
                        saved.getDevice().getGarden().getId(),
                        saved.getParameter(),
                        saved.getValue(),
                        saved.getParameter().getUnit(),
                        saved.getRecordedAt()
                )
        );

        return SensorReadingResponse.builder()
                .id(saved.getId())
                .deviceId(device.getId())
                .deviceName(device.getName())
                .gardenId(device.getGarden().getId())
                .gardenName(device.getGarden().getName())
                .parameter(saved.getParameter().getValue())
                .value(saved.getValue())
                .unit(saved.getParameter().getUnit())
                .recordedAt(saved.getRecordedAt())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SensorReadingResponse> search(
            SearchRequest<SensorReadingFilterRequest> request
    ) {
        if (request == null || request.getPagination() == null) {
            throw new AppException(
                    ErrorCode.PAGINATION_REQUIRED
            );
        }

        Pageable pageable = buildPageable(request);

        return sensorReadingRepository.findAll(
                SensorReadingSpecification.filter(
                        request.getFilter(),
                        request.getSearchedBy()
                ),
                pageable
        ).map(this::toResponse);
    }

    private Pageable buildPageable(
            SearchRequest<SensorReadingFilterRequest> request
    ) {
        PaginationRequest pagination = request.getPagination();

        if (pagination.getPage() < 0) {
            throw new AppException(
                    ErrorCode.INVALID_PAGE
            );
        }

        if (pagination.getPageSize() < 1
                || pagination.getPageSize() > 100) {
            throw new AppException(
                    ErrorCode.PAGE_MUST_IN_RANGE
            );
        }

        List<SortRequest> sortedBy = request.getSortedBy();

        if (sortedBy == null || sortedBy.isEmpty()) {
            return PageRequest.of(
                    pagination.getPage(),
                    pagination.getPageSize(),
                    Sort.by(
                            Sort.Direction.DESC,
                            "recordedAt"
                    )
            );
        }

        List<Sort.Order> orders = sortedBy.stream()
                .map(sort -> {
                    String field = SORT_FIELDS.get(sort.getField());

                    if (field == null) {
                        throw new AppException(
                                ErrorCode.UNSUPPORTED_SORT_FIELD, sort.getField()
                        );
                    }

                    Sort.Direction direction =
                            sort.getSort() == SortDirection.ASC
                                    ? Sort.Direction.ASC
                                    : Sort.Direction.DESC;

                    return new Sort.Order(direction, field);
                })
                .toList();

        return PageRequest.of(
                pagination.getPage(),
                pagination.getPageSize(),
                Sort.by(orders)
        );
    }

    private SensorReadingResponse toResponse(
            SensorReading reading
    ) {
        Device device = reading.getDevice();

        return SensorReadingResponse.builder()
                .id(reading.getId())
                .deviceId(device.getId())
                .deviceName(device.getName())
                .gardenId(device.getGarden().getId())
                .gardenName(device.getGarden().getName())
                .parameter(reading.getParameter().getValue())
                .value(reading.getValue())
                .unit(reading.getParameter().getUnit())
                .recordedAt(reading.getRecordedAt())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<SensorReadingResponse> getLatestReadings() {
        return sensorReadingRepository.findLatestReadings()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<SensorReadingResponse> getLatestReadingsByGarden(
            String gardenId
    ) {
        return sensorReadingRepository
                .findLatestReadingsByGardenId(gardenId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<SensorReadingResponse> getChartData(
            String deviceId,
            Parameter parameter,
            LocalDateTime startDate,
            LocalDateTime endDate
    ) {
        if (startDate.isAfter(endDate)) {
            throw new AppException(
                    ErrorCode.INVALID_DATE
            );
        }

        return sensorReadingRepository.findChartData(
                        deviceId,
                        parameter,
                        startDate,
                        endDate
                )
                .stream()
                .map(reading -> {
                    Device device = reading.getDevice();

                    return SensorReadingResponse.builder()
                            .id(reading.getId())
                            .deviceId(device.getId())
                            .deviceName(device.getName())
                            .gardenId(device.getGarden().getId())
                            .gardenName(device.getGarden().getName())
                            .parameter(reading.getParameter().getValue())
                            .value(reading.getValue())
                            .recordedAt(reading.getRecordedAt())
                            .build();
                })
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public SensorReadingResponse getLatestByDevice(String deviceId) {
        SensorReading reading = sensorReadingRepository
                .findFirstByDevice_IdOrderByRecordedAtDesc(deviceId)
                .orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND));

        Device device = reading.getDevice();

        return SensorReadingResponse.builder()
                .id(reading.getId())
                .deviceId(device.getId())
                .deviceName(device.getName())
                .gardenId(device.getGarden().getId())
                .gardenName(device.getGarden().getName())
                .parameter(reading.getParameter().name())
                .value(reading.getValue())
                .unit(reading.getParameter().getUnit())
                .recordedAt(reading.getRecordedAt())
                .build();
    }
}
