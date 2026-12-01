package com.api.smartfarm.config;

import com.api.smartfarm.common.constants.Constant;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import java.time.Clock;
import java.time.ZoneId;

@Configuration
@EnableScheduling
public class DeviceScheduleConfiguration {
    @Bean
    public Clock deviceScheduleClock() { return Clock.system(ZoneId.of(Constant.TIMEZONE_VIETNAM)); }
}
