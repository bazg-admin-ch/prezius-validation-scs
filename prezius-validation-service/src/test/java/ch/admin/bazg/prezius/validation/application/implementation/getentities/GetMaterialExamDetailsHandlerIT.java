package ch.admin.bazg.prezius.validation.application.implementation.getentities;

import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;
import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.common.domain.order.Tenant;
import ch.admin.bazg.prezius.validation.application.ports.out.external.GetOrderPort;
import ch.admin.bazg.prezius.validation.common.ITBase;
import ch.admin.bazg.prezius.validation.domain.ExamStatus;
import ch.admin.bazg.prezius.validation.domain.valueobject.Position;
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

@RequiredArgsConstructor(onConstructor_ = @Autowired)
class GetMaterialExamDetailsHandlerIT extends ITBase {

    private final GetMaterialExamDetailsHandler handlerUnderTest;
    
    @MockitoBean
    private GetOrderPort getOrderPort;


    @Test
    void getByOrderId_whenMaterialExamsOfDifferentOrdersExist_thenReturnMaterialExamOfGivenOrder() {
        final var orderId = UUID.randomUUID();
        final var positionId = UUID.randomUUID();
        final var materialExam = materialExamGenerator.generate(f -> f.status(ExamStatus.ONGOING));
        this.storageHelper.store(this.positionContextGenerator.generate(pc -> pc.positionId(positionId)
                                                                                .orderId(orderId)
                                                                                .materialExam(materialExam)
                                                                       ));
        this.storageHelper.store(this.positionContextGenerator.generate());
        final var position = positionGenerator.generate(p -> p.id(positionId)
                                                              .batchCount(2)
                                                              .pieceCount(200)
                                                              .number(1)
                                                              .analysisOrderReference(new Position.AnalysisOrderReference(
                                                                      UUID.randomUUID(), "analysisId"
                                                              ))
                                                       );
        final var order = orderGenerator.generate(o -> o.orderId(orderId)
                                                        .positions(List.of(position))
                                                 );
        when(getOrderPort.getById(orderId)).thenReturn(order);

        final var result = handlerUnderTest.getByOrderId(orderId, AuthorizationInfo.createCanAccessAll());

        assertThat(result).satisfiesExactly(materialExamDetails -> {
            assertThat(materialExamDetails.materialExam().getId()).isEqualTo(materialExam.getId());
            assertThat(materialExamDetails.positionNumber()).isEqualTo(position.number());
            assertThat(materialExamDetails.analysisOrderReference().orderId()).isEqualTo(position.analysisOrderReference().orderId());
            assertThat(materialExamDetails.analysisOrderReference().orderBusinessId()).isEqualTo(position.analysisOrderReference().orderBusinessId());
        });

    }

    @Test
    void getByOrderId_whenMultipleMaterialExamsExist_thenReturnSortedByPositionNumber() {
        final var orderId = UUID.randomUUID();
        final var positionId1 = UUID.randomUUID();
        final var positionId2 = UUID.randomUUID();
        final var materialExam1 = materialExamGenerator.generate(f -> f.status(ExamStatus.CONFORM));
        final var materialExam2 = materialExamGenerator.generate(f -> f.status(ExamStatus.CONFORM));
        this.storageHelper.store(this.positionContextGenerator.generate(pc -> pc.positionId(positionId1)
                                                                                .orderId(orderId)
                                                                                .materialExam(materialExam1)
                                                                       ));
        this.storageHelper.store(this.positionContextGenerator.generate(pc -> pc.positionId(positionId2)
                                                                                .orderId(orderId)
                                                                                .materialExam(materialExam2)
                                                                       ));
        final var position1 = positionGenerator.generate(p -> p.id(positionId1).number(1));
        final var position2 = positionGenerator.generate(p -> p.id(positionId2).number(2));
        final var order = orderGenerator.generate(o -> o.orderId(orderId)
                                                        .positions(List.of(position1, position2))
                                                 );
        when(getOrderPort.getById(orderId)).thenReturn(order);

        final var result = handlerUnderTest.getByOrderId(orderId, AuthorizationInfo.createCanAccessAll());

        assertThat(result).satisfiesExactly(materialExamDetails -> {
            assertThat(materialExamDetails.materialExam().getId()).isEqualTo(materialExam1.getId());
            assertThat(materialExamDetails.positionNumber()).isEqualTo(1);
        }, materialExamDetails -> {
            assertThat(materialExamDetails.materialExam().getId()).isEqualTo(materialExam2.getId());
            assertThat(materialExamDetails.positionNumber()).isEqualTo(2);
        });

    }

    @Test
    void getByOrderId_whenNoMaterialExamsExist_thenReturnEmptyListAndNeverFetchOrder() {
        final var result = handlerUnderTest.getByOrderId(UUID.randomUUID(), AuthorizationInfo.createCanAccessAll());
        assertThat(result).isEmpty();
        verify(getOrderPort, never()).getById(any());
    }

    @Test
    void getByOrderId_whenComplaintIsFromDifferentTenant_thenReturnEmptyListAndNeverFetchOrder() {
        final var orderId = UUID.randomUUID();
        final var positionId = UUID.randomUUID();
        this.storageHelper.store(this.positionContextGenerator.generate(pc -> pc.positionId(positionId)
                                                                                .orderId(orderId)
                                                                                .controlOffice(ControlOffice.BIEC)
                                                                       ));
        final var authorizationInfoNeTenant = new AuthorizationInfo(false, List.of(), List.of(Tenant.NE));
        final var result = handlerUnderTest.getByOrderId(orderId, authorizationInfoNeTenant);

        assertThat(result).isEmpty();
        verify(getOrderPort, never()).getById(any());
    }
}
