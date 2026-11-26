package ch.admin.bazg.prezius.validation.domain.valueobject;

import ch.admin.bazg.prezius.validation.domain.Validation;
import lombok.Builder;

@Builder
public record ValidationDetails(
        Validation validation,
        int positionNumber,
        RiskProfile riskProfile,
        Position.AnalysisOrderReference analysisOrderReference
) {}
