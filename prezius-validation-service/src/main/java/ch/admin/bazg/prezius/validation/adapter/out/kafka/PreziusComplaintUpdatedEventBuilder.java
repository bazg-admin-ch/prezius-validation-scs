package ch.admin.bazg.prezius.validation.adapter.out.kafka;

import ch.admin.bazg.prezius.ComplaintUpdatedOrderReference;
import ch.admin.bazg.prezius.OrderReference;
import ch.admin.bazg.prezius.PositionReference;
import ch.admin.bazg.prezius.PreziusComplaintUpdatedEvent;
import ch.admin.bazg.prezius.PreziusComplaintUpdatedEventReferences;
import ch.admin.bit.jeap.domainevent.avro.AvroDomainEventBuilder;
import ch.admin.bit.jeap.messaging.avro.AvroMessageBuilderException;
import lombok.Getter;

import java.util.UUID;

@Getter
class PreziusComplaintUpdatedEventBuilder extends AvroDomainEventBuilder<PreziusComplaintUpdatedEventBuilder, PreziusComplaintUpdatedEvent> {

    private UUID orderId;
    private String orderBusinessId;
    private UUID positionId;

    private PreziusComplaintUpdatedEventBuilder() {
        super(PreziusComplaintUpdatedEvent::new);
    }

    @Override
    protected String getServiceName() {
        return KafkaProducerContractConfig.SERVICE_NAME;
    }

    @Override
    protected String getSystemName() {
        return KafkaProducerContractConfig.SYSTEM_NAME;
    }

    public static PreziusComplaintUpdatedEventBuilder create() {
        return new PreziusComplaintUpdatedEventBuilder();
    }

    public PreziusComplaintUpdatedEventBuilder orderId(final UUID orderId) {
        this.orderId = orderId;
        return this;
    }

    public PreziusComplaintUpdatedEventBuilder orderBusinessId(final String orderBusinessId) {
        this.orderBusinessId = orderBusinessId;
        return this;
    }

    public PreziusComplaintUpdatedEventBuilder positionId(final UUID positionId) {
        this.positionId = positionId;
        return this;
    }

    @Override
    protected PreziusComplaintUpdatedEventBuilder self() {
        return this;
    }

    @Override
    public PreziusComplaintUpdatedEvent build() {
        if (this.orderId == null) {
            throw AvroMessageBuilderException.propertyNull("PreziusComplaintUpdatedEvent.orderId");
        }
        if (this.orderBusinessId == null) {
            throw AvroMessageBuilderException.propertyNull("PreziusComplaintUpdatedEvent.orderBusinessId");
        }
        if (this.positionId == null) {
            throw AvroMessageBuilderException.propertyNull("PreziusComplaintUpdatedEvent.positionId");
        }
        final var orderRef = ComplaintUpdatedOrderReference.newBuilder()
                .setOrderId(orderId.toString())
                .setOrderBusinessId(orderBusinessId)
                .build();
        final OrderReference orderReference = OrderReference.newBuilder()
                .setOrderId(orderBusinessId)
                .build();
        final PositionReference positionReference = PositionReference.newBuilder()
                .setPositionId(positionId.toString())
                .build();
        final PreziusComplaintUpdatedEventReferences references = PreziusComplaintUpdatedEventReferences.newBuilder()
                .setOrderRef(orderRef)
                .setOrderReference(orderReference)
                .setPositionReference(positionReference)
                .build();
        setReferences(references);
        return super.build();
    }
}
