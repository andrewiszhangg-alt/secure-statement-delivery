package com.chitsa.mediaresource.service;

import com.chitsa.mediaresource.dto.StorageDeletionRequestDto;
import com.chitsa.mediaresource.dto.StorageDeletionResponseDto;

import java.util.List;

public interface StorageDeletionService {

    /** Records an S3 delete that still needs to finish. */
    void enqueue(StorageDeletionRequestDto requestDto);

    /** Records the delete in a new transaction, for a caller whose own transaction is ending. */
    void enqueueInNewTransaction(StorageDeletionRequestDto requestDto);

    /** Oldest rows that are still under the attempt cap. */
    List<StorageDeletionResponseDto> findDue(int limit);

    /** Drops the retry row after S3 accepts the delete. */
    void complete(String context, String objectKey);

    /** Counts a failed retry and logs when the row reaches the attempt cap. */
    void recordAttempt(String context, String objectKey);
}
