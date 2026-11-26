package ch.admin.bazg.prezius.validation.adapter.out.kafka;

import ch.admin.bazg.prezius.PreziusComplaintUpdatedEvent;
import ch.admin.bazg.prezius.PreziusFormalExamUpdatedEvent;
import ch.admin.bazg.prezius.PreziusMaterialExamUpdatedEvent;
import ch.admin.bazg.prezius.PreziusValidationUpdatedEvent;
import ch.admin.bazg.prezius.validation.application.ports.out.messaging.PublishTransactionalEventsPort;
import ch.admin.bazg.prezius.validation.domain.Complaint;
import ch.admin.bazg.prezius.validation.domain.FormalExam;
import ch.admin.bazg.prezius.validation.domain.MaterialExam;
import ch.admin.bazg.prezius.validation.domain.Validation;
import ch.admin.bit.jeap.messaging.transactionaloutbox.outbox.TransactionalOutbox;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
@Profile("!mock-messagesender")
class KafkaMessageAdapter implements PublishTransactionalEventsPort {
    private static final String LOG_MESSAGE = "Sent {}: Order : {} - Position : {}.";

    private final TransactionalOutbox outbox;

    @Override
    public void publishFormalExamUpdatedEvent(final FormalExam formalExam) {
        final PreziusFormalExamUpdatedEvent event = PreziusFormalExamUpdatedEventBuilder.create()
                .idempotenceId(UUID.randomUUID().toString())
                .orderId(formalExam.getPositionContext().getOrderId())
                .orderBusinessId(formalExam.getPositionContext().getOrderBusinessId())
                .positionId(formalExam.getPositionContext().getPositionId())
                .build();

        outbox.sendMessage(event, PreziusFormalExamUpdatedEvent.TypeRef.DEFAULT_TOPIC);
        log.info(LOG_MESSAGE,
                PreziusFormalExamUpdatedEvent.TypeRef.DEFAULT_TOPIC,
                formalExam.getPositionContext().getOrderBusinessId(), formalExam.getPositionContext().getPositionId());
    }

    @Override
    public void publishMaterialExamUpdatedEvent(final MaterialExam materialExam) {
        final PreziusMaterialExamUpdatedEvent event = PreziusMaterialExamUpdatedEventBuilder.create()
                .idempotenceId(UUID.randomUUID().toString())
                .orderId(materialExam.getPositionContext().getOrderId())
                .orderBusinessId(materialExam.getPositionContext().getOrderBusinessId())
                .positionId(materialExam.getPositionContext().getPositionId())
                .build();

        outbox.sendMessage(event, PreziusMaterialExamUpdatedEvent.TypeRef.DEFAULT_TOPIC);
        log.info(LOG_MESSAGE,
                PreziusMaterialExamUpdatedEvent.TypeRef.DEFAULT_TOPIC,
                materialExam.getPositionContext().getOrderBusinessId(),
                materialExam.getPositionContext().getPositionId());
    }

    @Override
    public void publishValidationUpdatedEvent(final Validation validation) {
        final PreziusValidationUpdatedEvent event = PreziusValidationUpdatedEventBuilder.create()
                .idempotenceId(UUID.randomUUID().toString())
                .orderId(validation.getPositionContext().getOrderId())
                .orderBusinessId(validation.getPositionContext().getOrderBusinessId())
                .positionId(validation.getPositionContext().getPositionId())
                .build();

        outbox.sendMessage(event, PreziusValidationUpdatedEvent.TypeRef.DEFAULT_TOPIC);
        log.info(LOG_MESSAGE, PreziusValidationUpdatedEvent.TypeRef.DEFAULT_TOPIC,
                validation.getPositionContext().getOrderBusinessId(),
                validation.getPositionContext().getPositionId());
    }

    @Override
    public void publishComplaintUpdatedEvent(final Complaint complaint) {
        final var event = PreziusComplaintUpdatedEventBuilder.create()
                .idempotenceId(UUID.randomUUID().toString())
                .orderId(complaint.getPositionContext().getOrderId())
                .orderBusinessId(complaint.getPositionContext().getOrderBusinessId())
                .positionId(complaint.getPositionContext().getPositionId())
                .build();

        outbox.sendMessage(event, PreziusComplaintUpdatedEvent.TypeRef.DEFAULT_TOPIC);
        log.info(LOG_MESSAGE,
                PreziusComplaintUpdatedEvent.TypeRef.DEFAULT_TOPIC,
                complaint.getPositionContext().getOrderBusinessId(),
                complaint.getPositionContext().getPositionId());
    }
}
