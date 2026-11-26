package ch.admin.bazg.prezius.validation.application.implementation.updateentities;

import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;
import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.common.domain.order.Tenant;
import ch.admin.bazg.prezius.validation.application.ports.in.usecase.UpdateMaterialExamUseCase;
import ch.admin.bazg.prezius.validation.application.ports.out.external.GetOrderPort;
import ch.admin.bazg.prezius.validation.application.ports.out.messaging.SendNotificationPort;
import ch.admin.bazg.prezius.validation.application.ports.out.messaging.PublishTransactionalEventsPort;
import ch.admin.bazg.prezius.validation.application.service.ComplaintCreationService;
import ch.admin.bazg.prezius.validation.application.service.ComplaintDeletionService;
import ch.admin.bazg.prezius.validation.common.ITBase;
import ch.admin.bazg.prezius.validation.domain.ExamStatus;
import ch.admin.bazg.prezius.validation.domain.valueobject.Order;
import ch.admin.bazg.prezius.validation.domain.valueobject.Position;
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
class UpdateMaterialExamHandlerIT extends ITBase {

    private final UpdateMaterialExamHandler handlerUnderTest;
    @MockitoBean
    private final GetOrderPort getOrderPort;
    @MockitoBean
    private final SendNotificationPort sendNotificationPort;
    @MockitoBean
    private final PublishTransactionalEventsPort publishTransactionalEventsPort;
    @MockitoBean
    private final ComplaintCreationService complaintCreationService;
    @MockitoBean
    private final ComplaintDeletionService complaintDeletionService;

    @Test
    void whenMaterialExamCertificateIsRequiredByEmployeeAndSetToConform_thenSendNotificationAndSetValidationCertificateRequiredAndLeaveAsNotConform() {
        final UUID positionId = UUID.randomUUID();
        final UUID orderId = UUID.randomUUID();
        final int positionNumber = 77;
        final var orderBusinessId = "ORDER_XYZ";
        final var order = orderGenerator.generate(o ->
                o.orderId(orderId)
                        .positions(List.of(positionGenerator.generate(positionBuilder -> positionBuilder
                                .id(positionId)
                                .number(positionNumber)
                        )))
        );
        when(getOrderPort.getById(orderId)).thenReturn(order);
        final var formalExam = formalExamGenerator.generate(c -> c
                .positionContext(null)
                .status(ExamStatus.ONGOING)
        );
        final var materialExamToUpdate = materialExamGenerator.generate(c -> c
                .positionContext(null)
                .status(ExamStatus.ONGOING)
                .screeningTestCount(0)
                .destructiveAnalysisRequired(true)
                .certificateRequiredByEmployee(false)
                .certificateRequiredBySystem(false)
                .comments(null)
        );
        final var validation = validationGenerator.generate(c -> c
                .positionContext(null)
                .certificateRequired(false)
                .status(ExamStatus.ONGOING)
        );
        final var storedPositionContext = storageHelper.store(positionContextGenerator.generate(pc -> pc
                .positionId(positionId)
                .orderBusinessId(orderBusinessId)
                .orderId(orderId)
                .formalExam(formalExam)
                .materialExam(materialExamToUpdate)
                .validation(validation)
        ));
        final var input = UpdateMaterialExamUseCase.Input.builder()
                .materialExamId(materialExamToUpdate.getId())
                .authorizationInfo(AuthorizationInfo.createCanAccessAll())
                .status(ExamStatus.CONFORM)
                .certificateRequiredByEmployee(true)
                .build();

        final var result = handlerUnderTest.process(input);

        final var foundMaterialExam = materialExamRepository.findById(storedPositionContext.getMaterialExam().getId()).orElseThrow();
        assertThat(foundMaterialExam.getScreeningTestCount()).isEqualTo(input.screeningTestCount());
        assertThat(foundMaterialExam.isDestructiveAnalysisRequired()).isEqualTo(input.destructiveAnalysisRequired());
        assertThat(foundMaterialExam.isCertificateRequiredByEmployee()).isEqualTo(input.certificateRequiredByEmployee());
        assertThat(foundMaterialExam.getStatus()).isEqualTo(input.status());
        assertThat(foundMaterialExam.getComments()).isEqualTo(input.comments());

        assertThat(result.materialExam().getId()).isEqualTo(materialExamToUpdate.getId());
        assertThat(result.positionNumber()).isEqualTo(positionNumber);

        final var foundValidation = validationRepository.findById(storedPositionContext.getValidation().getId()).orElseThrow();
        assertThat(foundValidation.getStatus()).isEqualTo(ExamStatus.ONGOING);
        assertThat(foundValidation.isCertificateRequired()).isTrue();

        verify(sendNotificationPort).sendMaterialCertificateRequiredNotification(order, String.valueOf(positionNumber));
    }

