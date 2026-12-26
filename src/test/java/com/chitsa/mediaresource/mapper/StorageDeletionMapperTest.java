package com.chitsa.mediaresource.mapper;

import com.chitsa.mediaresource.dto.StorageDeletionRequestDto;
import com.chitsa.mediaresource.entity.StorageDeletion;
import com.chitsa.mediaresource.util.StorageDeletionConstant;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class StorageDeletionMapperTest {

    private final StorageDeletionMapper mapper = new StorageDeletionMapper();

    @Test
    void createCopiesTheContextAndKey() {
        var entity = mapper.convertDtoToEntity(new StorageDeletionRequestDto("account-statements", "accounts/statement.pdf"));

        assertThat(entity.getContext()).isEqualTo("account-statements");
        assertThat(entity.getObjectKey()).isEqualTo("accounts/statement.pdf");
        assertThat(entity.getAttempts()).isZero();
        assertThat(entity.getCreateTime()).isNull();
    }

    @Test
    void mapsTheEntityToTheResponse() {
        var id = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");
        var created = Instant.parse("2026-01-01T00:00:00Z");
        var entity = new StorageDeletion();
        entity.setId(id);
        entity.setContext("account-statements");
        entity.setObjectKey("accounts/statement.pdf");
        entity.setAttempts(2);
        entity.setCreateTime(created);

        var response = mapper.convertEntityToResponseDto(entity);

        assertThat(response.id()).isEqualTo(id);
        assertThat(response.context()).isEqualTo("account-statements");
        assertThat(response.objectKey()).isEqualTo("accounts/statement.pdf");
        assertThat(response.attempts()).isEqualTo(2);
        assertThat(response.createTime()).isEqualTo(created);
    }

    @Test
    void updateIsRejected() {
        assertThatThrownBy(() -> mapper.updateEntityFromDto(
                new StorageDeletionRequestDto("account-statements", "accounts/statement.pdf"),
                new StorageDeletion()))
                .isInstanceOf(UnsupportedOperationException.class)
                .hasMessage(StorageDeletionConstant.UPDATE_NOT_SUPPORTED);
    }
}
