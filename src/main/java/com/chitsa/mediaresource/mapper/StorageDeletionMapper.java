package com.chitsa.mediaresource.mapper;

import com.chitsa.common.mapper.DtoMapper;
import com.chitsa.mediaresource.dto.StorageDeletionRequestDto;
import com.chitsa.mediaresource.dto.StorageDeletionResponseDto;
import com.chitsa.mediaresource.entity.StorageDeletion;
import com.chitsa.mediaresource.util.StorageDeletionConstant;
import org.springframework.stereotype.Component;

@Component
public class StorageDeletionMapper
        implements DtoMapper<StorageDeletion, StorageDeletionRequestDto, StorageDeletionResponseDto> {

    @Override
    public StorageDeletion convertDtoToEntity(StorageDeletionRequestDto dto) {
        var entity = new StorageDeletion();
        entity.setContext(dto.context());
        entity.setObjectKey(dto.objectKey());
        return entity;
    }

    @Override
    public StorageDeletionResponseDto convertEntityToResponseDto(StorageDeletion entity) {
        return StorageDeletionResponseDto.builder()
                .id(entity.getId())
                .context(entity.getContext())
                .objectKey(entity.getObjectKey())
                .attempts(entity.getAttempts())
                .createTime(entity.getCreateTime())
                .build();
    }

    /** Deletion rows are not edited after they are saved. */
    @Override
    public void updateEntityFromDto(StorageDeletionRequestDto dto, StorageDeletion entity) {
        throw new UnsupportedOperationException(StorageDeletionConstant.UPDATE_NOT_SUPPORTED);
    }
}
