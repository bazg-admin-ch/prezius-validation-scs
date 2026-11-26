package ch.admin.bazg.prezius.validation.domain.valueobject;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class OrderTest {

    private final PositionGenerator positionGenerator = new PositionGenerator();
    private final OrderGenerator orderGenerator = new OrderGenerator();

    @Test
    void getPositionById_whenFound_thenReturnPosition() {
        final var position1 = positionGenerator.generate();
        final var position2 = positionGenerator.generate();
        final var order = orderGenerator.generate(o -> o.positions(List.of(position1, position2)));

        final var result = order.getPositionById(position2.id());

        assertThat(result)
                .isPresent()
                .contains(position2);
    }

    @Test
    void getPositionById_whenNotFound_thenReturnEmpty() {
        final var position1 = positionGenerator.generate();
        final var position2 = positionGenerator.generate();
        final var order = orderGenerator.generate(o -> o.positions(List.of(position1, position2)));

        final var result = order.getPositionById(UUID.randomUUID());

        assertThat(result)
                .isEmpty();
    }

}