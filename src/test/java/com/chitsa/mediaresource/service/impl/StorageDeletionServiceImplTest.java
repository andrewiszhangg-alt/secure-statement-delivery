package com.chitsa.mediaresource.service.impl;

import com.chitsa.mediaresource.dto.StorageDeletionRequestDto;
import com.chitsa.mediaresource.entity.StorageDeletion;
import com.chitsa.mediaresource.mapper.StorageDeletionMapper;
import com.chitsa.mediaresource.repository.StorageDeletionRepository;
import com.chitsa.mediaresource.util.StorageDeletionConstant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StorageDeletionServiceImplTest {

    @Mock
    private StorageDeletionRepository repository;

    private StorageDeletionServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new StorageDeletionServiceImpl(repository, new StorageDeletionMapper());
    }

    @Test
    void enqueueStoresANewRow() {
        when(repository.findByContextAndObjectKey("bucket", "key")).thenReturn(Optional.empty());

        service.enqueue(request());

        var saved = ArgumentCaptor.forClass(StorageDeletion.class);
        verify(repository).save(saved.capture());
        assertThat(saved.getValue().getAttempts()).isZero();
        assertThat(saved.getValue().getObjectKey()).isEqualTo("key");
        assertThat(saved.getValue().getCreateTime()).isNotNull();
    }

    @Test
    void enqueueSkipsARowThatAlreadyExists() {
        when(repository.findByContextAndObjectKey("bucket", "key")).thenReturn(Optional.of(new StorageDeletion()));

        service.enqueueInNewTransaction(request());

        verify(repository, never()).save(any());
    }

    @Test
    void recordAttemptStopsAtTheCap() {
        var row = new StorageDeletion();
        row.setAttempts(StorageDeletionConstant.MAX_ATTEMPTS - 1);
        when(repository.findByContextAndObjectKey("bucket", "key")).thenReturn(Optional.of(row));

        service.recordAttempt("bucket", "key");

        assertThat(row.getAttempts()).isEqualTo(StorageDeletionConstant.MAX_ATTEMPTS);
    }

    @Test
    void completeRemovesTheRow() {
        service.complete("bucket", "key");

        verify(repository).deleteByContextAndObjectKey("bucket", "key");
    }

    @Test
    void findDueMapsRowsStillUnderTheAttemptCap() {
        var row = new StorageDeletion();
        row.setId(UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa"));
        row.setContext("bucket");
        row.setObjectKey("key");
        row.setAttempts(1);
        row.setCreateTime(Instant.parse("2026-01-01T00:00:00Z"));
        when(repository.findByAttemptsLessThanOrderByCreateTimeAsc(
                eq(StorageDeletionConstant.MAX_ATTEMPTS), any()))
                .thenReturn(List.of(row));

        var due = service.findDue(20);

        assertThat(due).hasSize(1);
        assertThat(due.getFirst().context()).isEqualTo("bucket");
        assertThat(due.getFirst().objectKey()).isEqualTo("key");
        assertThat(due.getFirst().attempts()).isEqualTo(1);
    }

    private static StorageDeletionRequestDto request() {
        return new StorageDeletionRequestDto("bucket", "key");
    }
}
