package ch.admin.bazg.prezius.validation.generators.event;

import ch.admin.bazg.prezius.BatchCancelledOrderReference;
import ch.admin.bazg.prezius.BatchReference;
import ch.admin.bazg.prezius.OrderReference;
import ch.admin.bazg.prezius.PreziusBatchCancelledEvent;
import ch.admin.bazg.prezius.PreziusBatchCancelledEventReferences;
import org.jeasy.random.EasyRandom;
import org.jeasy.random.EasyRandomParameters;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class PreziusBatchCancelledEventGenerator {
    final EasyRandom randomGenerator;

    public PreziusBatchCancelledEventGenerator() {
        final EasyRandomParameters parameters = new EasyRandomParameters();
        parameters.collectionSizeRange(0, 0);
        parameters.stringLengthRange(5, 9);
        this.randomGenerator = new EasyRandom(parameters);
    }

    public PreziusBatchCancelledEvent generate() {
        final String orderBusinessId = "240702-PMHM-03-491479";
        final PreziusBatchCancelledEvent batchCancelledEvent = this.randomGenerator.nextObject(PreziusBatchCancelledEvent.class);

        batchCancelledEvent.setReferences(
                PreziusBatchCancelledEventReferences.newBuilder()
                        .setOrderReference(OrderReference.newBuilder().setOrderId(orderBusinessId).build())
                        .setBatchReference(BatchReference.newBuilder().setBatchId(UUID.randomUUID().toString()).build())
                        .setOrderRef(BatchCancelledOrderReference.newBuilder()
                                .setOrderId(orderBusinessId)
                                .setOrderBusinessId(orderBusinessId)
                                .build()
                        )
                .build()
        );

        return batchCancelledEvent;
    }
}
