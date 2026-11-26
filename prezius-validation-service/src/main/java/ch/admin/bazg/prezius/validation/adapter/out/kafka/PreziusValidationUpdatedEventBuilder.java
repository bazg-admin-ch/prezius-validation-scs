package ch.admin.bazg.prezius.validation.adapter.out.kafka;

import ch.admin.bazg.prezius.OrderReference;
import ch.admin.bazg.prezius.PositionReference;
import ch.admin.bazg.prezius.PreziusValidationUpdatedEvent;
import ch.admin.bazg.prezius.PreziusValidationUpdatedEventReferences;
import ch.admin.bazg.prezius.ValidationUpdatedOrderReference;
import ch.admin.bit.jeap.domainevent.avro.AvroDomainEventBuilder;
import ch.admin.bit.jeap.messaging.avro.AvroMessageBuilderException;
import lombok.Getter;

import java.util.UUID;

@Getter
class PreziusValidationUpdatedEventBuilder extends AvroDomainEventBuilder<PreziusValidationUpdatedEventBuilder, PreziusValidationUpdatedEvent> {

    private UUID orderId;
    private String orderBusinessId;
    private UUID positionId;

    private PreziusValidationUpdatedEventBuilder() {
        super(PreziusValidationUpdatedEvent::new);
    }

    @Override
    protected String getServiceName() {
        return KafkaProducerContractConfig.SERVICE_NAME;
    }

    @Override
    protected String getSystemName() {
        return KafkaProducerContractConfig.SYSTEM_NAME;
    }

    public static PreziusValidationUpdatedEventBuilder create() {
        return new PreziusValidationUpdatedEventBuilder();
    }

    public PreziusValidationUpdatedEventBuilder orderId(final UUID orderId) {
        this.orderId = orderId;
        return this;
    }

    public PreziusValidationUpdatedEventBuilder orderBusinessId(final String orderBusinessId) {
        this.orderBusinessId = orderBusinessId;
        return this;
    }

    public PreziusValidationUpdatedEventBuilder positionId(final UUID positionId) {
        this.positionId = positionId;
        return this;
    }

    @Override
    protected PreziusValidationUpdatedEventBuilder self() {
        return this;
    }

    @Override
    public PreziusValidationUpdatedEvent build() {
        if (this.orderId == null) {
            throw AvroMessageBuilderException.propertyNull("PreziusValidationUpdatedEvent.orderId");
        }
        if (this.orderBusinessId == null) {
            throw AvroMessageBuilderException.propertyNull("PreziusValidationUpdatedEvent.orderBusinessId");
        }
        if (this.positionId == null) {
            throw AvroMessageBuilderException.propertyNull("PreziusValidationUpdatedEvent.positionId");
        }
        final var orderRef = ValidationUpdatedOrderReference.newBuilder()
                .setOrderId(orderId.toString())
                .setOrderBusinessId(orderBusinessId)
                .build();
        final OrderReference orderReference = OrderReference.newBuilder()
                .setOrderId(orderBusinessId)
                .build();
        final PositionReference positionReference = PositionReference.newBuilder()
                .setPositionId(positionId.toString())
                .build();
        final PreziusValidationUpdatedEventReferences references = PreziusValidationUpdatedEventReferences.newBuilder()
                .setOrderRef(orderRef)
                .setOrderReference(orderReference)
                .setPositionReference(positionReference)
                .build();
        setReferences(references);
        return super.build();
    }
}
