package ch.admin.bazg.prezius.validation.adapter.in.kafka;

import ch.admin.bazg.prezius.validation.application.ports.in.usecase.UpdateCertificateUploadedOnValidationUseCase;
import ch.admin.bazg.prezius.validation.generators.event.PreziusBatchModifiedEventGenerator;
import ch.admin.bit.jeap.messaging.avro.security.AvroClassSecurity;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class PreziusBatchModifiedEventAdapterTest {

    @BeforeAll
    static void installAvroClassWhitelist() {
        AvroClassSecurity.installDefaultIfMissing();
    }

    @Mock
    private UpdateCertificateUploadedOnValidationUseCase updateCertificateUploadedOnValidationUseCase;
    @InjectMocks
    private PreziusBatchModifiedEventAdapter adapterUnderTest;

    private final PreziusBatchModifiedEventGenerator eventGenerator = new PreziusBatchModifiedEventGenerator();

    @Test
    void validEventReceived_thenCallUseCase() {
        final var positionId = UUID.randomUUID();
        final var orderType = "HALLMARKING";
        final var event = eventGenerator.generate(e -> {
            e.getBatchReference().setBatchId(positionId.toString());
            e.getOrderRef().setType(orderType);
        });
        adapterUnderTest.process(event);

        verify(updateCertificateUploadedOnValidationUseCase).process(positionId, orderType);
    }
}
