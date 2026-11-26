package ch.admin.bazg.prezius.validation.adapter.in.kafka;

import ch.admin.bazg.prezius.validation.application.ports.in.usecase.DeletePositionContextWithEntitiesUseCase;
import ch.admin.bazg.prezius.validation.generators.event.PreziusBatchCancelledEventGenerator;
import ch.admin.bit.jeap.messaging.avro.security.AvroClassSecurity;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class PreziusBatchCancelledEventAdapterTest {

    @BeforeAll
    static void installAvroClassWhitelist() {
        AvroClassSecurity.installDefaultIfMissing();
    }

    @Mock
    private DeletePositionContextWithEntitiesUseCase deletePositionContextWithEntitiesUseCase;
    @InjectMocks
    private PreziusBatchCancelledEventAdapter adapterUnderTest;

    private final PreziusBatchCancelledEventGenerator eventGenerator = new PreziusBatchCancelledEventGenerator();

    @Test
    void process_validEventReceived_thenCallUseCase() {
        final var positionId = UUID.randomUUID();
        final var orderType = "myType";
        final var event = eventGenerator.generate();
        event.getReferences().getBatchReference().setBatchId(positionId.toString());
        event.getReferences().getOrderRef().setType(orderType);

        adapterUnderTest.process(event);

        verify(deletePositionContextWithEntitiesUseCase).process(positionId, orderType);
    }

}