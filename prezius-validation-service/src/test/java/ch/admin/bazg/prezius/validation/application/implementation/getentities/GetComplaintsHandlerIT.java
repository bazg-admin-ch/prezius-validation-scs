package ch.admin.bazg.prezius.validation.application.implementation.getentities;

import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;
import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.common.domain.order.Tenant;
import ch.admin.bazg.prezius.validation.application.ports.out.external.GetFileCountPort;
import ch.admin.bazg.prezius.validation.application.ports.out.external.GetOrderPort;
import ch.admin.bazg.prezius.validation.common.ITBase;
import ch.admin.bazg.prezius.validation.domain.ExamStatus;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RequiredArgsConstructor(onConstructor = @__(@Autowired))
class GetComplaintsHandlerIT extends ITBase {

    private final GetComplaintsHandler handlerUnderTest;

    @MockitoBean
    private GetOrderPort getOrderPort;
    @MockitoBean
    private GetFileCountPort getFileCountPort;

    @Test
    void getByOrderId_whenComplaintsOfDifferentOrdersExist_thenReturnComplaintOfGivenOrder() {
        final var orderId = UUID.randomUUID();
        final var positionId1 = UUID.randomUUID();
        final var complaint = complaintGenerator.generate();
        final var formalExam = formalExamGenerator.generate(f -> f.status(ExamStatus.CONFORM));
        final var materialExam = materialExamGenerator.generate(m -> m.status(ExamStatus.CONFORM));
        final var validation = validationGenerator.generate(v -> v.status(ExamStatus.CONFORM));
        final var complaintOtherOrder = complaintGenerator.generate();
        final var formalExamOtherOrder = formalExamGenerator.generate(f -> f.status(ExamStatus.NOT_CONFORM));
        final var materialExamOtherOrder = materialExamGenerator.generate(m -> m.status(ExamStatus.NOT_CONFORM));
        final var validationOtherOrder = validationGenerator.generate(v -> v.status(ExamStatus.NOT_CONFORM));
        this.storageHelper.store(this.positionContextGenerator.generate(pc -> pc
                .positionId(positionId1)
                .orderId(orderId)
                .formalExam(formalExam)
                .materialExam(materialExam)
                .validation(validation)
                .complaint(complaint)
        ));
        this.storageHelper.store(this.positionContextGenerator.generate(pc -> pc
                .positionId(UUID.randomUUID())
                .orderId(UUID.randomUUID())
                .formalExam(formalExamOtherOrder)
                .materialExam(materialExamOtherOrder)
                .validation(validationOtherOrder)
                .complaint(complaintOtherOrder)
        ));
        final var position = positionGenerator.generate(p -> p
                .id(positionId1)
                .batchCount(2)
                .pieceCount(5)
                .number(32)
        );
        final var order = orderGenerator.generate(o -> o
                .orderId(orderId)
                .positions(List.of(position))
        );
        final var fileCountForPosition1 = 24;
        when(getOrderPort.getById(orderId)).thenReturn(order);
        when(getFileCountPort.getFileCountForPosition(positionId1)).thenReturn(fileCountForPosition1);

        final var result = handlerUnderTest.getByOrderId(orderId, AuthorizationInfo.createCanAccessAll());

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().complaint().getId()).isEqualTo(complaint.getId());
        assertThat(result.getFirst().formalExamStatus()).isEqualTo(formalExam.getStatus());
        assertThat(result.getFirst().materialExamStatus()).isEqualTo(materialExam.getStatus());
        assertThat(result.getFirst().validationStatus()).isEqualTo(validation.getStatus());
        assertThat(result.getFirst().documentCount()).isEqualTo(fileCountForPosition1);
        assertThat(result.getFirst().positionNumber()).isEqualTo(position.number());
        assertThat(result.getFirst().positionBatchCount()).isEqualTo(position.batchCount());
        assertThat(result.getFirst().positionPieceCount()).isEqualTo(position.pieceCount());
    }

    @Test
    void getByOrderId_whenMultiplePositionsAndOneComplaintExist_thenReturnOneComplaint() {
        final var orderId = UUID.randomUUID();
        final var positionId1 = UUID.randomUUID();
        final var positionId2 = UUID.randomUUID();
        final var complaint = complaintGenerator.generate();
        this.storageHelper.store(this.positionContextGenerator.generate(pc -> pc
                                                                                .positionId(positionId1)
                                                                                .orderId(orderId)
                                                                                .complaint(complaint)
                                                                       ));
        this.storageHelper.store(this.positionContextGenerator.generate(pc -> pc.orderId(orderId).positionId(positionId2)));
        final var position1 = positionGenerator.generate(p -> p
                                                                .id(positionId1)
                                                                .batchCount(2)
                                                                .pieceCount(5)
                                                                .number(32)
                                                       );
        final var position2 = positionGenerator.generate(p -> p
                .id(positionId2)
                .number(2));

        final var order = orderGenerator.generate(o -> o
                                                          .orderId(orderId)
                                                          .positions(List.of(position1, position2))
                                                 );
        final var fileCountForPosition1 = 24;
        when(getOrderPort.getById(orderId)).thenReturn(order);
        when(getFileCountPort.getFileCountForPosition(positionId1)).thenReturn(fileCountForPosition1);

        final var result = handlerUnderTest.getByOrderId(orderId, AuthorizationInfo.createCanAccessAll());

        assertThat(result).hasSize(1);
    }


    @Test
    void getByOrderId_whenOrderHasMultipleComplaints_thenSortByPositionNumber() {
        final var orderId = UUID.randomUUID();
        final var positionId1 = UUID.randomUUID();
        final var positionId2 = UUID.randomUUID();
        final var complaint1 = complaintGenerator.generate();
        final var formalExam1 = formalExamGenerator.generate(f -> f.status(ExamStatus.CONFORM));
        final var materialExam1 = materialExamGenerator.generate(m -> m.status(ExamStatus.CONFORM));
        final var validation1 = validationGenerator.generate(v -> v.status(ExamStatus.CONFORM));
        final var complaint2 = complaintGenerator.generate();
        final var formalExam2 = formalExamGenerator.generate(f -> f.status(ExamStatus.NOT_CONFORM));
        final var materialExam2 = materialExamGenerator.generate(m -> m.status(ExamStatus.NOT_CONFORM));
        final var validation2 = validationGenerator.generate(v -> v.status(ExamStatus.NOT_CONFORM));
        this.storageHelper.store(this.positionContextGenerator.generate(pc -> pc
                .positionId(positionId1)
                .orderId(orderId)
                .formalExam(formalExam1)
                .materialExam(materialExam1)
                .validation(validation1)
                .complaint(complaint1)
        ));
        this.storageHelper.store(this.positionContextGenerator.generate(pc -> pc
                .positionId(positionId2)
                .orderId(orderId)
                .formalExam(formalExam2)
                .materialExam(materialExam2)
                .validation(validation2)
                .complaint(complaint2)
        ));
        final var position1 = positionGenerator.generate(p -> p.id(positionId1).number(2));
        final var position2 = positionGenerator.generate(p -> p.id(positionId2).number(1));
        final var order = orderGenerator.generate(o -> o
                .orderId(orderId)
                .positions(List.of(position1, position2))
        );
        when(getOrderPort.getById(orderId)).thenReturn(order);
        when(getFileCountPort.getFileCountForPosition(any())).thenReturn(1);

        final var result = handlerUnderTest.getByOrderId(orderId, AuthorizationInfo.createCanAccessAll());

        assertThat(result).hasSize(2);
        assertThat(result.getFirst().positionNumber()).isEqualTo(1);
        assertThat(result.get(1).positionNumber()).isEqualTo(2);
        assertThat(result.getFirst().complaint().getPositionContext().getPositionId()).isEqualTo(positionId2);
        assertThat(result.get(1).complaint().getPositionContext().getPositionId()).isEqualTo(positionId1);
    }

    @Test
    void getByOrderId_whenNoComplaintsExistForOrder_thenReturnEmptyListAndDoNotCallUnnecessaryPorts() {
        final var result = handlerUnderTest.getByOrderId(UUID.randomUUID(), AuthorizationInfo.createCanAccessAll());

        assertThat(result).isEmpty();
    }

    @Test
    void getByOrderId_whenComplaintIsFromADifferentOffice_thenReturnEmptyListAndDoNotCallUnnecessaryPorts() {
        final var orderId = UUID.randomUUID();
        this.storageHelper.store(this.positionContextGenerator.generate(pc -> pc
                .orderId(orderId)
                .controlOffice(ControlOffice.BASC)
                .formalExam(formalExamGenerator.generate())
                .materialExam(materialExamGenerator.generate())
                .validation(validationGenerator.generate())
                .complaint(complaintGenerator.generate())
        ));
        final var authInfo = new AuthorizationInfo(false, List.of(), List.of(Tenant.NE));

        final var result = handlerUnderTest.getByOrderId(orderId, authInfo);

        assertThat(result).isEmpty();
        verify(getOrderPort, never()).getById(any());
        verify(getFileCountPort, never()).getFileCountForPosition(any());
    }
}
