package com.chitsa.mediaresource.service.impl;

import com.chitsa.mediaresource.dto.StorageDeletionResponseDto;
import com.chitsa.mediaresource.exception.ObjectStorageApiException;
import com.chitsa.mediaresource.service.StorageDeletionService;
import com.chitsa.mediaresource.strategy.ObjectStorageStrategy;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StorageDeletionWorkerTest {

    @Mock
    private StorageDeletionService storageDeletionService;

    @Mock
    private ObjectStorageStrategy objectStorageStrategy;

    @InjectMocks
    private StorageDeletionWorker worker;

    @Test
    void retryDeletesTheObjectAndClearsTheRow() {
        when(storageDeletionService.findDue(any(Integer.class))).thenReturn(List.of(row()));

        worker.retry();

        verify(objectStorageStrategy).deleteObject("account-statements", "accounts/statement.pdf");
        verify(storageDeletionService).complete("account-statements", "accounts/statement.pdf");
    }

    @Test
    void retryRecordsAFailedDelete() {
        when(storageDeletionService.findDue(any(Integer.class))).thenReturn(List.of(row()));
        doThrow(new ObjectStorageApiException("down")).when(objectStorageStrategy)
                .deleteObject("account-statements", "accounts/statement.pdf");

        worker.retry();

        verify(storageDeletionService).recordAttempt("account-statements", "accounts/statement.pdf");
    }

    private static StorageDeletionResponseDto row() {
        return StorageDeletionResponseDto.builder()
                .id(UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa"))
                .context("account-statements")
                .objectKey("accounts/statement.pdf")
                .attempts(0)
                .createTime(Instant.parse("2026-01-01T00:00:00Z"))
                .build();
    }
}
