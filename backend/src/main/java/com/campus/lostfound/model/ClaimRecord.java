package com.campus.lostfound.model;

import java.time.LocalDateTime;

public record ClaimRecord(Long id, String itemType, Long itemId, Long applicantId, String proof,
                          String status, Long reviewerId, LocalDateTime createdAt, LocalDateTime updatedAt) {
}
