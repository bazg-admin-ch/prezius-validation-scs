package ch.admin.bazg.prezius.validation.adapter.in.rest.publicapi.materialexam;

import ch.admin.bazg.prezius.validation.domain.ExamStatus;
import lombok.Builder;

import java.util.UUID;

@Builder
record GetMaterialExamResponsePublicDto(
        UUID positionId,
        ExamStatus status,
        boolean certificateRequiredByEmployee) {
}
