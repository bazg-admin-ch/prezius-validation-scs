package ch.admin.bazg.prezius.validation.adapter.out.kafka;

import ch.admin.bazg.prezius.MaterialExamUpdatedOrderReference;
import ch.admin.bazg.prezius.OrderReference;
import ch.admin.bazg.prezius.PositionReference;
import ch.admin.bazg.prezius.PreziusMaterialExamUpdatedEvent;
import ch.admin.bazg.prezius.PreziusMaterialExamUpdatedEventReferences;
import ch.admin.bit.jeap.domainevent.avro.AvroDomainEventBuilder;
import ch.admin.bit.jeap.messaging.avro.AvroMessageBuilderException;
import lombok.Getter;

import java.util.UUID;

@Getter
class PreziusMaterialExamUpdatedEventBuilder extends AvroDomainEventBuilder<PreziusMaterialExamUpdatedEventBuilder, PreziusMaterialExamUpdatedEvent> {

    private UUID orderId;
    private String orderBusinessId;
    private UUID positionId;

    private PreziusMaterialExamUpdatedEventBuilder() {
        super(PreziusMaterialExamUpdatedEvent::new);
    }

    @Override
    protected String getServiceName() {
        return KafkaProducerContractConfig.SERVICE_NAME;
    }

    @Override
    protected String getSystemName() {
        return KafkaProducerContractConfig.SYSTEM_NAME;
    }

    public static PreziusMaterialExamUpdatedEventBuilder create() {
        return new PreziusMaterialExamUpdatedEventBuilder();
    }

    public PreziusMaterialExamUpdatedEventBuilder orderId(final UUID orderId) {
        this.orderId = orderId;
        return this;
    }

    public PreziusMaterialExamUpdatedEventBuilder orderBusinessId(final String orderBusinessId) {
        this.orderBusinessId = orderBusinessId;
        return this;
    }

    public PreziusMaterialExamUpdatedEventBuilder positionId(final UUID positionId) {
        this.positionId = positionId;
        return this;
    }

    @Override
    protected PreziusMaterialExamUpdatedEventBuilder self() {
        return this;
    }

    @Override
    public PreziusMaterialExamUpdatedEvent build() {
        if (this.orderId == null) {
            throw AvroMessageBuilderException.propertyNull("PreziusMaterialExamUpdatedEvent.orderId");
        }
        if (this.orderBusinessId == null) {
            throw AvroMessageBuilderException.propertyNull("PreziusMaterialExamUpdatedEvent.orderBusinessId");
        }
        if (this.positionId == null) {
            throw AvroMessageBuilderException.propertyNull("PreziusMaterialExamUpdatedEvent.positionId");
        }
        final var orderRef = MaterialExamUpdatedOrderReference.newBuilder()
                .setOrderId(orderId.toString())
                .setOrderBusinessId(orderBusinessId)
                .build();
        final OrderReference orderReference = OrderReference.newBuilder()
                .setOrderId(orderBusinessId)
                .build();
        final PositionReference positionReference = PositionReference.newBuilder()
                .setPositionId(positionId.toString())
                .build();
        final PreziusMaterialExamUpdatedEventReferences references = PreziusMaterialExamUpdatedEventReferences.newBuilder()
                .setOrderRef(orderRef)
                .setOrderReference(orderReference)
                .setPositionReference(positionReference)
                .build();
        setReferences(references);
        return super.build();
    }
}
