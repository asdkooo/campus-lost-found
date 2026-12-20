package com.campus.lostfound.controller;

import com.campus.lostfound.common.BizException;
import com.campus.lostfound.common.GlobalExceptionHandler;
import com.campus.lostfound.dto.AuthDtos.LoginResponse;
import com.campus.lostfound.dto.AuthDtos.MeVO;
import com.campus.lostfound.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AuthControllerTest {
    private AuthService service;
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        service = mock(AuthService.class);
        mvc = MockMvcBuilders.standaloneSetup(new AuthController(service))
                .setControllerAdvice(new GlobalExceptionHandler())
                .addInterceptors(TestAuth.asUser(1L))
                .build();
    }

    @Test
    void loginOk() throws Exception {
        when(service.login("student", "Student@123"))
                .thenReturn(new LoginResponse("tok", 1L, "student", List.of("student"), List.of("lost:view")));
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"student\",\"password\":\"Student@123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.token").value("tok"));
    }

    @Test
    void loginFailReturns401() throws Exception {
        when(service.login(anyString(), anyString()))
                .thenThrow(BizException.unauthorized("用户名或密码错误"));
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"student\",\"password\":\"bad123\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(401));
    }

    @Test
    void registerValidationFails() throws Exception {
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"\",\"password\":\"\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void meOk() throws Exception {
        when(service.me(1L)).thenReturn(new MeVO(1L, "student", "学生",
                List.of("student"), List.of("lost:view")));
        mvc.perform(get("/api/auth/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.username").value("student"))
                .andExpect(jsonPath("$.data.permissions[0]").value("lost:view"));
    }
}