    @Test
    void whenMaterialExamAnalysisCountIsNotZeroAndSetToConformAndValidationIsAlreadyConform_thenSetValidationToNotConform() {
        final UUID positionId = UUID.randomUUID();
        final UUID orderId = UUID.randomUUID();
        final int positionNumber = 77;
        final var orderBusinessId = "ORDER_XYZ";
        final var order = orderGenerator.generate(o ->
                o.orderId(orderId)
                        .positions(List.of(positionGenerator.generate(positionBuilder -> positionBuilder
                                .id(positionId)
                                .number(positionNumber)
                        )))
        );
        when(getOrderPort.getById(orderId)).thenReturn(order);
        final var formalExam = formalExamGenerator.generate(c -> c
                .positionContext(null)
                .status(ExamStatus.ONGOING)
        );
        final var materialExamToUpdate = materialExamGenerator.generate(c -> c
                .positionContext(null)
                .status(ExamStatus.ONGOING)
                .screeningTestCount(0)
                .destructiveAnalysisRequired(true)
                .certificateRequiredByEmployee(false)
                .certificateRequiredBySystem(false)
                .comments(null)
        );
        final var validation = validationGenerator.generate(c -> c
                .positionContext(null)
                .certificateRequired(false)
                .status(ExamStatus.CONFORM)
        );
        final var storedPositionContext = storageHelper.store(positionContextGenerator.generate(pc -> pc
                .positionId(positionId)
                .orderBusinessId(orderBusinessId)
                .orderId(orderId)
                .formalExam(formalExam)
                .materialExam(materialExamToUpdate)
                .validation(validation)
        ));
        final var input = UpdateMaterialExamUseCase.Input.builder()
                .materialExamId(materialExamToUpdate.getId())
                .authorizationInfo(AuthorizationInfo.createCanAccessAll())
                .status(ExamStatus.CONFORM)
                .certificateRequiredByEmployee(false)
                .destructiveAnalysisRequired(true)
                .build();

        final var result = handlerUnderTest.process(input);

        final var foundMaterialExam = materialExamRepository.findById(storedPositionContext.getMaterialExam().getId()).orElseThrow();
        assertThat(foundMaterialExam.getScreeningTestCount()).isEqualTo(input.screeningTestCount());
        assertThat(foundMaterialExam.isDestructiveAnalysisRequired()).isEqualTo(input.destructiveAnalysisRequired());
        assertThat(foundMaterialExam.isCertificateRequiredByEmployee()).isEqualTo(input.certificateRequiredByEmployee());
        assertThat(foundMaterialExam.getStatus()).isEqualTo(input.status());
        assertThat(foundMaterialExam.getComments()).isEqualTo(input.comments());

        assertThat(result.materialExam().getId()).isEqualTo(materialExamToUpdate.getId());
        assertThat(result.positionNumber()).isEqualTo(positionNumber);

        final var foundValidation = validationRepository.findById(storedPositionContext.getValidation().getId()).orElseThrow();
        assertThat(foundValidation.getStatus()).isEqualTo(ExamStatus.ONGOING);
        assertThat(foundValidation.isCertificateRequired()).isFalse();

        verify(publishTransactionalEventsPort).publishValidationUpdatedEvent(any());
        verify(publishTransactionalEventsPort).publishMaterialExamUpdatedEvent(any());
        verify(sendNotificationPort, never()).sendMaterialCertificateRequiredNotification(any(), any());
    }

