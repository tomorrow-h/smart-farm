package com.api.smartfarm.entities;

import com.api.smartfarm.enums.CommandType;
import com.api.smartfarm.enums.DeviceDirection;
import com.api.smartfarm.enums.Parameter;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "device_feeds", uniqueConstraints =
        @UniqueConstraint(columnNames = {"adafruit_group_key", "adafruit_feed_key"}))
@Getter
@Setter
public class DeviceFeed extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "device_id", nullable = false)
    private Device device;

    @Column(name = "adafruit_group_key", nullable = false, length = 100)
    private String adafruitGroupKey;

    @Column(name = "adafruit_feed_key", nullable = false, length = 100)
    private String adafruitFeedKey;

    @Enumerated(EnumType.STRING)
    @Column(length = 50)
    private Parameter parameter;

    @Enumerated(EnumType.STRING)
    @Column(name = "command_type", length = 50)
    private CommandType commandType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private DeviceDirection direction;
}
