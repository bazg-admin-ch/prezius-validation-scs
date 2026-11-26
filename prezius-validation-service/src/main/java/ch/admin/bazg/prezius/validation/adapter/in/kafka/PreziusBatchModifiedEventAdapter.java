package ch.admin.bazg.prezius.validation.adapter.in.kafka;

import ch.admin.bazg.prezius.PreziusBatchModifiedEvent;
import ch.admin.bazg.prezius.validation.application.ports.in.usecase.UpdateCertificateUploadedOnValidationUseCase;
import ch.admin.bit.jeap.messaging.idempotence.messagehandler.IdempotentMessageHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;


@Component
@RequiredArgsConstructor
class PreziusBatchModifiedEventAdapter {

    private final UpdateCertificateUploadedOnValidationUseCase updateCertificateUploadedOnValidationUseCase;

    @Transactional
    @IdempotentMessageHandler
    public void process(final PreziusBatchModifiedEvent event) {
        updateCertificateUploadedOnValidationUseCase.process(
                UUID.fromString(event.getReferences().getBatchReference().getBatchId()),
                event.getReferences().getOrderRef().getType()
                                                         );
    }
}
