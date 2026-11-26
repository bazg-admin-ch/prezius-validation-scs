package ch.admin.bazg.prezius.validation.adapter.in.rest.ui.complaint;

import ch.admin.bazg.prezius.validation.domain.ExamStatus;

import java.math.BigDecimal;
import java.util.UUID;

record GetComplaintUiResponseDto(
        UUID complaintId,
        UUID positionId,
        int positionNumber,
        ExamStatus formalExamStatus,
        ExamStatus materialExamStatus,
        ExamStatus validationStatus,
        Boolean immediateCompliance,
        int positionBatchCount,
        int positionPieceCount,
        Integer contestedBatchCount,
        Integer contestedPieceCount,
        String description,
        int documentCount,
        BigDecimal complaintControlFeeHours) {
}
