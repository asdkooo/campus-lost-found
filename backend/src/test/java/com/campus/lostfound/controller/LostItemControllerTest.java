package com.campus.lostfound.controller;

import com.campus.lostfound.common.BizException;
import com.campus.lostfound.common.GlobalExceptionHandler;
import com.campus.lostfound.common.PageResult;
import com.campus.lostfound.dto.ItemDtos.LostItemVO;
import com.campus.lostfound.service.LostItemService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class LostItemControllerTest {
    private LostItemService service;
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        service = mock(LostItemService.class);
        mvc = MockMvcBuilders.standaloneSetup(new LostItemController(service))
                .setControllerAdvice(new GlobalExceptionHandler())
                .addInterceptors(TestAuth.asUser(3L, "lost:create", "lost:view"))
                .build();
    }

    @Test
    void createOk() throws Exception {
        when(service.create(eq(3L), any())).thenReturn(11L);
        mvc.perform(post("/api/lost").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"钱包\",\"category\":\"钱包\",\"place\":\"图书馆\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(11));
    }

    @Test
    void pageOk() throws Exception {
        LostItemVO vo = new LostItemVO(1L, 3L, "钱包", "钱包", "图书馆", null, "", null, "PUBLISHED", null, null);
        when(service.page(null, null, 1, 10)).thenReturn(new PageResult<>(1L, 1, 10, List.of(vo)));
        mvc.perform(get("/api/lost"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.records[0].name").value("钱包"));
    }

    @Test
    void reviewForbiddenReturns403() throws Exception {
        org.mockito.Mockito.doThrow(BizException.forbidden("无权限"))
                .when(service).review(1L, true);
        mvc.perform(put("/api/lost/1/review").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"approve\":true}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(403));
    }
}
