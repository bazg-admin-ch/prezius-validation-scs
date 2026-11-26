package ch.admin.bazg.prezius.validation.adapter.out.kafka;

import ch.admin.bazg.prezius.PreziusValidationUpdatedEvent;
import ch.admin.bit.jeap.messaging.avro.AvroMessageBuilderException;
import ch.admin.bit.jeap.messaging.avro.security.AvroClassSecurity;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PreziusValidationUpdatedEventBuilderTest {

    @BeforeAll
    static void installAvroClassWhitelist() {
        AvroClassSecurity.installDefaultIfMissing();
    }

    private final UUID POSITION_ID = UUID.randomUUID();
    private final UUID ORDER_ID = UUID.randomUUID();
    private final String IDEMPOTENCE_ID = "idempotenceId";

    @Test
    void build() {
        final var orderBusinessId = "orderBusinessId";
        final PreziusValidationUpdatedEvent event = PreziusValidationUpdatedEventBuilder
                .create()
                .orderId(this.ORDER_ID)
                .orderBusinessId(orderBusinessId)
                .positionId(this.POSITION_ID)
                .idempotenceId(this.IDEMPOTENCE_ID)
                .build();

        assertThat(event.getIdentity().getIdempotenceId()).isEqualTo(this.IDEMPOTENCE_ID);
        assertThat(event.getReferences().getOrderRef().getOrderId()).isEqualTo(this.ORDER_ID.toString());
        assertThat(event.getReferences().getOrderRef().getOrderBusinessId()).isEqualTo(orderBusinessId);
        assertThat(event.getReferences().getOrderReference().getOrderId()).isEqualTo(orderBusinessId);
    }

    @Test
    void build_whenOrderIdIsNull_thenThrowAnException() {
        final PreziusValidationUpdatedEventBuilder preziusMaterialExamUpdatedEventBuilder = PreziusValidationUpdatedEventBuilder
                .create()
                .orderId(null)
                .positionId(this.POSITION_ID)
                .idempotenceId(this.IDEMPOTENCE_ID);
        assertThrows(AvroMessageBuilderException.class, preziusMaterialExamUpdatedEventBuilder::build);
    }

    @Test
    void build_whenPositionIdIsNull_thenThrowAnException() {
        final PreziusValidationUpdatedEventBuilder preziusMaterialExamUpdatedEventBuilder = PreziusValidationUpdatedEventBuilder
                .create()
                .orderId(this.ORDER_ID)
                .positionId(null)
                .idempotenceId(this.IDEMPOTENCE_ID);

        assertThrows(AvroMessageBuilderException.class, preziusMaterialExamUpdatedEventBuilder::build);
    }
}
