package com.api.smartfarm.dto.response.feed;

import com.api.smartfarm.entities.DeviceFeed;
import com.api.smartfarm.enums.CommandType;
import com.api.smartfarm.enums.DeviceDirection;
import com.api.smartfarm.enums.Parameter;

public record FeedView(
        String id,
        String groupKey,
        String feedKey,
        Parameter parameter,
        CommandType commandType,
        DeviceDirection direction
) {
    public static FeedView of(DeviceFeed feed) {
        return new FeedView(
                feed.getId(),
                feed.getAdafruitGroupKey(),
                feed.getAdafruitFeedKey(),
                feed.getParameter(),
                feed.getCommandType(),
                feed.getDirection()
        );
    }
}