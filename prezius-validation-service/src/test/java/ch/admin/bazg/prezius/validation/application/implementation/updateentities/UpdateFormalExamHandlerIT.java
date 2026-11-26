package ch.admin.bazg.prezius.validation.application.implementation.updateentities;

import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;
import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.common.domain.order.Tenant;
import ch.admin.bazg.prezius.validation.application.ports.in.usecase.UpdateFormalExamUseCase;
import ch.admin.bazg.prezius.validation.application.ports.out.external.GetOrderPort;
import ch.admin.bazg.prezius.validation.application.ports.out.messaging.PublishTransactionalEventsPort;
import ch.admin.bazg.prezius.validation.application.service.ComplaintCreationService;
import ch.admin.bazg.prezius.validation.application.service.ComplaintDeletionService;
import ch.admin.bazg.prezius.validation.common.ITBase;
import ch.admin.bazg.prezius.validation.domain.ExamStatus;
import ch.admin.bazg.prezius.validation.domain.exception.FormalExamNotFoundException;
import ch.admin.bazg.prezius.validation.domain.valueobject.Order;
import ch.admin.bazg.prezius.validation.domain.valueobject.Position;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RequiredArgsConstructor(onConstructor = @__(@Autowired))
@Transactional
class UpdateFormalExamHandlerIT extends ITBase {

    private final UpdateFormalExamHandler handlerUnderTest;

    @MockitoBean
    private GetOrderPort getOrderPort;
    @MockitoBean
    private PublishTransactionalEventsPort publishTransactionalEventsPort;
    @MockitoBean
    private ComplaintCreationService complaintCreationService;
    @MockitoBean
    private ComplaintDeletionService complaintDeletionService;

    @Test
    void whenStatusIsNotConform_thenCreateComplaintForPosition() {
        final UUID positionId = UUID.randomUUID();
        final UUID orderId = UUID.randomUUID();
        final var storedPositionContext = storageHelper.store(positionContextGenerator.generate(pc -> pc
                .positionId(positionId)
                .orderId(orderId)
                .formalExam(formalExamGenerator.generate(fe -> fe
                        .status(ExamStatus.ONGOING)
                        .examCount(0)
                        .comments("old")
                ))
        ));
        final UUID formalExamId = storedPositionContext.getFormalExam().getId();
        final Position position = positionGenerator.generate(p -> p
                .id(positionId)
                .responsibilityMark("responsibilityMark")
                .number(1)
        );
        final Order order = orderGenerator.generate(o -> o.orderId(orderId).positions(List.of(position)));
        when(getOrderPort.getById(orderId)).thenReturn(order);

        final var input = new UpdateFormalExamUseCase.Input(
                storedPositionContext.getFormalExam().getId(),
                AuthorizationInfo.createCanAccessAll(),
                ExamStatus.NOT_CONFORM, 34, "new"
        );

        final var result = handlerUnderTest.process(input);

        final var foundFormalExam = formalExamRepository.findById(formalExamId).orElseThrow();
        assertThat(foundFormalExam.getStatus()).isEqualTo(input.status());
        assertThat(foundFormalExam.getExamCount()).isEqualTo(input.examCount());
        assertThat(foundFormalExam.getComments()).isEqualTo(input.comments());

        verify(publishTransactionalEventsPort).publishFormalExamUpdatedEvent(any());
        verify(this.complaintCreationService).createComplaintForPosition(storedPositionContext);
        verify(complaintDeletionService, never()).deleteIfExamsAreConformAndPublishUpdatedEvent(any());

        assertThat(result.formalExam()).isEqualTo(foundFormalExam);
        assertThat(result.positionNumber()).isEqualTo(position.number());
        assertThat(result.responsibilityMark()).isEqualTo(position.responsibilityMark());
        assertThat(result.positionPieceCount()).isEqualTo(position.pieceCount());
    }

    @Test
    void whenStatusIsConform_thenDeleteComplaintForPosition() {
        final UUID positionId = UUID.randomUUID();
        final UUID orderId = UUID.randomUUID();
        final var storedPositionContext = storageHelper.store(positionContextGenerator.generate(pc -> pc
                .positionId(positionId)
                .orderId(orderId)
                .formalExam(formalExamGenerator.generate(fe -> fe
                        .status(ExamStatus.ONGOING)
                        .examCount(0)
                        .comments("old")
                ))
        ));
        final UUID formalExamId = storedPositionContext.getFormalExam().getId();
        final Position position = positionGenerator.generate(p -> p
                .id(positionId)
                .responsibilityMark("responsibilityMark")
                .number(1)
        );
        final Order order = orderGenerator.generate(o -> o.orderId(orderId).positions(List.of(position)));
        when(getOrderPort.getById(orderId)).thenReturn(order);

        final var input = new UpdateFormalExamUseCase.Input(
                storedPositionContext.getFormalExam().getId(),
                AuthorizationInfo.createCanAccessAll(),
                ExamStatus.CONFORM, 34, "new"
        );

        final var result = handlerUnderTest.process(input);

        final var foundFormalExam = formalExamRepository.findById(formalExamId).orElseThrow();
        assertThat(foundFormalExam.getStatus()).isEqualTo(input.status());
        assertThat(foundFormalExam.getExamCount()).isEqualTo(input.examCount());
        assertThat(foundFormalExam.getComments()).isEqualTo(input.comments());

        verify(publishTransactionalEventsPort).publishFormalExamUpdatedEvent(any());
        verify(complaintCreationService, never()).createComplaintForPosition(any());
        verify(complaintDeletionService).deleteIfExamsAreConformAndPublishUpdatedEvent(storedPositionContext);

        assertThat(result.formalExam()).isEqualTo(foundFormalExam);
        assertThat(result.positionNumber()).isEqualTo(position.number());
        assertThat(result.responsibilityMark()).isEqualTo(position.responsibilityMark());
        assertThat(result.positionPieceCount()).isEqualTo(position.pieceCount());
    }

    @Test
    void whenFormalExamDoesNotExist_thenThrowNotFoundException() {
        final var input = new UpdateFormalExamUseCase.Input(
                UUID.randomUUID(), AuthorizationInfo.createCanAccessAll(), ExamStatus.CONFORM, 0, null
        );

        assertThrows(FormalExamNotFoundException.class, () -> handlerUnderTest.process(input));
    }

    @Test
    void whenFormalExamIsFromADifferentOffice_thenThrowAccessDeniedException() {
        final var positionId = UUID.randomUUID();
        final var orderId = UUID.randomUUID();
        final var storedPositionContext = this.storageHelper.store(this.positionContextGenerator.generate(pc -> pc
                .positionId(positionId)
                .orderId(orderId)
                .controlOffice(ControlOffice.BASC)
                .formalExam(formalExamGenerator.generate())
        ));
        final var input = new UpdateFormalExamUseCase.Input(
                storedPositionContext.getFormalExam().getId(),
                new AuthorizationInfo(false, List.of(), List.of(Tenant.NE)),
                ExamStatus.NOT_CONFORM, 34, "new"
        );

        assertThrows(AccessDeniedException.class, () -> handlerUnderTest.process(input));
    }

}
