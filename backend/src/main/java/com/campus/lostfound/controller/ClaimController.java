package com.campus.lostfound.controller;

import com.campus.lostfound.common.ApiResult;
import com.campus.lostfound.common.PageResult;
import com.campus.lostfound.dto.ClaimDtos.ClaimRequest;
import com.campus.lostfound.dto.ClaimDtos.ClaimVO;
import com.campus.lostfound.dto.ClaimDtos.ReviewRequest;
import com.campus.lostfound.security.AuthContext;
import com.campus.lostfound.security.RequirePermission;
import com.campus.lostfound.service.ClaimService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/claims")
public class ClaimController {
    private final ClaimService service;

    public ClaimController(ClaimService service) {
        this.service = service;
    }

    @PostMapping
    @RequirePermission("claim:create")
    public ApiResult<Long> create(@Valid @RequestBody ClaimRequest req) {
        return ApiResult.ok(service.create(AuthContext.userId(), req.itemType(), req.itemId(), req.proof()));
    }

    @GetMapping
    @RequirePermission("claim:view")
    public ApiResult<PageResult<ClaimVO>> page(@RequestParam(required = false) String status,
                                               @RequestParam(defaultValue = "1") int page,
                                               @RequestParam(defaultValue = "10") int size) {
        return ApiResult.ok(service.page(AuthContext.userId(), status, page, size));
    }

    @GetMapping("/{id}")
    @RequirePermission("claim:view")
    public ApiResult<ClaimVO> get(@PathVariable Long id) {
        return ApiResult.ok(service.get(id, AuthContext.userId()));
    }

    @DeleteMapping("/{id}")
    @RequirePermission("claim:create")
    public ApiResult<Void> delete(@PathVariable Long id) {
        service.delete(id, AuthContext.userId());
        return ApiResult.ok(null);
    }

    @PutMapping("/{id}/review")
    @RequirePermission("claim:review")
    public ApiResult<Void> review(@PathVariable Long id, @RequestBody ReviewRequest req) {
        service.review(id, AuthContext.userId(), req.approve());
        return ApiResult.ok(null);
    }
}
