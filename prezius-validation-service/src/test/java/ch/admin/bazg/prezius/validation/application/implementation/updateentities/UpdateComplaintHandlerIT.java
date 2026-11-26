package ch.admin.bazg.prezius.validation.application.implementation.updateentities;

import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;
import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.common.domain.order.Tenant;
import ch.admin.bazg.prezius.validation.application.ports.in.usecase.UpdateComplaintUseCase;
import ch.admin.bazg.prezius.validation.application.ports.out.external.GetFileCountPort;
import ch.admin.bazg.prezius.validation.application.ports.out.external.GetOrderPort;
import ch.admin.bazg.prezius.validation.application.ports.out.messaging.SendNotificationPort;
import ch.admin.bazg.prezius.validation.application.ports.out.messaging.PublishTransactionalEventsPort;
import ch.admin.bazg.prezius.validation.common.ITBase;
import ch.admin.bazg.prezius.validation.domain.ExamStatus;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RequiredArgsConstructor(onConstructor = @__(@Autowired))
@Transactional
class UpdateComplaintHandlerIT extends ITBase {

    private final UpdateComplaintHandler handlerUnderTest;

    @MockitoBean
    private GetOrderPort getOrderPort;
    @MockitoBean
    private SendNotificationPort sendNotificationPort;
    @MockitoBean
    private PublishTransactionalEventsPort publishTransactionalEventsPort;
    @MockitoBean
    private GetFileCountPort getFileCountPort;

    @Test
    void whenInputIsValid_thenUpdateComplaint() {
        final var positionId = UUID.randomUUID();
        final var orderId = UUID.randomUUID();
        final var documentFileCount = 4;
        final var storedPositionContext = this.storageHelper.store(this.positionContextGenerator.generate(pc -> pc
                .positionId(positionId)
                .orderId(orderId)
                .formalExam(formalExamGenerator.generate(f -> f.status(ExamStatus.CONFORM)))
                .materialExam(materialExamGenerator.generate(m -> m.status(ExamStatus.CONFORM)))
                .validation(validationGenerator.generate(v -> v.status(ExamStatus.CONFORM)))
                .complaint(complaintGenerator.generate(c -> c
                        .immediateCompliance(true)
                        .contestedPieceCount(3)
                        .contestedBatchCount(3)
                        .description("old")
                        .complaintControlFeeHours(BigDecimal.ONE)
                ))
        ));
        final var input = new UpdateComplaintUseCase.Input(
                storedPositionContext.getComplaint().getId(), AuthorizationInfo.createCanAccessAll(), false,
                1, 2, "new desc",
                BigDecimal.valueOf(2.3)
        );
        final var order = orderGenerator.generate(o -> o
                .orderId(orderId)
                .positions(List.of(positionGenerator.generate(p -> p
                        .id(positionId).batchCount(5).pieceCount(10)
                )))
        );
        when(getOrderPort.getById(orderId)).thenReturn(order);
        when(getFileCountPort.getFileCountForPosition(positionId)).thenReturn(documentFileCount);

        final var result = handlerUnderTest.process(input);

        final var foundUpdatedComplaint = complaintRepository.findById(storedPositionContext.getComplaint().getId()).orElseThrow();
        assertThat(foundUpdatedComplaint.getImmediateCompliance()).isEqualTo(input.immediateCompliance());
        assertThat(foundUpdatedComplaint.getContestedBatchCount()).isEqualTo(input.contestedBatchCount());
        assertThat(foundUpdatedComplaint.getContestedPieceCount()).isEqualTo(input.contestedPieceCount());
        assertThat(foundUpdatedComplaint.getDescription()).isEqualTo(input.description());
        assertThat(foundUpdatedComplaint.getComplaintControlFeeHours().doubleValue()).isEqualTo(2.5);
        assertThat(result.complaint()).isEqualTo(foundUpdatedComplaint);
        assertThat(result.positionNumber()).isEqualTo(order.positions().getFirst().number());
        assertThat(result.formalExamStatus()).isEqualTo(storedPositionContext.getFormalExam().getStatus());
        assertThat(result.materialExamStatus()).isEqualTo(storedPositionContext.getMaterialExam().getStatus());
        assertThat(result.validationStatus()).isEqualTo(storedPositionContext.getValidation().getStatus());
        assertThat(result.positionBatchCount()).isEqualTo(order.positions().getFirst().batchCount());
        assertThat(result.positionPieceCount()).isEqualTo(order.positions().getFirst().pieceCount());
        assertThat(result.documentCount()).isEqualTo(documentFileCount);
        verify(sendNotificationPort).sendComplaintNotification(
                order, String.valueOf(order.positions().getFirst().number()), input.description());
        verify(publishTransactionalEventsPort).publishComplaintUpdatedEvent(storedPositionContext.getComplaint());
    }

