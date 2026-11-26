package ch.admin.bazg.prezius.validation.adapter.in.rest.ui.materialexam;

import ch.admin.bazg.prezius.validation.domain.ExamStatus;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.UUID;

@Builder
record GetMaterialExamResponseDto(
        UUID id,
        String orderBusinessId,
        UUID orderId,
        UUID positionId,
        int positionNumber,
        ExamStatus status,
        int screeningTestCount,
        boolean destructiveAnalysisRequired,
        int recommendedScreeningTestCount,
        int recommendedAnalysisCount,
        boolean certificateRequiredByEmployee,
        boolean certificateRequiredBySystem,
        String comments,
        LocalDateTime creationDate,
        boolean hasReferencedAnalysisOrder
) {}
