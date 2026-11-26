package ch.admin.bazg.prezius.validation.application.implementation.order;

import ch.admin.bazg.prezius.validation.common.ITBase;
import ch.admin.bazg.prezius.validation.domain.exception.PositionContextNotFoundException;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@RequiredArgsConstructor(onConstructor = @__(@Autowired))
@Transactional
class GetOrderIdHandlerIT extends ITBase {

    private final GetOrderIdHandler handlerUnderTest;

    @Test
    void whenProcessContextExists_thenReturnOrderId() {
        final var orderBusinessId = "oid678";
        final var orderId = UUID.randomUUID();
        storageHelper.store(positionContextGenerator.generate(pc -> pc
                .orderBusinessId(orderBusinessId)
                .orderId(orderId)
        ));
        storageHelper.store(positionContextGenerator.generate(pc -> pc
                .orderBusinessId(orderBusinessId)
                .orderId(orderId)
        ));
        storageHelper.store(positionContextGenerator.generate(pc -> pc
                .orderBusinessId("otherId")
                .orderId(UUID.randomUUID())
        ));

        final var result = handlerUnderTest.getByOrderBusinessId(orderBusinessId);

        assertThat(result).isEqualTo(orderId);
    }

    @Test
    void whenNoProcessContextExists_thenThrowException() {
        storageHelper.store(positionContextGenerator.generate(pc -> pc
                .orderBusinessId("otherId")
                .orderId(UUID.randomUUID())
        ));

        assertThrows(PositionContextNotFoundException.class, () -> handlerUnderTest.getByOrderBusinessId("requestedId"));
    }

}