package com.peak.common.exception;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.*;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class GlobalExceptionHandlerTest {

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new TestController())
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("BusinessException은 ErrorMessage의 상태 코드와 메시지로 응답한다")
    void businessException() throws Exception {
        mockMvc.perform(get("/test/business"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value(409))
                .andExpect(jsonPath("$.message").value(ErrorMessage.SEAT_ALREADY_LOCKED.getMessage()));
    }

    @Test
    @DisplayName("X-User-Id 헤더 누락은 401")
    void missingUserIdHeader() throws Exception {
        mockMvc.perform(get("/test/user-header"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value(ErrorMessage.INVALID_USER_HEADER.getMessage()));
    }

    @Test
    @DisplayName("X-Active-Token 헤더 누락은 403")
    void missingActiveTokenHeader() throws Exception {
        mockMvc.perform(get("/test/token-header"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value(ErrorMessage.INVALID_ACTIVE_TOKEN.getMessage()));
    }

    @Test
    @DisplayName("그 외 헤더 누락은 400")
    void missingOtherHeader() throws Exception {
        mockMvc.perform(get("/test/other-header"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(ErrorMessage.INVALID_PARAMETER.getMessage()));
    }

    @Test
    @DisplayName("@Valid 검증 실패는 400과 검증 메시지")
    void validationFail() throws Exception {
        mockMvc.perform(post("/test/valid")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("이름은 필수입니다."));
    }

    @Test
    @DisplayName("지원하지 않는 HTTP 메서드는 405")
    void methodNotAllowed() throws Exception {
        mockMvc.perform(post("/test/business"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.code").value(405));
    }

    @Test
    @DisplayName("예상치 못한 예외는 500이고 내부 메시지를 노출하지 않는다")
    void unknownException() throws Exception {
        mockMvc.perform(get("/test/unknown"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.message").value(ErrorMessage.INTERNAL_SERVER_ERROR.getMessage()));
    }

    @Test
    @DisplayName("깨진 JSON 바디는 400 (핸들러 추가 전에는 500이라 실패함)")
    void malformedJson() throws Exception {
        mockMvc.perform(post("/test/valid")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{not-json"))
                .andExpect(status().isBadRequest());
    }

    @RestController
    @RequestMapping("/test")
    static class TestController {

        @GetMapping("/business")
        void business() {
            throw new BusinessException(ErrorMessage.SEAT_ALREADY_LOCKED);
        }

        @GetMapping("/unknown")
        void unknown() {
            throw new IllegalStateException("redis password=secret");
        }

        @GetMapping("/user-header")
        void userHeader(@RequestHeader("X-User-Id") String id) {
        }

        @GetMapping("/token-header")
        void tokenHeader(@RequestHeader("X-Active-Token") String token) {
        }

        @GetMapping("/other-header")
        void otherHeader(@RequestHeader("X-Other") String other) {
        }

        @PostMapping("/valid")
        void valid(@Valid @RequestBody Req req) {
        }

        record Req(@NotBlank(message = "이름은 필수입니다.") String name) {
        }
    }
}