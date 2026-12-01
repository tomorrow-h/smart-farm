package com.api.smartfarm.common.constants;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import com.api.smartfarm.entities.*;

import java.util.Map;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class Constant {

    // ====== ENTITY ======
    public static final Map<Class<?>, String> PREFIX_ENTITIES = Map.ofEntries(
            Map.entry(ActivityLog.class, "ACT"),
            Map.entry(DeviceLog.class, "DLG"),
            Map.entry(Alert.class, "ALT"),
            Map.entry(Role.class, "ROL"),
            Map.entry(Device.class, "DEV"),
            Map.entry(DeviceFeed.class, "DFD"),
            Map.entry(Garden.class, "GRD"),
            Map.entry(SensorReading.class, "SNR"),
            Map.entry(Threshold.class, "THR"),
            Map.entry(User.class, "USR"),
            Map.entry(RefreshToken.class, "RFT"),
            Map.entry(AutomationRule.class, "AUR"),
            Map.entry(DeviceSchedule.class, "SCH"),
            Map.entry(DeviceScheduleState.class, "SCS")
    );
    public static final String DATE_TIME_PATTERN = "yyyy-MM-dd HH:mm:ss";
    public static final String TIMEZONE_VIETNAM = "Asia/Ho_Chi_Minh";
}
