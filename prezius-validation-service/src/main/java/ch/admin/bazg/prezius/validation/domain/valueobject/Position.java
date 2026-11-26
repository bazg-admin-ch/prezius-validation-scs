package ch.admin.bazg.prezius.validation.domain.valueobject;

import lombok.Builder;

import java.util.UUID;

@Builder(toBuilder = true)
public record Position(
        UUID id,
        int number,
        String responsibilityMark,
        int batchCount,
        int pieceCount,
        boolean certificateRequiredBySystem,
        boolean certificateUploaded,
        AnalysisOrderReference analysisOrderReference) {

    public record AnalysisOrderReference(UUID orderId, String orderBusinessId) {}
}