    @Test
    void whenStatusIsConformAndAnalysisCountIsZeroAndCertificateNotRequired_thenSetValidationToConform() {
        final UUID positionId = UUID.randomUUID();
        final UUID orderId = UUID.randomUUID();
        final var storedPositionContext = storageHelper.store(
                positionContextGenerator.generate(pc -> pc
                        .positionId(positionId)
                        .orderId(orderId)
                        .materialExam(materialExamGenerator.generate(fe -> fe
                                .status(ExamStatus.NOT_CONFORM)
                                .destructiveAnalysisRequired(false)
                                .screeningTestCount(3)
                                .certificateRequiredBySystem(false)
                                .certificateRequiredByEmployee(true)
                                .comments("old")
                        ))
                        .validation(validationGenerator.generate(v -> v
                                .status(ExamStatus.ONGOING)
                                .certificateRequired(true)
                        ))
                ));
        final UUID materialExamId = storedPositionContext.getMaterialExam().getId();
        final Position position = positionGenerator.generate(p -> p
                .id(positionId)
                .responsibilityMark("responsibilityMark")
                .number(1)
        );
        final Order order = orderGenerator.generate(o -> o.orderId(orderId).positions(List.of(position)));
        when(getOrderPort.getById(orderId)).thenReturn(order);

        final var input = UpdateMaterialExamUseCase.Input.builder()
                .materialExamId(materialExamId)
                .status(ExamStatus.CONFORM)
                .authorizationInfo(AuthorizationInfo.createCanAccessAll())
                .screeningTestCount(6)
                .destructiveAnalysisRequired(false)
                .certificateRequiredByEmployee(false)
                .comments("new comment")
                .build();

        handlerUnderTest.process(input);

        final var foundMaterialExam = materialExamRepository.findById(materialExamId).orElseThrow();
        assertThat(foundMaterialExam.getStatus()).isEqualTo(ExamStatus.CONFORM);

        final var foundValidation = validationRepository.findById(storedPositionContext.getValidation().getId()).orElseThrow();
        assertThat(foundValidation.getStatus()).isEqualTo(ExamStatus.CONFORM);
        assertThat(foundValidation.isCertificateRequired()).isFalse();

        verify(publishTransactionalEventsPort).publishMaterialExamUpdatedEvent(any());
        verify(publishTransactionalEventsPort).publishValidationUpdatedEvent(any());
        verify(complaintCreationService, never()).createComplaintForPosition(any());
        verify(complaintDeletionService).deleteIfExamsAreConformAndPublishUpdatedEvent(argThat(argument -> argument.getPositionId().equals(positionId)));
    }

    @Test
    void whenStatusIsConform_thenDeleteComplaintForPosition() {
        final UUID positionId = UUID.randomUUID();
        final UUID orderId = UUID.randomUUID();
        final var storedPositionContext = storageHelper.store(
                positionContextGenerator.generate(pc -> pc
                        .positionId(positionId)
                        .orderId(orderId)
                        .materialExam(materialExamGenerator.generate(fe -> fe
                                .status(ExamStatus.NOT_CONFORM)
                                .destructiveAnalysisRequired(true)
                                .screeningTestCount(3)
                                .comments("old")
                        ))
                ));
        final UUID materialExamId = storedPositionContext.getMaterialExam().getId();
        final Position position = positionGenerator.generate(p -> p
                .id(positionId)
                .responsibilityMark("responsibilityMark")
                .number(1)
        );
        final Order order = orderGenerator.generate(o -> o.orderId(orderId).positions(List.of(position)));
        when(getOrderPort.getById(orderId)).thenReturn(order);

        final var input = UpdateMaterialExamUseCase.Input.builder()
                .materialExamId(materialExamId)
                .status(ExamStatus.CONFORM)
                .authorizationInfo(AuthorizationInfo.createCanAccessAll())
                .screeningTestCount(6)
                .destructiveAnalysisRequired(true)
                .certificateRequiredByEmployee(false)
                .comments("new comment")
                .build();

        handlerUnderTest.process(input);

        final var foundMaterialExam = materialExamRepository.findById(materialExamId).orElseThrow();
        assertThat(foundMaterialExam.getStatus()).isEqualTo(ExamStatus.CONFORM);

        verify(publishTransactionalEventsPort).publishMaterialExamUpdatedEvent(any());
        verify(complaintCreationService, never()).createComplaintForPosition(any());
        verify(complaintDeletionService).deleteIfExamsAreConformAndPublishUpdatedEvent(argThat(argument -> argument.getPositionId().equals(positionId)));
    }

