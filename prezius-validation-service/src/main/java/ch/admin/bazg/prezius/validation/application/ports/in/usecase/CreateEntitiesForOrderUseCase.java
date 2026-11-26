package ch.admin.bazg.prezius.validation.application.ports.in.usecase;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;

import java.util.UUID;

@Validated
public interface CreateEntitiesForOrderUseCase {

    void process(@NotNull @Valid Input input);

    record Input(
            @NotNull UUID orderId,
            @NotNull String orderType
    ) {}

}
