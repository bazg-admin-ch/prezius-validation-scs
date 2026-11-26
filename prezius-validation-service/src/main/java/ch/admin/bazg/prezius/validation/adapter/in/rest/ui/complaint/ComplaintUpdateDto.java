package ch.admin.bazg.prezius.validation.adapter.in.rest.ui.complaint;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

record ComplaintUpdateDto(
    @JsonProperty("immediateCompliance")
    @NotNull
    boolean immediateCompliance,
    @JsonProperty("contestedBatchCount")
    @Min(0)
    int contestedBatchCount,
    @JsonProperty("contestedPieceCount")
    @Min(0)
    int contestedPieceCount,
    @JsonProperty("description")
    @NotEmpty
    String description,
    @JsonProperty("complaintControlFeeHours")
    @Max(value = 20, message = "The value must be less than or equal to 20")
    @PositiveOrZero
    BigDecimal complaintControlFeeHours
            ) {}
