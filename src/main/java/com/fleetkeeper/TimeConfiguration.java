package com.fleetkeeper;

import java.time.Clock;
import java.time.ZoneId;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TimeConfiguration {

    // "Today" is the day in Bulgaria, even when the server runs in UTC.
    private static final ZoneId COMPANY_ZONE = ZoneId.of("Europe/Sofia");

    @Bean
    Clock clock() {
        return Clock.system(COMPANY_ZONE);
    }
}
