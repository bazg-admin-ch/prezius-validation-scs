package ch.admin.bazg.prezius.validation.domain.valueobject;

import ch.admin.bazg.prezius.validation.domain.FormalExam;
import lombok.Builder;

@Builder
public record FormalExamDetails(
            FormalExam formalExam,
            int positionNumber,
            String responsibilityMark,
            int positionPieceCount
    ) {}
