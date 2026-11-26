package ch.admin.bazg.prezius.validation.adapter.in.rest.publicapi.validation;

import ch.admin.bazg.prezius.validation.domain.ExamStatus;
import lombok.Builder;

import java.util.UUID;

@Builder
record GetValidationResponsePublicDto(
        UUID positionId,
        ExamStatus status
) {
}
