package ch.admin.bazg.prezius.validation.application.implementation.getentities;

import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;
import ch.admin.bazg.prezius.validation.application.ports.in.query.GetMaterialExamDetailsQuery;
import ch.admin.bazg.prezius.validation.application.ports.out.external.GetOrderPort;
import ch.admin.bazg.prezius.validation.application.service.PositionContextAccessibilityService;
import ch.admin.bazg.prezius.validation.domain.PositionContext;
import ch.admin.bazg.prezius.validation.domain.valueobject.MaterialExamDetails;
import ch.admin.bazg.prezius.validation.domain.valueobject.Order;
import ch.admin.bazg.prezius.validation.domain.valueobject.Position;
import ch.admin.bazg.prezius.validation.domain.service.MaterialExamRecommendationService;
import ch.admin.bit.jeap.db.tx.TransactionalReadReplica;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@TransactionalReadReplica
class GetMaterialExamDetailsHandler implements GetMaterialExamDetailsQuery {

    private final GetOrderPort getOrderPort;
    private final PositionContextAccessibilityService positionContextAccessibilityService;

    @Override
    public List<MaterialExamDetails> getByOrderId(final UUID orderId, final AuthorizationInfo authorizationInfo) {
        final var foundPositionContexts = positionContextAccessibilityService.getAccessiblePositionContexts(orderId, authorizationInfo);
        if (foundPositionContexts.isEmpty()) {
            return List.of();
        }
        final Order order = getOrderPort.getById(orderId);
        return foundPositionContexts.stream()
                                    .map(positionContext -> resolveMaterialExamDetails(positionContext, order))
                                    .sorted(Comparator.comparingInt(MaterialExamDetails::positionNumber))
                                    .toList();
    }

    private MaterialExamDetails resolveMaterialExamDetails(final PositionContext foundPositionContext, final Order fetchedOrder) {
        final Position position = fetchedOrder.getPositionById(foundPositionContext.getPositionId())
                                              .orElseThrow(() -> new IllegalStateException("No position found for id %s of order %s"
                                                                                                   .formatted(foundPositionContext.getPositionId(),
                                                                                                              foundPositionContext.getOrderBusinessId())));
        final int recommendedScreeningTestCount = MaterialExamRecommendationService.getRecommendedScreeningTestCount(
                position.pieceCount(),
                position.batchCount(),
                fetchedOrder.riskProfile()
                                                                                                                    );
        final int recommendedAnalysisCount = MaterialExamRecommendationService.getRecommendedAnalysisCount(
                position.pieceCount(),
                position.batchCount()
                                                                                                          );
        return MaterialExamDetails.builder()
                                  .materialExam(foundPositionContext.getMaterialExam())
                                  .positionNumber(position.number())
                                  .recommendedAnalysisCount(recommendedAnalysisCount)
                                  .recommendedScreeningTestCount(recommendedScreeningTestCount)
                                  .analysisOrderReference(position.analysisOrderReference())
                                  .build();
    }

}
