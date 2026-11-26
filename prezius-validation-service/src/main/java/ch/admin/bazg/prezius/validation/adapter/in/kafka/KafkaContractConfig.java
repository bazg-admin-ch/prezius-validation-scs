package ch.admin.bazg.prezius.validation.adapter.in.kafka;

import ch.admin.bazg.prezius.PreziusBatchCancelledEvent;
import ch.admin.bazg.prezius.PreziusBatchModifiedEvent;
import ch.admin.bazg.prezius.event.v1.PreziusOrderMaterialReceivedEvent;
import ch.admin.bit.jeap.messaging.annotations.JeapMessageConsumerContracts;
import org.springframework.context.annotation.Configuration;

@JeapMessageConsumerContracts({
        PreziusBatchCancelledEvent.TypeRef.class,
        PreziusOrderMaterialReceivedEvent.TypeRef.class,
        PreziusBatchModifiedEvent.TypeRef.class
})
@Configuration
class KafkaContractConfig {
}
