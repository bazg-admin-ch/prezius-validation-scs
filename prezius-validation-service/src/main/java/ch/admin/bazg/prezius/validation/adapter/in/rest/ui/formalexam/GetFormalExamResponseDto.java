package ch.admin.bazg.prezius.validation.adapter.in.rest.ui.formalexam;

import ch.admin.bazg.prezius.validation.domain.ExamStatus;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.UUID;

@Builder
record GetFormalExamResponseDto(
        UUID id,
        String orderBusinessId,
        UUID orderId,
        UUID positionId,
        int positionNumber,
        ExamStatus status,
        String responsibilityMark,
        int examCount,
        String comments,
        LocalDateTime creationDate,
        Integer positionPieceCount
) {
}
