package ch.admin.bazg.prezius.validation.adapter.in.kafka;

import ch.admin.bazg.prezius.PreziusBatchCancelledEvent;
import ch.admin.bazg.prezius.PreziusBatchModifiedEvent;
import ch.admin.bazg.prezius.common.kafka.consumer.PreziusMessageConsumer;
import ch.admin.bazg.prezius.event.v1.PreziusOrderMaterialReceivedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Profile("!test")
class KafkaEventConsumer {

    private final PreziusOrderMaterialReceivedAdapter preziusOrderMaterialReceivedAdapter;
    private final PreziusBatchCancelledEventAdapter preziusBatchCancelledEventAdapter;
    private final PreziusBatchModifiedEventAdapter preziusBatchModifiedEventAdapter;
    private final PreziusMessageConsumer messageConsumer;

    @KafkaListener(topics = PreziusBatchCancelledEvent.TypeRef.DEFAULT_TOPIC)
    public void consume(final PreziusBatchCancelledEvent event, final Acknowledgment ack) {
        messageConsumer.consumeWithErrorHandling(e -> preziusBatchCancelledEventAdapter.process(event), event, ack);
    }

    @KafkaListener(topics = PreziusOrderMaterialReceivedEvent.TypeRef.DEFAULT_TOPIC)
    public void consume(final PreziusOrderMaterialReceivedEvent event, final Acknowledgment ack) {
        messageConsumer.consumeWithErrorHandling(e -> preziusOrderMaterialReceivedAdapter.process(event), event, ack);
    }

    @KafkaListener(topics = PreziusBatchModifiedEvent.TypeRef.DEFAULT_TOPIC)
    public void consume(final PreziusBatchModifiedEvent event, final Acknowledgment ack) {
        messageConsumer.consumeWithErrorHandling(e -> preziusBatchModifiedEventAdapter.process(event), event, ack);
    }
}