    @Test
    void whenStatusIsNotConform_thenCreateComplaintForPosition() {
        final UUID positionId = UUID.randomUUID();
        final UUID orderId = UUID.randomUUID();
        final var storedPositionContext = storageHelper.store(
                positionContextGenerator.generate(pc -> pc
                        .positionId(positionId)
                        .orderId(orderId)
                        .materialExam(materialExamGenerator.generate(fe -> fe
                                .status(ExamStatus.CONFORM)
                                .destructiveAnalysisRequired(true)
                                .screeningTestCount(3)
                                .comments("old")
                        ))
                ));
        final UUID materialExamId = storedPositionContext.getMaterialExam().getId();
        final Position position = positionGenerator.generate(p -> p
                .id(positionId)
                .responsibilityMark("responsibilityMark")
                .number(1)
        );
        final Order order = orderGenerator.generate(o -> o.orderId(orderId).positions(List.of(position)));
        when(getOrderPort.getById(orderId)).thenReturn(order);

        final var input = UpdateMaterialExamUseCase.Input.builder()
                .materialExamId(materialExamId)
                .status(ExamStatus.NOT_CONFORM)
                .authorizationInfo(AuthorizationInfo.createCanAccessAll())
                .screeningTestCount(6)
                .destructiveAnalysisRequired(true)
                .certificateRequiredByEmployee(false)
                .comments("new comment")
                .build();

        handlerUnderTest.process(input);

        final var foundMaterialExam = materialExamRepository.findById(materialExamId).orElseThrow();
        assertThat(foundMaterialExam.getStatus()).isEqualTo(ExamStatus.NOT_CONFORM);

        verify(publishTransactionalEventsPort).publishMaterialExamUpdatedEvent(any());
        verify(complaintCreationService).createComplaintForPosition(any());
        verify(complaintDeletionService, never()).deleteIfExamsAreConformAndPublishUpdatedEvent(storedPositionContext);
    }

    @Test
    void whenMaterialExamDoesNotExist_thenThrowNotFoundException() {
        final var input = UpdateMaterialExamUseCase.Input.builder()
                .materialExamId(UUID.randomUUID())
                .status(ExamStatus.CONFORM)
                .authorizationInfo(AuthorizationInfo.createCanAccessAll())
                .build();

        assertThrows(Exception.class, () -> handlerUnderTest.process(input));
    }

    @Test
    void whenMaterialExamIsFromDifferentOffice_thenThrowAccessDeniedException() {
        final var positionId = UUID.randomUUID();
        final var orderId = UUID.randomUUID();
        final var storedPositionContext = this.storageHelper.store(this.positionContextGenerator.generate(pc -> pc
                .positionId(positionId)
                .orderId(orderId)
                .controlOffice(ControlOffice.BASC)
                .materialExam(materialExamGenerator.generate())
        ));
        final var input = UpdateMaterialExamUseCase.Input.builder()
                .materialExamId(storedPositionContext.getMaterialExam().getId())
                .status(ExamStatus.CONFORM)
                .authorizationInfo(new AuthorizationInfo(false, List.of(), List.of(Tenant.NE)))
                .build();

        assertThrows(AccessDeniedException.class, () -> handlerUnderTest.process(input));
    }

}
