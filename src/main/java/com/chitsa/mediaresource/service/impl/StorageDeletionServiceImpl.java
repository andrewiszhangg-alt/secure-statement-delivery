package com.chitsa.mediaresource.service.impl;

import com.chitsa.mediaresource.dto.StorageDeletionRequestDto;
import com.chitsa.mediaresource.dto.StorageDeletionResponseDto;
import com.chitsa.mediaresource.mapper.StorageDeletionMapper;
import com.chitsa.mediaresource.repository.StorageDeletionRepository;
import com.chitsa.mediaresource.service.StorageDeletionService;
import com.chitsa.mediaresource.util.StorageDeletionConstant;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

/** Records S3 deletes that still need to finish. The database row is the source of truth. */
@Slf4j
@Service
@RequiredArgsConstructor
public class StorageDeletionServiceImpl implements StorageDeletionService {

    private final StorageDeletionRepository repository;
    private final StorageDeletionMapper mapper;

    @Transactional
    @Override
    public void enqueue(StorageDeletionRequestDto requestDto) {
        saveIfMissing(requestDto);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    @Override
    public void enqueueInNewTransaction(StorageDeletionRequestDto requestDto) {
        saveIfMissing(requestDto);
    }

    @Transactional(readOnly = true)
    @Override
    public List<StorageDeletionResponseDto> findDue(int limit) {
        return repository.findByAttemptsLessThanOrderByCreateTimeAsc(
                        StorageDeletionConstant.MAX_ATTEMPTS, PageRequest.of(0, limit))
                .stream()
                .map(mapper::convertEntityToResponseDto)
                .toList();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    @Override
    public void complete(String context, String objectKey) {
        repository.deleteByContextAndObjectKey(context, objectKey);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    @Override
    public void recordAttempt(String context, String objectKey) {
        var row = repository.findByContextAndObjectKey(context, objectKey).orElse(null);
        if (row == null || row.getAttempts() >= StorageDeletionConstant.MAX_ATTEMPTS) {
            return;
        }
        row.setAttempts(row.getAttempts() + 1);
        if (row.getAttempts() >= StorageDeletionConstant.MAX_ATTEMPTS) {
            log.error("Storage deletion gave up context={} objectKey={} attempts={}",
                    context, objectKey, row.getAttempts());
        }
    }

    private void saveIfMissing(StorageDeletionRequestDto requestDto) {
        if (repository.findByContextAndObjectKey(requestDto.context(), requestDto.objectKey()).isPresent()) {
            return;
        }
        var row = mapper.convertDtoToEntity(requestDto);
        row.setAttempts(0);
        row.setCreateTime(Instant.now());
        repository.save(row);
    }
}
