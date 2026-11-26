package ch.admin.bazg.prezius.validation.application.implementation.getentities;

import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;
import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.common.domain.order.Tenant;
import ch.admin.bazg.prezius.validation.application.ports.out.external.GetOrderPort;
import ch.admin.bazg.prezius.validation.common.ITBase;
import ch.admin.bazg.prezius.validation.domain.ExamStatus;
import ch.admin.bazg.prezius.validation.domain.valueobject.Position;
import ch.admin.bazg.prezius.validation.domain.valueobject.ValidationDetails;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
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
class GetValidationDetailsHandlerIT extends ITBase {

    private final GetValidationDetailsHandler handlerUnderTest;

    @MockitoBean
    private final GetOrderPort getOrderPort;

    @Test
    void getByOrderId_whenValidationsOfDifferentOrdersExist_thenReturnValidationOfGivenOrder() {
        final var orderId = UUID.randomUUID();
        final var positionId = UUID.randomUUID();
        final var validation = validationGenerator.generate(f -> f.status(ExamStatus.ONGOING));
        this.storageHelper.store(this.positionContextGenerator.generate(pc -> pc.positionId(positionId)
                                                                                .orderId(orderId)
                                                                                .validation(validation)
                                                                       ));
        this.storageHelper.store(this.positionContextGenerator.generate());
        final var position = positionGenerator.generate(p -> p
                                                                .id(positionId)
                                                                .batchCount(2)
                                                                .pieceCount(300)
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

        assertThat(result).satisfiesExactly(validationDetails -> {
            assertThat(validationDetails.validation().getId()).isEqualTo(validation.getId());
            assertThat(validationDetails.positionNumber()).isEqualTo(position.number());
            assertThat(validationDetails.riskProfile()).isEqualTo(order.riskProfile());
            assertThat(validationDetails.analysisOrderReference().orderId()).isEqualTo(position.analysisOrderReference().orderId());
            assertThat(validationDetails.analysisOrderReference().orderBusinessId()).isEqualTo(position.analysisOrderReference().orderBusinessId());
        });

    }

    @Test
    void getByOrderId_whenMultipleValidationsExist_thenReturnSortedByPositionNumber() {
        final var orderId = UUID.randomUUID();
        final var positionId1 = UUID.randomUUID();
        final var positionId2 = UUID.randomUUID();
        final var validation1 = validationGenerator.generate(f -> f.status(ExamStatus.ONGOING));
        final var validation2 = validationGenerator.generate(f -> f.status(ExamStatus.ONGOING));
        this.storageHelper.store(this.positionContextGenerator.generate(pc -> pc.positionId(positionId1)
                                                                                .orderId(orderId)
                                                                                .validation(validation1)
                                                                       ));
        this.storageHelper.store(this.positionContextGenerator.generate(pc -> pc.positionId(positionId2)
                                                                                .orderId(orderId)
                                                                                .validation(validation2)
                                                                       ));
        final var position1 = positionGenerator.generate(p -> p.id(positionId1).number(1));
        final var position2 = positionGenerator.generate(p -> p.id(positionId2).number(2));
        final var order = orderGenerator.generate(o -> o.orderId(orderId)
                                                        .positions(List.of(position1, position2))
                                                 );
        when(getOrderPort.getById(orderId)).thenReturn(order);

        final var result = handlerUnderTest.getByOrderId(orderId, AuthorizationInfo.createCanAccessAll());

        assertThat(result).satisfiesExactly(validationDetails -> {
            assertThat(validationDetails.validation().getId()).isEqualTo(validation1.getId());
            assertThat(validationDetails.positionNumber()).isEqualTo(1);
        }, validationDetails -> {
            assertThat(validationDetails.validation().getId()).isEqualTo(validation2.getId());
            assertThat(validationDetails.positionNumber()).isEqualTo(2);
        });

    }

    @Test
    void getByOrderId_whenNoValidationsExist_thenReturnEmptyListAndNeverFetchOrder() {
        final var result = handlerUnderTest.getByOrderId(UUID.randomUUID(), AuthorizationInfo.createCanAccessAll());
        assertThat(result).isEmpty();
        verify(getOrderPort, never()).getById(any());
    }

    @Test
    void getByOrderId_whenValidationIsFromDifferentTenant_thenReturnEmptyListAndNeverFetchOrder() {
        final var orderId = UUID.randomUUID();
        final var positionId = UUID.randomUUID();
        this.storageHelper.store(this.positionContextGenerator.generate(pc -> pc.positionId(positionId)
                                                                                .orderId(orderId)
                                                                                .controlOffice(ControlOffice.NOIC)
                                                                       ));
        final var authorizationInfoNeTenant = new AuthorizationInfo(false, List.of(), List.of(Tenant.NE));
        final var result = handlerUnderTest.getByOrderId(orderId, authorizationInfoNeTenant);

        assertThat(result).isEmpty();
        verify(getOrderPort, never()).getById(any());
    }

    @ParameterizedTest(name = "Validation with status {0} and material to analyse {1} and certificateRequired {2} than return validation 0/1 (false/true): {3}")
    @CsvSource({
            "CONFORM, true, true, 1",
            "CONFORM, true, false, 1",
            "CONFORM, false, true, 1",
            "CONFORM, false, false, 0",  //In this case CONFORM on validation will be set automatically by system
            "ONGOING, true, false, 1",
            "ONGOING, false, true, 1",
            "ONGOING, true, true, 1",
            "ONGOING, false, false, 1",
            "NOT_CONFORM, false, true, 1",
            "NOT_CONFORM, true, false, 1",
            "NOT_CONFORM, true, true, 1",
            "NOT_CONFORM, false, false, 1",
    })
    void getByOrderId_whenCalled_thenReturnValidationConformNotSetBySystem(final ExamStatus validationStatus, final boolean destructiveAnalysisRequired,
                                                                                     final boolean certificateRequired, final int expectedSize) {
        final var orderId = UUID.randomUUID();
        final var positionId = UUID.randomUUID();
        final var validation = validationGenerator.generate(f -> f.status(validationStatus)
                                                                  .certificateRequired(certificateRequired)
                                                           );
        final var materialExam = materialExamGenerator.generate(m -> m.destructiveAnalysisRequired(destructiveAnalysisRequired));
        this.storageHelper.store(this.positionContextGenerator.generate(pc -> pc.positionId(positionId)
                                                                                .orderId(orderId)
                                                                                .validation(validation)
                                                                                .materialExam(materialExam)
                                                                       ));
        final var position = positionGenerator.generate(p -> p.id(positionId)
                                                              .batchCount(2)
                                                              .pieceCount(300)
                                                              .number(1)
                                                       );
        final var order = orderGenerator.generate(o -> o.orderId(orderId)
                                                        .positions(List.of(position))
                                                 );
        when(getOrderPort.getById(orderId)).thenReturn(order);

        final List<ValidationDetails> result = handlerUnderTest.getByOrderId(orderId, AuthorizationInfo.createCanAccessAll());

        assertThat(result).hasSize(expectedSize);
    }
}
