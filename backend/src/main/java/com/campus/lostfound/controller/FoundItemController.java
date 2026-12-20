package com.campus.lostfound.controller;

import com.campus.lostfound.common.ApiResult;
import com.campus.lostfound.common.PageResult;
import com.campus.lostfound.dto.ItemDtos.ItemRequest;
import com.campus.lostfound.dto.ItemDtos.FoundItemVO;
import com.campus.lostfound.dto.ItemDtos.ReviewRequest;
import com.campus.lostfound.security.AuthContext;
import com.campus.lostfound.security.RequirePermission;
import com.campus.lostfound.service.FoundItemService;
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
@RequestMapping("/api/found")
public class FoundItemController {
    private final FoundItemService service;

    public FoundItemController(FoundItemService service) {
        this.service = service;
    }

    @PostMapping
    @RequirePermission("found:create")
    public ApiResult<Long> create(@Valid @RequestBody ItemRequest req) {
        return ApiResult.ok(service.create(AuthContext.userId(), req));
    }

    @GetMapping
    @RequirePermission("found:view")
    public ApiResult<PageResult<FoundItemVO>> page(@RequestParam(required = false) String status,
                                                  @RequestParam(required = false) String keyword,
                                                  @RequestParam(defaultValue = "1") int page,
                                                  @RequestParam(defaultValue = "10") int size) {
        return ApiResult.ok(service.page(status, keyword, page, size));
    }

    @GetMapping("/{id}")
    @RequirePermission("found:view")
    public ApiResult<FoundItemVO> get(@PathVariable Long id) {
        return ApiResult.ok(service.get(id));
    }

    @PutMapping("/{id}")
    @RequirePermission("found:update")
    public ApiResult<Void> update(@PathVariable Long id, @Valid @RequestBody ItemRequest req) {
        service.update(id, AuthContext.userId(), req);
        return ApiResult.ok(null);
    }

    @DeleteMapping("/{id}")
    @RequirePermission("found:delete")
    public ApiResult<Void> delete(@PathVariable Long id) {
        service.delete(id, AuthContext.userId());
        return ApiResult.ok(null);
    }

    @PutMapping("/{id}/review")
    @RequirePermission("found:review")
    public ApiResult<Void> review(@PathVariable Long id, @RequestBody ReviewRequest req) {
        service.review(id, req.approve());
        return ApiResult.ok(null);
    }

    @PutMapping("/{id}/return")
    @RequirePermission("item:return")
    public ApiResult<Void> markReturned(@PathVariable Long id) {
        service.markReturned(id);
        return ApiResult.ok(null);
    }
}
