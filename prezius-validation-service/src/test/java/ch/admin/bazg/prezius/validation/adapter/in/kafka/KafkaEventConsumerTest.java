package ch.admin.bazg.prezius.validation.adapter.in.kafka;

import ch.admin.bazg.prezius.PreziusBatchCancelledEvent;
import ch.admin.bazg.prezius.PreziusBatchModifiedEvent;
import ch.admin.bazg.prezius.event.v1.PreziusOrderMaterialReceivedEvent;
import ch.admin.bazg.prezius.validation.common.ApplicationMockTestBase;
import ch.admin.bazg.prezius.validation.generators.event.PreziusBatchCancelledEventGenerator;
import ch.admin.bazg.prezius.validation.generators.event.PreziusBatchModifiedEventGenerator;
import ch.admin.bazg.prezius.validation.generators.event.PreziusOrderMaterialReceivedEventGenerator;
import ch.admin.bazg.prezius.common.kafka.consumer.PreziusMessageConsumer;
import ch.admin.bit.jeap.messaging.avro.AvroMessage;
import ch.admin.bit.jeap.messaging.avro.security.AvroClassSecurity;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.support.Acknowledgment;

import java.util.function.Consumer;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

@SuppressWarnings("unchecked")
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
class KafkaEventConsumerTest extends ApplicationMockTestBase {

    @BeforeAll
    static void installAvroClassWhitelist() {
        AvroClassSecurity.installDefaultIfMissing();
    }

    @Mock
    private Acknowledgment ack;

    @Mock
    private PreziusBatchCancelledEventAdapter preziusBatchCancelledEventAdapter;
    @Mock
    private PreziusBatchModifiedEventAdapter preziusBatchModifiedEventAdapter;
    @Mock
    private PreziusOrderMaterialReceivedAdapter preziusOrderMaterialReceivedAdapter;
    @Mock
    private PreziusMessageConsumer messageConsumer;

    private final PreziusBatchCancelledEventGenerator batchCancelledEventGenerator = new PreziusBatchCancelledEventGenerator();
    private final PreziusBatchModifiedEventGenerator batchModifiedEventGenerator = new PreziusBatchModifiedEventGenerator();
    private final PreziusOrderMaterialReceivedEventGenerator orderMaterialReceivedEventGenerator = new PreziusOrderMaterialReceivedEventGenerator();

    @InjectMocks
    private KafkaEventConsumer consumerUnderTest;

    @Test
    void consumeBatchCancelledEvent_whenEventIsConsumed_thenDeleteByPositionIdIsCalledByEveryExamService() {
        final PreziusBatchCancelledEvent event = batchCancelledEventGenerator.generate();

        this.consumerUnderTest.consume(event, ack);

        final ArgumentCaptor<Consumer<AvroMessage>> argumentCaptor = ArgumentCaptor.forClass(Consumer.class);
        verify(messageConsumer).consumeWithErrorHandling(argumentCaptor.capture(), any(), eq(ack));
        argumentCaptor.getValue().accept(event);
        verify(this.preziusBatchCancelledEventAdapter).process(event);
    }

    @Test
    void consumeOrderMaterialReceivedEvent_whenTheEventIsConsumed_thenCallRightAdapter() {
        final PreziusOrderMaterialReceivedEvent event = orderMaterialReceivedEventGenerator.generate();

        this.consumerUnderTest.consume(event, ack);

        final ArgumentCaptor<Consumer<AvroMessage>> argumentCaptor = ArgumentCaptor.forClass(Consumer.class);
        verify(messageConsumer).consumeWithErrorHandling(argumentCaptor.capture(), any(), eq(ack));
        argumentCaptor.getValue().accept(event);
        verify(this.preziusOrderMaterialReceivedAdapter).process(event);
    }

    @Test
    void consumeBatchModifiedEvent_whenTheEventIsConsumed_thenCallRightAdapter() {
        final PreziusBatchModifiedEvent event = batchModifiedEventGenerator.generate();

        this.consumerUnderTest.consume(event, ack);

        final ArgumentCaptor<Consumer<AvroMessage>> argumentCaptor = ArgumentCaptor.forClass(Consumer.class);
        verify(messageConsumer).consumeWithErrorHandling(argumentCaptor.capture(), any(), eq(ack));
        argumentCaptor.getValue().accept(event);
        verify(this.preziusBatchModifiedEventAdapter).process(event);
    }
}
