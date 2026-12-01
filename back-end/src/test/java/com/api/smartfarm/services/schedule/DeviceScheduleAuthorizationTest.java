package com.api.smartfarm.services.schedule;

import com.api.smartfarm.controllers.DeviceScheduleController;
import com.api.smartfarm.dto.request.schedule.DeviceScheduleRequest;
import org.junit.jupiter.api.*;
import org.springframework.context.annotation.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import java.time.LocalTime;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DeviceScheduleAuthorizationTest {
    @Configuration @EnableMethodSecurity
    static class Config {
        @Bean DeviceScheduleService service() { return mock(DeviceScheduleService.class); }
        @Bean DeviceScheduleController controller(DeviceScheduleService service) { return new DeviceScheduleController(service); }
    }
    private AnnotationConfigApplicationContext context;
    private DeviceScheduleController controller;
    private DeviceScheduleService service;
    @BeforeEach void setup() {
        context = new AnnotationConfigApplicationContext(Config.class);
        controller = context.getBean(DeviceScheduleController.class);
        service = context.getBean(DeviceScheduleService.class);
    }
    @AfterEach void cleanup() { SecurityContextHolder.clearContext(); context.close(); }
    private void role(String role) {
        SecurityContextHolder.getContext().setAuthentication(UsernamePasswordAuthenticationToken.authenticated(
                "user", "", List.of(new SimpleGrantedAuthority("ROLE_" + role))));
    }
    private DeviceScheduleRequest request() {
        return new DeviceScheduleRequest("Morning", "d1", LocalTime.of(6, 0), LocalTime.of(6, 15), Set.of(1), true);
    }
    @Test void anonymousCannotReadSchedules() {
        assertThrows(AuthenticationCredentialsNotFoundException.class, () -> controller.list(null));
        verifyNoInteractions(service);
    }
    @Test void farmerCanReadButCannotCreateUpdateToggleOrDelete() {
        role("FARMER");
        controller.list(null); verify(service).list(null);
        assertThrows(AccessDeniedException.class, () -> controller.create(request()));
        assertThrows(AccessDeniedException.class, () -> controller.update("s1", request()));
        assertThrows(AccessDeniedException.class, () -> controller.status("s1", new DeviceScheduleController.StatusRequest(true)));
        assertThrows(AccessDeniedException.class, () -> controller.delete("s1"));
        verifyNoMoreInteractions(service);
    }
    @Test void adminAndIotMayManagePhysicalDeviceSchedules() {
        role("ADMIN"); var request = request();
        controller.create(request); verify(service).create(request);
        role("IOT"); controller.status("s1", new DeviceScheduleController.StatusRequest(false));
        verify(service).status("s1", false);
    }
}
