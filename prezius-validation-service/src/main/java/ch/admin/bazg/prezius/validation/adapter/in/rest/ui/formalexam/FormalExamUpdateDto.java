package ch.admin.bazg.prezius.validation.adapter.in.rest.ui.formalexam;

import ch.admin.bazg.prezius.validation.domain.ExamStatus;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Builder;

@Builder
record FormalExamUpdateDto(
        @NotNull ExamStatus status,
        @NotNull @Max(value = 99999, message = "The value must be less than or equal to 99999") @PositiveOrZero Integer examCount,
        String comments
) {
}
