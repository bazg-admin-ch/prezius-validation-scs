package ch.admin.bazg.prezius.validation.adapter.in.rest.ui.materialexam;

import ch.admin.bazg.prezius.validation.domain.ExamStatus;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Builder;

@Builder
record MaterialExamUpdateDto(
        @NotNull ExamStatus status,
        @Max(value = 99, message = "The value must be less than or equal to 99") @PositiveOrZero int screeningTestCount,
        boolean destructiveAnalysisRequired,
        boolean certificateRequiredByEmployee,
        String comments
) {
}