    @Test
    void whenContestedBatchCountIsGreaterThanBatchCount_thenThrowException() {
        final var positionId = UUID.randomUUID();
        final var orderId = UUID.randomUUID();
        final var storedPositionContext = storageHelper.store(positionContextGenerator.generate(pc -> pc
                .orderId(orderId)
                .positionId(positionId)
                .complaint(complaintGenerator.generate(c -> c))
        ));
        final var input = new UpdateComplaintUseCase.Input(
                storedPositionContext.getComplaint().getId(), AuthorizationInfo.createCanAccessAll(), true,
                10, 1, "desc",
                BigDecimal.ONE
        );
        final var order = orderGenerator.generate(o -> o
                .orderId(orderId)
                .positions(List.of(positionGenerator.generate(p -> p
                        .id(positionId).batchCount(9).pieceCount(100)
                        )))
        );

        when(this.getOrderPort.getById(order.orderId())).thenReturn(order);

        assertThrows(InvalidContestedBatchCountException.class, () -> handlerUnderTest.process(input));
    }

    @Test
    void whenContestedPieceCountIsGreaterThanPieceCount_thenThrowException() {
        final var positionId = UUID.randomUUID();
        final var orderId = UUID.randomUUID();
        final var storedPositionContext = storageHelper.store(positionContextGenerator.generate(pc -> pc
                .positionId(positionId)
                .orderId(orderId)
                .complaint(complaintGenerator.generate(c -> c))
        ));
        final var input = new UpdateComplaintUseCase.Input(
                storedPositionContext.getComplaint().getId(), AuthorizationInfo.createCanAccessAll(), true,
                1, 21, "desc",
                BigDecimal.ONE
        );
        final var order = orderGenerator.generate(o -> o
                .orderId(orderId)
                .positions(List.of(positionGenerator.generate(p -> p
                        .id(positionId).batchCount(999).pieceCount(20)
                )))
        );

        when(this.getOrderPort.getById(order.orderId())).thenReturn(order);

        assertThrows(InvalidContestedPieceCountException.class, () -> handlerUnderTest.process(input));
    }

    @Test
    void whenImmediateComplianceIsTrue_thenDoNotSendNotification() {
        final var positionId = UUID.randomUUID();
        final var orderId = UUID.randomUUID();
        final var storedPositionContext = this.storageHelper.store(this.positionContextGenerator.generate(pc -> pc
                .positionId(positionId)
                .orderId(orderId)
                .formalExam(formalExamGenerator.generate())
                .materialExam(materialExamGenerator.generate())
                .validation(validationGenerator.generate())
                .complaint(complaintGenerator.generate())
        ));
        final var input = new UpdateComplaintUseCase.Input(
                storedPositionContext.getComplaint().getId(), AuthorizationInfo.createCanAccessAll(), true,
                1, 2, "new desc",
                BigDecimal.valueOf(2.3)
        );
        final var order = orderGenerator.generate(o -> o
                .orderId(orderId)
                .positions(List.of(positionGenerator.generate(p -> p
                        .id(positionId).batchCount(5).pieceCount(10)
                )))
        );
        when(getOrderPort.getById(orderId)).thenReturn(order);
        when(getFileCountPort.getFileCountForPosition(positionId)).thenReturn(3);

        final var result = handlerUnderTest.process(input);

        final var foundUpdatedComplaint = complaintRepository.findById(storedPositionContext.getComplaint().getId()).orElseThrow();
        assertThat(foundUpdatedComplaint).isNotNull();
        assertThat(result).isNotNull();
        verify(sendNotificationPort, never()).sendComplaintNotification(
                order, String.valueOf(order.positions().getFirst().number()), input.description());
    }

    @Test
    void whenComplaintIsFromADifferentOffice_thenThrowAccessDeniedException() {
        final var positionId = UUID.randomUUID();
        final var orderId = UUID.randomUUID();
        final var storedPositionContext = this.storageHelper.store(this.positionContextGenerator.generate(pc -> pc
                .positionId(positionId)
                .orderId(orderId)
                .controlOffice(ControlOffice.BASC)
                .complaint(complaintGenerator.generate())
        ));
        final var input = new UpdateComplaintUseCase.Input(
                storedPositionContext.getComplaint().getId(), new AuthorizationInfo(false, List.of(), List.of(Tenant.NE)), false,
                1, 2, "desc",
                BigDecimal.ONE
        );

        assertThrows(AccessDeniedException.class, () -> handlerUnderTest.process(input));
    }

}