package ch.admin.bazg.prezius.validation.adapter.in.rest.ui.validation;

import ch.admin.bazg.prezius.validation.domain.ExamStatus;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Builder;

@Builder
record ValidationUpdateDto(
        @NotNull ExamStatus status,
        @Max(value = 50, message = "The value must be less than or equal to 50") @PositiveOrZero int controlSampleCount,
        String comments
) {
}
