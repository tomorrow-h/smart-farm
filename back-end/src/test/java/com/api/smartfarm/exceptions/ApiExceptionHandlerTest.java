package com.api.smartfarm.exceptions;

import com.api.smartfarm.enums.ErrorCode;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ApiExceptionHandlerTest {
    @RestController
    static class ProbeController {
        @GetMapping("/invalid-login")
        void invalidLogin() { throw new AppException(ErrorCode.INVALID_CREDENTIALS); }
        @GetMapping("/conflict")
        void conflict() { throw new AppException(ErrorCode.RESOURCE_ALREADY_EXISTS, "Username"); }
    }
    @Test void invalidCredentialsReturn401AndReadableJsonInsteadOf500() throws Exception {
        var mvc = MockMvcBuilders.standaloneSetup(new ProbeController()).setControllerAdvice(new ApiExceptionHandler()).build();
        mvc.perform(get("/invalid-login"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(401))
                .andExpect(jsonPath("$.message").value("Email or password is incorrect"));
    }
    @Test void businessConflictPreservesStatusAndFormattedMessage() throws Exception {
        var mvc = MockMvcBuilders.standaloneSetup(new ProbeController()).setControllerAdvice(new ApiExceptionHandler()).build();
        mvc.perform(get("/conflict"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Username already exists"));
    }
}
