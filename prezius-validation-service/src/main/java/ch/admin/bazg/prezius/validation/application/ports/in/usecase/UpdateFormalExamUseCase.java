package ch.admin.bazg.prezius.validation.application.ports.in.usecase;

import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;
import ch.admin.bazg.prezius.validation.domain.ExamStatus;
import ch.admin.bazg.prezius.validation.domain.valueobject.FormalExamDetails;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Builder;
import org.springframework.validation.annotation.Validated;

import java.util.UUID;

@Validated
public interface UpdateFormalExamUseCase {

    FormalExamDetails process(@Valid Input input);

    @Builder
    record Input(
            @NotNull UUID formalExamId,
            @NotNull AuthorizationInfo authorizationInfo,
            @NotNull ExamStatus status,

            @NotNull
            @Max(value = 99999, message = "The value must be less than or equal to 99999")
            @PositiveOrZero int examCount,

            String comments
    ) {}
}
