package ch.admin.bazg.prezius.validation.application.ports.in.usecase;

import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;

import java.util.UUID;

@Validated
public interface DeletePositionContextWithEntitiesUseCase {

    void process(@NotNull UUID positionId, @NotNull String orderType);

}
