package com.campus.lostfound.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public final class ItemDtos {
    private ItemDtos() {
    }

    public record ItemRequest(
            @NotBlank @Size(max = 50) String name,
            @Size(max = 20) String category,
            @Size(max = 100) String place,
            LocalDateTime eventTime,
            @Size(max = 500) String description,
            @Size(max = 200) String image) {
    }

    public record LostItemVO(Long id, Long publisherId, String name, String category, String place,
                             LocalDateTime eventTime, String description, String image, String status,
                             LocalDateTime createdAt, LocalDateTime updatedAt) {
    }

    public record FoundItemVO(Long id, Long publisherId, String name, String category, String place,
                              LocalDateTime eventTime, String description, String image, String status,
                              LocalDateTime createdAt, LocalDateTime updatedAt) {
    }

    public record ReviewRequest(boolean approve) {
    }
}
