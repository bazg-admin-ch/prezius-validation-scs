package ch.admin.bazg.prezius.validation.application.implementation.updateentities;

import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;
import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.common.domain.order.Tenant;
import ch.admin.bazg.prezius.validation.application.ports.in.usecase.UpdateValidationUseCase;
import ch.admin.bazg.prezius.validation.application.ports.out.external.GetOrderPort;
import ch.admin.bazg.prezius.validation.application.ports.out.messaging.PublishTransactionalEventsPort;
import ch.admin.bazg.prezius.validation.application.service.ComplaintCreationService;
import ch.admin.bazg.prezius.validation.application.service.ComplaintDeletionService;
import ch.admin.bazg.prezius.validation.common.ITBase;
import ch.admin.bazg.prezius.validation.domain.ExamStatus;
import ch.admin.bazg.prezius.validation.domain.valueobject.Order;
import ch.admin.bazg.prezius.validation.domain.valueobject.Position;
import ch.admin.bazg.prezius.validation.domain.valueobject.RiskProfile;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.security.access.AccessDeniedException;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
class UpdateValidationHandlerIT extends ITBase {

    private final UpdateValidationHandler handlerUnderTest;

    @MockitoBean
    private final GetOrderPort getOrderPort;
    @MockitoBean
    private final PublishTransactionalEventsPort publishTransactionalEventsPort;
    @MockitoBean
    private final ComplaintCreationService complaintCreationService;
    @MockitoBean
    private final ComplaintDeletionService complaintDeletionService;

    @Test
    void whenStatusSetToNotConform_thenUpdateValidationAndCreateComplaintForPosition() {
        final UUID positionId = UUID.randomUUID();
        final UUID orderId = UUID.randomUUID();
        final var storedPositionContext = storageHelper.store(positionContextGenerator.generate(pc -> pc
                .positionId(positionId)
                .orderId(orderId)
                .validation(validationGenerator.generate(fe -> fe
                        .status(ExamStatus.ONGOING)
                        .certificateRequired(false)
                        .comments("old")
                ))
        ));
        final UUID validationId = storedPositionContext.getValidation().getId();
        final Position position = positionGenerator.generate(p -> p
                .id(positionId)
                .number(1)
        );
        final Order order = orderGenerator.generate(o ->
                o.orderId(orderId)
                        .positions(List.of(position))
                        .riskProfile(RiskProfile.MEDIUM)
        );
        when(getOrderPort.getById(orderId)).thenReturn(order);

        final var input = new UpdateValidationUseCase.Input(
                storedPositionContext.getValidation().getId(),
                AuthorizationInfo.createCanAccessAll(),
                ExamStatus.NOT_CONFORM, 34, "new"
        );

        final var result = handlerUnderTest.process(input);

        final var foundValidation = validationRepository.findById(validationId).orElseThrow();
        assertThat(foundValidation.getStatus()).isEqualTo(input.status());
        assertThat(foundValidation.getComments()).isEqualTo(input.comments());
        assertThat(foundValidation.getControlSampleCount()).isEqualTo(input.controlSampleCount());

        verify(publishTransactionalEventsPort).publishValidationUpdatedEvent(any());
        verify(complaintCreationService).createComplaintForPosition(argThat(positionContext -> positionContext.getPositionId().equals(storedPositionContext.getPositionId())));
        verify(complaintDeletionService, never()).deleteIfExamsAreConformAndPublishUpdatedEvent(any());

        assertThat(result.validation().getId()).isEqualTo(foundValidation.getId());
        assertThat(result.positionNumber()).isEqualTo(position.number());
        assertThat(result.riskProfile()).isEqualTo(order.riskProfile());
    }

    @Test
    void whenStatusSetToConform_thenUpdateValidationAndDeleteComplaintForPosition() {
        final UUID positionId = UUID.randomUUID();
        final UUID orderId = UUID.randomUUID();
        final var storedPositionContext = storageHelper.store(positionContextGenerator.generate(pc -> pc
                .positionId(positionId)
                .orderId(orderId)
                .validation(validationGenerator.generate(fe -> fe
                        .status(ExamStatus.ONGOING)
                        .certificateRequired(false)
                        .comments("old")
                ))
        ));
        final UUID validationId = storedPositionContext.getValidation().getId();
        final Position position = positionGenerator.generate(p -> p
                .id(positionId)
                .number(1)
        );
        final Order order = orderGenerator.generate(o -> o.orderId(orderId).positions(List.of(position)));
        when(getOrderPort.getById(orderId)).thenReturn(order);

        final var input = new UpdateValidationUseCase.Input(
                storedPositionContext.getValidation().getId(),
                AuthorizationInfo.createCanAccessAll(),
                ExamStatus.CONFORM, 34, "new"
        );

        handlerUnderTest.process(input);

        final var foundValidation = validationRepository.findById(validationId).orElseThrow();
        assertThat(foundValidation.getStatus()).isEqualTo(input.status());

        verify(publishTransactionalEventsPort).publishValidationUpdatedEvent(any());
        verify(complaintCreationService, never()).createComplaintForPosition(any());
        verify(complaintDeletionService).deleteIfExamsAreConformAndPublishUpdatedEvent(
                argThat(positionContext -> positionContext.getPositionId().equals(storedPositionContext.getPositionId())));
    }

