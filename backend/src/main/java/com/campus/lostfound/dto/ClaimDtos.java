package com.campus.lostfound.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public final class ClaimDtos {
    private ClaimDtos() {
    }

    public record ClaimRequest(
            @NotBlank String itemType,
            @NotNull Long itemId,
            @Size(max = 500) String proof) {
    }

    public record ClaimVO(Long id, String itemType, Long itemId, Long applicantId, String proof,
                          String status, Long reviewerId, LocalDateTime createdAt, LocalDateTime updatedAt) {
    }

    public record ReviewRequest(boolean approve) {
    }
}
