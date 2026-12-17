package com.campus.lostfound.controller;

import com.campus.lostfound.common.BizException;
import com.campus.lostfound.common.GlobalExceptionHandler;
import com.campus.lostfound.service.ClaimService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ClaimControllerTest {
    private ClaimService service;
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        service = mock(ClaimService.class);
        mvc = MockMvcBuilders.standaloneSetup(new ClaimController(service))
                .setControllerAdvice(new GlobalExceptionHandler())
                .addInterceptors(TestAuth.asUser(3L, "claim:create", "claim:view"))
                .build();
    }

    @Test
    void createOk() throws Exception {
        when(service.create(eq(3L), eq("LOST"), eq(1L), any())).thenReturn(7L);
        mvc.perform(post("/api/claims").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"itemType\":\"LOST\",\"itemId\":1,\"proof\":\"卡在里面\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(7));
    }

    @Test
    void getOthersClaimReturns403() throws Exception {
        when(service.get(9L, 3L)).thenThrow(BizException.forbidden("无权查看该认领单"));
        mvc.perform(get("/api/claims/9"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(403));
    }
}
