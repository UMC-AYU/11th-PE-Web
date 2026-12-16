package org.umc.umc11thspring5week.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "app.cors.allowed-origins=https://movie.example.test,http://localhost:5173")
@AutoConfigureMockMvc
class CorsApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("허용한 프론트의 Authorization 사전 요청은 토큰 없이 통과한다")
    void allowedFrontendPreflightAcceptsAuthorizationWithoutToken() throws Exception {
        mockMvc.perform(options("/ratings")
                        .header(HttpHeaders.ORIGIN, "https://movie.example.test")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "POST")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS, "authorization,content-type"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "https://movie.example.test"))
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_HEADERS, "authorization, content-type"));
    }

    @Test
    @DisplayName("허용한 Origin에서도 실제 인증 요청은 401이며 브라우저가 오류 응답을 읽을 수 있다")
    void allowedOriginCanRead401ButDoesNotBypassAuthentication() throws Exception {
        mockMvc.perform(get("/members/me").header(HttpHeaders.ORIGIN, "http://localhost:5173"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "http://localhost:5173"))
                .andExpect(jsonPath("$.code").value("AUTH401_2"));
    }

    @Test
    @DisplayName("허용하지 않은 Origin의 사전 요청은 403이며 허용 Origin 헤더가 없다")
    void unlistedOriginPreflightReturns403WithoutAllowOrigin() throws Exception {
        mockMvc.perform(options("/ratings")
                        .header(HttpHeaders.ORIGIN, "https://unlisted.example.test")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "POST"))
                .andExpect(status().isForbidden())
                .andExpect(header().doesNotExist(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN));
    }
}
