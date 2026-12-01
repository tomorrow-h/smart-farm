package com.api.smartfarm.services.impl;

import com.api.smartfarm.dto.request.device.DeviceFeedRequest;
import com.api.smartfarm.dto.response.feed.FeedView;
import com.api.smartfarm.entities.Device;
import com.api.smartfarm.entities.DeviceFeed;
import com.api.smartfarm.enums.CommandType;
import com.api.smartfarm.enums.DeviceType;
import com.api.smartfarm.enums.ErrorCode;
import com.api.smartfarm.enums.Parameter;
import com.api.smartfarm.exceptions.AppException;
import com.api.smartfarm.repositories.DeviceFeedRepository;
import com.api.smartfarm.repositories.DeviceRepository;
import com.api.smartfarm.services.DeviceFeedService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Transactional
public class DeviceFeedServiceImpl implements DeviceFeedService {

    private final DeviceFeedRepository feeds;
    private final DeviceRepository devices;

    @Override
    @Transactional(readOnly = true)
    public List<FeedView> list(String deviceId) {
        requireDevice(deviceId);

        return feeds.findByDeviceIdOrderByAdafruitFeedKeyAsc(deviceId)
                .stream()
                .map(FeedView::of)
                .toList();
    }

    @Override
    public FeedView add(String deviceId, DeviceFeedRequest request) {
        Device device = requireDevice(deviceId);

        validateFeedType(device.getDeviceType(), request);

        String group = normalizeKey(request.getGroupKey());
        String feedKey = normalizeKey(request.getFeedKey());

        Parameter parameter = request.getParameter();
        CommandType commandType = request.getCommandType();

        DeviceFeed existing = feeds
                .findByAdafruitGroupKeyAndAdafruitFeedKey(group, feedKey)
                .orElse(null);

        if (existing != null) {
            boolean sameMapping =
                    Objects.equals(existing.getDevice().getId(), deviceId)
                            && existing.getParameter() == parameter
                            && existing.getCommandType() == commandType
                            && existing.getDirection() == request.getDirection();

            if (sameMapping) {
                return FeedView.of(existing);
            }

            throw new AppException(
                    ErrorCode.RESOURCE_ALREADY_EXISTS,
                    "Device feed"
            );
        }

        DeviceFeed mapping = new DeviceFeed();
        mapping.setDevice(device);
        mapping.setAdafruitGroupKey(group);
        mapping.setAdafruitFeedKey(feedKey);
        mapping.setParameter(parameter);
        mapping.setCommandType(commandType);
        mapping.setDirection(request.getDirection());

        return FeedView.of(feeds.save(mapping));
    }

    @Override
    public void delete(String deviceId, String feedId) {
        DeviceFeed feed = feeds.findById(feedId)
                .orElseThrow(() -> new AppException(
                        ErrorCode.RESOURCE_NOT_FOUND,
                        "Device feed"
                ));

        if (!Objects.equals(feed.getDevice().getId(), deviceId)) {
            throw new AppException(
                    ErrorCode.RESOURCE_NOT_FOUND,
                    "Device feed"
            );
        }

        feeds.delete(feed);
    }

    private void validateFeedType(
            DeviceType deviceType,
            DeviceFeedRequest request
    ) {
        Parameter parameter = request.getParameter();
        CommandType commandType = request.getCommandType();

        if (deviceType == DeviceType.SENSOR) {
            if (parameter == null || commandType != null) {
                throw new AppException(
                        ErrorCode.INVALID_PARAMETER,
                        "Sensor feed requires parameter and must not have commandType"
                );
            }
            return;
        }

        if (deviceType == DeviceType.ACTUATOR) {
            if (commandType == null || parameter != null) {
                throw new AppException(
                        ErrorCode.INVALID_PARAMETER,
                        "Actuator feed requires commandType and must not have parameter"
                );
            }
            return;
        }

        throw new AppException(
                ErrorCode.INVALID_PARAMETER,
                "Unsupported device type"
        );
    }

    private String normalizeKey(String value) {
        if (value == null || value.isBlank()) {
            throw new AppException(ErrorCode.INIT_NULL_VALUE);
        }

        return value.trim().toLowerCase(Locale.ROOT);
    }

    private Device requireDevice(String id) {
        return devices.findById(id)
                .orElseThrow(() -> new AppException(
                        ErrorCode.RESOURCE_NOT_FOUND,
                        "Device"
                ));
    }
}