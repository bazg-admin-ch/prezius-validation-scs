package ch.admin.bazg.prezius.validation.adapter.out.kafka;

import ch.admin.bazg.prezius.FormalExamUpdatedOrderReference;
import ch.admin.bazg.prezius.OrderReference;
import ch.admin.bazg.prezius.PositionReference;
import ch.admin.bazg.prezius.PreziusFormalExamUpdatedEvent;
import ch.admin.bazg.prezius.PreziusFormalExamUpdatedEventReferences;
import ch.admin.bit.jeap.domainevent.avro.AvroDomainEventBuilder;
import ch.admin.bit.jeap.messaging.avro.AvroMessageBuilderException;
import lombok.Getter;

import java.util.UUID;

@Getter
class PreziusFormalExamUpdatedEventBuilder extends AvroDomainEventBuilder<PreziusFormalExamUpdatedEventBuilder, PreziusFormalExamUpdatedEvent> {

    private UUID orderId;
    private String orderBusinessId;
    private UUID positionId;

    private PreziusFormalExamUpdatedEventBuilder() {
        super(PreziusFormalExamUpdatedEvent::new);
    }

    @Override
    protected String getServiceName() {
        return KafkaProducerContractConfig.SERVICE_NAME;
    }

    @Override
    protected String getSystemName() {
        return KafkaProducerContractConfig.SYSTEM_NAME;
    }

    public static PreziusFormalExamUpdatedEventBuilder create() {
        return new PreziusFormalExamUpdatedEventBuilder();
    }

    public PreziusFormalExamUpdatedEventBuilder orderId(final UUID orderId) {
        this.orderId = orderId;
        return this;
    }

    public PreziusFormalExamUpdatedEventBuilder orderBusinessId(final String orderBusinessId) {
        this.orderBusinessId = orderBusinessId;
        return this;
    }

    public PreziusFormalExamUpdatedEventBuilder positionId(final UUID positionId) {
        this.positionId = positionId;
        return this;
    }

    @Override
    protected PreziusFormalExamUpdatedEventBuilder self() {
        return this;
    }

    @Override
    public PreziusFormalExamUpdatedEvent build() {
        if (this.orderId == null) {
            throw AvroMessageBuilderException.propertyNull("PreziusFormalExamUpdatedEvent.orderId");
        }
        if (this.orderBusinessId == null) {
            throw AvroMessageBuilderException.propertyNull("PreziusFormalExamUpdatedEvent.orderBusinessId");
        }
        if (this.positionId == null) {
            throw AvroMessageBuilderException.propertyNull("PreziusFormalExamUpdatedEvent.positionId");
        }
        final var orderRef = FormalExamUpdatedOrderReference.newBuilder()
                .setOrderId(orderId.toString())
                .setOrderBusinessId(orderBusinessId)
                .build();
        final OrderReference orderReference = OrderReference.newBuilder()
                .setOrderId(orderBusinessId)
                .build();
        final PositionReference positionReference = PositionReference.newBuilder()
                .setPositionId(positionId.toString())
                .build();
        final PreziusFormalExamUpdatedEventReferences references = PreziusFormalExamUpdatedEventReferences.newBuilder()
                .setOrderRef(orderRef)
                .setOrderReference(orderReference)
                .setPositionReference(positionReference)
                .build();
        setReferences(references);
        return super.build();
    }
}
