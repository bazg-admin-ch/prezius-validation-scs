package ch.admin.bazg.prezius.validation.application.implementation.getentities;

import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;
import ch.admin.bazg.prezius.validation.application.ports.in.query.GetValidationDetailsQuery;
import ch.admin.bazg.prezius.validation.application.ports.out.external.GetOrderPort;
import ch.admin.bazg.prezius.validation.application.service.PositionContextAccessibilityService;
import ch.admin.bazg.prezius.validation.domain.ExamStatus;
import ch.admin.bazg.prezius.validation.domain.PositionContext;
import ch.admin.bazg.prezius.validation.domain.Validation;
import ch.admin.bazg.prezius.validation.domain.valueobject.Order;
import ch.admin.bazg.prezius.validation.domain.valueobject.Position;
import ch.admin.bazg.prezius.validation.domain.valueobject.ValidationDetails;
import ch.admin.bit.jeap.db.tx.TransactionalReadReplica;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@TransactionalReadReplica
class GetValidationDetailsHandler implements GetValidationDetailsQuery {

    private final GetOrderPort getOrderPort;
    private final PositionContextAccessibilityService positionContextAccessibilityService;

    @Override
    public List<ValidationDetails> getByOrderId(final UUID orderId, final AuthorizationInfo authorizationInfo) {
        final var foundPositionContexts = positionContextAccessibilityService.getAccessiblePositionContexts(orderId, authorizationInfo);
        if (foundPositionContexts.isEmpty()) {
            return List.of();
        }
        final Order order = getOrderPort.getById(orderId);
        return foundPositionContexts.stream()
                                    .map(positionContext -> resolveValidationDetails(positionContext, order))
                                    .filter(this::conformNotSetBySystem)
                                    .sorted(Comparator.comparingInt(ValidationDetails::positionNumber))
                                    .toList();
    }

    private ValidationDetails resolveValidationDetails(final PositionContext foundPositionContext, final Order fetchedOrder) {
        final Position position = fetchedOrder.getPositionById(foundPositionContext.getPositionId())
                                              .orElseThrow(() -> new IllegalStateException("No position found for id %s of order %s"
                                                                                                   .formatted(foundPositionContext.getPositionId(),
                                                                                                              foundPositionContext.getOrderBusinessId())));
        return ValidationDetails.builder()
                                .validation(foundPositionContext.getValidation())
                                .riskProfile(fetchedOrder.riskProfile())
                                .positionNumber(position.number())
                                .analysisOrderReference(position.analysisOrderReference())
                                .build();
    }

    private boolean conformNotSetBySystem(final ValidationDetails validationDetails) {
        final Validation validation = validationDetails.validation();
        final boolean destructiveAnalysisRequired = validation.getPositionContext().getMaterialExam().isDestructiveAnalysisRequired();
        return validation.getStatus() != ExamStatus.CONFORM || (destructiveAnalysisRequired || validation.isCertificateRequired());
    }

}
