package ch.admin.bazg.prezius.validation.adapter.in.kafka;

import ch.admin.bazg.prezius.validation.application.ports.in.usecase.CreateEntitiesForOrderUseCase;
import ch.admin.bazg.prezius.validation.generators.event.PreziusOrderMaterialReceivedEventGenerator;
import ch.admin.bit.jeap.messaging.avro.security.AvroClassSecurity;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PreziusOrderMaterialReceivedAdapterTest {

    @BeforeAll
    static void installAvroClassWhitelist() {
        AvroClassSecurity.installDefaultIfMissing();
    }

    @Mock
    private CreateEntitiesForOrderUseCase createEntitiesForOrderUseCase;
    @Mock
    private OrderMaterialReceivedEventMapper orderMaterialReceivedEventMapper;
    @InjectMocks
    private PreziusOrderMaterialReceivedAdapter adapterUnderTest;

    private final PreziusOrderMaterialReceivedEventGenerator eventGenerator = new PreziusOrderMaterialReceivedEventGenerator();

    @Test
    void process_validEventReceived_thenCallUseCase() {
        final var event = eventGenerator.generate(e ->
            e.getOrderReference().setOrderId(UUID.randomUUID().toString())
        );
        final var input = Mockito.mock(CreateEntitiesForOrderUseCase.Input.class);
        when(orderMaterialReceivedEventMapper.toInput(event)).thenReturn(input);

        adapterUnderTest.process(event);

        verify(createEntitiesForOrderUseCase).process(input);
    }
}