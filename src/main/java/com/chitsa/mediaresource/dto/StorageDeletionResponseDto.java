package com.chitsa.mediaresource.dto;

import lombok.Builder;

import java.time.Instant;
import java.util.UUID;

@Builder
public record StorageDeletionResponseDto(
        UUID id,
        String context,
        String objectKey,
        int attempts,
        Instant createTime) {
}
