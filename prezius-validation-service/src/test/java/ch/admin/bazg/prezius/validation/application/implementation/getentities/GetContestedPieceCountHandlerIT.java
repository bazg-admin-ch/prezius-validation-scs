package ch.admin.bazg.prezius.validation.application.implementation.getentities;

import ch.admin.bazg.prezius.validation.common.ITBase;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@RequiredArgsConstructor(onConstructor = @__(@Autowired))
class GetContestedPieceCountHandlerIT extends ITBase {

    private final GetContestedPieceCountHandler handlerUnderTest;

    @Test
    void whenComplaintsExist_thenReturnSummedContestedPieceCount() {
        final var orderId1 = UUID.randomUUID();
        final var orderId2 = UUID.randomUUID();
        storageHelper.store(positionContextGenerator.generate(pc -> pc
                .orderId(orderId1)
                .complaint(complaintGenerator.generate(c -> c.contestedPieceCount(2)))));
        storageHelper.store(positionContextGenerator.generate(pc -> pc
                .orderId(orderId1)
                .complaint(complaintGenerator.generate(c -> c.contestedPieceCount(3)))));
        storageHelper.store(positionContextGenerator.generate(pc -> pc
                .orderId(orderId1)
                .complaint(complaintGenerator.generate(c -> c.contestedPieceCount(null)))));
        storageHelper.store(positionContextGenerator.generate(pc -> pc
                .orderId(orderId1)
                .complaint(complaintGenerator.generate(c -> c.contestedPieceCount(13).immediateCompliance(true)))));
        storageHelper.store(positionContextGenerator.generate(pc -> pc
                .orderId(orderId2)
                .complaint(complaintGenerator.generate(c -> c.contestedPieceCount(6)))));
        storageHelper.store(positionContextGenerator.generate(pc -> pc
                .orderId(UUID.randomUUID())
                .complaint(complaintGenerator.generate(c -> c.contestedPieceCount(7)))));

        final var result = handlerUnderTest.get(List.of(orderId1, orderId2));

        assertThat(result).isEqualTo(11);
    }

    @Test
    void whenNoComplaintsExist_thenReturnZero() {
        final var result = handlerUnderTest.get(List.of(UUID.randomUUID()));

        assertThat(result).isZero();
    }

}