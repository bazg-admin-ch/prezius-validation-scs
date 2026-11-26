package ch.admin.bazg.prezius.validation.application.ports.in.query;

import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;

import java.util.UUID;

@Validated
public interface GetOrderIdQuery {

    UUID getByOrderBusinessId(@NotNull String orderBusinessId);
}
