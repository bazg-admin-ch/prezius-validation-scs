package ch.admin.bazg.prezius.validation.adapter.in.rest.ui.validation;

import ch.admin.bazg.prezius.validation.domain.ExamStatus;
import ch.admin.bazg.prezius.validation.domain.Validation;
import ch.admin.bazg.prezius.validation.domain.valueobject.RiskProfile;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.UUID;

@Builder
record GetValidationResponseDto(
        UUID id,
        String orderBusinessId,
        UUID orderId,
        UUID positionId,
        int positionNumber,
        ExamStatus status,
        int controlSampleCount,
        RiskProfile orderRiskProfile,
        String comments,
        LocalDateTime creationDate,
        boolean certificateRequired,
        boolean certificateUploaded,
        Validation.CertificateCheckStatus certificateCheckStatus,
        AnalysisOrderReferenceDto analysisOrderReference
) {
    record AnalysisOrderReferenceDto(UUID orderId, String orderBusinessId) {}
}
