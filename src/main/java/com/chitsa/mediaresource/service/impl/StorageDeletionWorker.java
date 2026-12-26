package com.chitsa.mediaresource.service.impl;

import com.chitsa.mediaresource.exception.ObjectStorageApiException;
import com.chitsa.mediaresource.service.StorageDeletionService;
import com.chitsa.mediaresource.strategy.ObjectStorageStrategy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Retries S3 deletes that were saved on {@code storage_deletions}. A missing object deletes cleanly. */
@Slf4j
@Component
@RequiredArgsConstructor
public class StorageDeletionWorker {

    private static final int BATCH = 20;

    private final StorageDeletionService storageDeletionService;
    private final ObjectStorageStrategy objectStorageStrategy;

    @Scheduled(
            fixedDelayString = "${app.storage.cleanup-delay-ms:3600000}",
            initialDelayString = "${app.storage.cleanup-delay-ms:3600000}")
    public void retry() {
        var due = storageDeletionService.findDue(BATCH);
        for (var row : due) {
            try {
                objectStorageStrategy.deleteObject(row.context(), row.objectKey());
                storageDeletionService.complete(row.context(), row.objectKey());
            } catch (ObjectStorageApiException ex) {
                log.warn("Storage deletion retry failed context={} objectKey={}: {}",
                        row.context(), row.objectKey(), ex.getMessage());
                storageDeletionService.recordAttempt(row.context(), row.objectKey());
            }
        }
    }
}
