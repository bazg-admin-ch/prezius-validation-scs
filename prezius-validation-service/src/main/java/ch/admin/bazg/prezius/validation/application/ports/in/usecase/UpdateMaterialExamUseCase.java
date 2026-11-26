package ch.admin.bazg.prezius.validation.application.ports.in.usecase;

import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;
import ch.admin.bazg.prezius.validation.domain.ExamStatus;
import ch.admin.bazg.prezius.validation.domain.valueobject.MaterialExamDetails;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Builder;
import org.springframework.validation.annotation.Validated;

import java.util.UUID;

@Validated
public interface UpdateMaterialExamUseCase {

    MaterialExamDetails process(@Valid @NotNull UpdateMaterialExamUseCase.Input input);

    @Builder
    record Input(
            @NotNull UUID materialExamId,
            @NotNull AuthorizationInfo authorizationInfo,
            @NotNull ExamStatus status,
            @Max(value = 99, message = "The value must be less than or equal to 99") @PositiveOrZero int screeningTestCount,
            boolean destructiveAnalysisRequired,
            boolean certificateRequiredByEmployee,
            String comments
    ) {}
}
