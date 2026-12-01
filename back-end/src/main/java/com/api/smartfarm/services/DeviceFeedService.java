package com.api.smartfarm.services;

import com.api.smartfarm.dto.request.device.DeviceFeedRequest;
import com.api.smartfarm.dto.response.feed.FeedView;

import java.util.List;

public interface DeviceFeedService {
    List<FeedView> list(String deviceId);

    FeedView add(String deviceId, DeviceFeedRequest request);

    void delete(String deviceId, String feedId);
}