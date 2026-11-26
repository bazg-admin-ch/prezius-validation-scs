package ch.admin.bazg.prezius.validation.domain.valueobject;

import ch.admin.bazg.prezius.validation.domain.MaterialExam;
import lombok.Builder;

@Builder
public record MaterialExamDetails(
        MaterialExam materialExam,
        int positionNumber,
        int recommendedScreeningTestCount,
        int recommendedAnalysisCount,
        Position.AnalysisOrderReference analysisOrderReference
) {
}
