package ch.admin.bazg.prezius.validation.application.implementation.updateentities;

import ch.admin.bazg.prezius.validation.application.ports.out.external.GetPositionPort;
import ch.admin.bazg.prezius.validation.common.ITBase;
import ch.admin.bazg.prezius.validation.domain.valueobject.Position;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.UUID;

import static ch.admin.bazg.prezius.validation.domain.domainservice.OrderTypeService.SUPPORTED_ORDER_TYPE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
class UpdateCertificateUploadedOnValidationHandlerIT extends ITBase {

    private final UpdateCertificateUploadedOnValidationHandler handlerUnderTest;

    @MockitoBean
    private final GetPositionPort getPositionPort;

    @Test
    void updateCertificateUploaded_whenPositionContextExistAndOrderIsHallmarking_thenSetCertificateUploaded() {
        final UUID positionId = UUID.randomUUID();
        final UUID orderId = UUID.randomUUID();
        final boolean expectedCertificateUploaded = true;
        final var storedPositionContext = storageHelper.store(positionContextGenerator.generate(pc -> pc
                .positionId(positionId)
                .orderId(orderId)
                .validation(validationGenerator.generate(fe -> fe.certificateUploaded(false)))));
        final UUID validationId = storedPositionContext.getValidation().getId();
        final Position position = positionGenerator.generate(p -> p
                .id(positionId)
                .number(1)
                .certificateUploaded(expectedCertificateUploaded));

        when(getPositionPort.getPositionById(positionId)).thenReturn(position);

        handlerUnderTest.process(positionId, SUPPORTED_ORDER_TYPE);

        final var foundValidation = validationRepository.findById(validationId).orElseThrow();
        assertThat(foundValidation.isCertificateUploaded()).isEqualTo(expectedCertificateUploaded);

        verify(getPositionPort).getPositionById(positionId);
    }

    @Test
    void updateCertificateUploaded_whenPositionContextExistAndOrderTypeIsNotSupported_thenIgnore() {
        final UUID positionId = UUID.randomUUID();

        handlerUnderTest.process(positionId, "ANALYSIS");

        verify(getPositionPort, never()).getPositionById(positionId);
    }

    @Test
    void updateCertificateUploaded_whenPositionContextNotFoundAndOrderHallmarking_thenThrowPositionContextNotFoundException() {
        final UUID positionId = UUID.randomUUID();

        assertDoesNotThrow(() -> handlerUnderTest.process(positionId, SUPPORTED_ORDER_TYPE));

        verify(getPositionPort, never()).getPositionById(positionId);
    }
}
