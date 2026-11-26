package ch.admin.bazg.prezius.validation.application.ports.in.usecase;

import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;
import ch.admin.bazg.prezius.validation.domain.valueobject.ComplaintDetails;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.util.UUID;

@Validated
public interface UpdateComplaintUseCase {

    ComplaintDetails process(@Valid @NotNull Input input);

    record Input(
            @NotNull UUID complaintId,
            @NotNull AuthorizationInfo authorizationInfo,
            @NotNull boolean immediateCompliance,
            @Min(0)int contestedBatchCount,
            @Min(0) int contestedPieceCount,
            @NotEmpty String description,
            @Max(value = 20, message = "The value must be less than or equal to 20")
            @PositiveOrZero BigDecimal complaintControlFeeHours
    ) {}
}