    @Test
    void whenCertificateCheckIsRequiredAndCertificateUploaded_thenUpdateValidation() {
        final UUID positionId = UUID.randomUUID();
        final UUID orderId = UUID.randomUUID();
        final var storedPositionContext = storageHelper.store(positionContextGenerator.generate(pc -> pc
                .positionId(positionId)
                .orderId(orderId)
                .validation(validationGenerator.generate(fe -> fe
                        .status(ExamStatus.ONGOING)
                        .certificateRequired(true)
                        .certificateUploaded(true)
                        .comments("old")
                ))
        ));
        final UUID validationId = storedPositionContext.getValidation().getId();
        final Position position = positionGenerator.generate(p -> p
                .id(positionId)
                .number(1)
        );
        final Order order = orderGenerator.generate(o -> o.orderId(orderId).positions(List.of(position)));
        when(getOrderPort.getById(orderId)).thenReturn(order);

        final var input = new UpdateValidationUseCase.Input(
                storedPositionContext.getValidation().getId(),
                AuthorizationInfo.createCanAccessAll(),
                ExamStatus.CONFORM, 34, "new"
        );

        handlerUnderTest.process(input);

        final var foundValidation = validationRepository.findById(validationId).orElseThrow();
        assertThat(foundValidation.getStatus()).isEqualTo(input.status());

        verify(publishTransactionalEventsPort).publishValidationUpdatedEvent(any());
        verify(complaintCreationService, never()).createComplaintForPosition(any());
        verify(complaintDeletionService).deleteIfExamsAreConformAndPublishUpdatedEvent(
                argThat(positionContext -> positionContext.getPositionId().equals(storedPositionContext.getPositionId())));
    }

    @Test
    void whenCertificateCheckRequiredButCertificateNotUploadedAndWantToSetToConform_thenThrowException() {
        final UUID positionId = UUID.randomUUID();
        final UUID orderId = UUID.randomUUID();
        final var storedPositionContext = storageHelper.store(positionContextGenerator.generate(pc -> pc
                .positionId(positionId)
                .orderId(orderId)
                .validation(validationGenerator.generate(fe -> fe
                        .status(ExamStatus.ONGOING)
                        .certificateRequired(true)
                        .certificateUploaded(false)
                        .comments("old")
                ))
        ));
        final Position position = positionGenerator.generate(p -> p
                .id(positionId)
                .number(1)
        );
        final Order order = orderGenerator.generate(o -> o.orderId(orderId).positions(List.of(position)));
        when(getOrderPort.getById(orderId)).thenReturn(order);

        final var input = new UpdateValidationUseCase.Input(
                storedPositionContext.getValidation().getId(),
                AuthorizationInfo.createCanAccessAll(),
                ExamStatus.CONFORM, 34, "new"
        );

        assertThrows(NoCertificateUploadedException.class, () -> handlerUnderTest.process(input));
    }

    @Test
    void whenCertificateCheckRequiredButCertificateNotUploadedAndDoNotWantToSetToConform_theUpdateValidation() {
        final UUID positionId = UUID.randomUUID();
        final UUID orderId = UUID.randomUUID();
        final var storedPositionContext = storageHelper.store(positionContextGenerator.generate(pc -> pc
                .positionId(positionId)
                .orderId(orderId)
                .validation(validationGenerator.generate(fe -> fe
                        .status(ExamStatus.ONGOING)
                        .certificateRequired(true)
                        .certificateUploaded(false)
                        .comments("old")
                ))
        ));
        final Position position = positionGenerator.generate(p -> p
                .id(positionId)
                .number(1)
        );
        final Order order = orderGenerator.generate(o -> o.orderId(orderId).positions(List.of(position)));
        when(getOrderPort.getById(orderId)).thenReturn(order);

        final var input = new UpdateValidationUseCase.Input(
                storedPositionContext.getValidation().getId(),
                AuthorizationInfo.createCanAccessAll(),
                ExamStatus.ONGOING, 34, "new"
        );

        handlerUnderTest.process(input);

        final var foundValidation = validationRepository.findById(storedPositionContext.getValidation().getId()).orElseThrow();
        assertThat(foundValidation.getStatus()).isEqualTo(input.status());
        assertThat(foundValidation.getComments()).isEqualTo(input.comments());

        verify(publishTransactionalEventsPort).publishValidationUpdatedEvent(any());
    }

    @Test
    void whenValidationDoesNotExist_thenThrowException() {
        final var input = new UpdateValidationUseCase.Input(
                UUID.randomUUID(), AuthorizationInfo.createCanAccessAll(), ExamStatus.CONFORM, 0, null
        );

        assertThrows(Exception.class, () -> handlerUnderTest.process(input));
    }

    @Test
    void whenValidationIsFromDifferentOffice_thenThrowAccessDeniedException() {
        final var positionId = UUID.randomUUID();
        final var orderId = UUID.randomUUID();
        final var storedPositionContext = this.storageHelper.store(this.positionContextGenerator.generate(pc -> pc
                .positionId(positionId)
                .orderId(orderId)
                .controlOffice(ControlOffice.BASC)
                .validation(validationGenerator.generate())
        ));
        final var input = new UpdateValidationUseCase.Input(
                storedPositionContext.getValidation().getId(),
                new AuthorizationInfo(false, List.of(), List.of(Tenant.NE)),
                ExamStatus.NOT_CONFORM, 34, "new"
        );

        assertThrows(AccessDeniedException.class, () -> handlerUnderTest.process(input));
    }

}
