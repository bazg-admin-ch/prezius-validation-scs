package ch.admin.bazg.prezius.validation.adapter.in.kafka;

import ch.admin.bazg.prezius.PreziusBatchCancelledEvent;
import ch.admin.bazg.prezius.validation.application.ports.in.usecase.DeletePositionContextWithEntitiesUseCase;
import ch.admin.bit.jeap.messaging.idempotence.messagehandler.IdempotentMessageHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;


@Component
@RequiredArgsConstructor
class PreziusBatchCancelledEventAdapter {

    private final DeletePositionContextWithEntitiesUseCase deletePositionContextWithEntitiesUseCase;

    @Transactional
    @IdempotentMessageHandler
    public void process(final PreziusBatchCancelledEvent event) {
        deletePositionContextWithEntitiesUseCase.process(
                UUID.fromString(event.getReferences().getBatchReference().getBatchId()),
                event.getReferences().getOrderRef().getType()
        );
    }
}