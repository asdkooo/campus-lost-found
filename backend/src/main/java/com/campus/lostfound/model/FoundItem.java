package com.campus.lostfound.model;

import java.time.LocalDateTime;

public record FoundItem(Long id, Long publisherId, String name, String category, String place,
                        LocalDateTime eventTime, String description, String image,
                        String status, LocalDateTime createdAt, LocalDateTime updatedAt) {
}
