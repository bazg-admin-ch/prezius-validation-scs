package ch.admin.bazg.prezius.validation.application.implementation.getentities;

import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;
import ch.admin.bazg.prezius.validation.application.ports.in.query.GetFormalExamDetailsQuery;
import ch.admin.bazg.prezius.validation.application.ports.out.external.GetOrderPort;
import ch.admin.bazg.prezius.validation.application.service.PositionContextAccessibilityService;
import ch.admin.bazg.prezius.validation.domain.PositionContext;
import ch.admin.bazg.prezius.validation.domain.valueobject.FormalExamDetails;
import ch.admin.bazg.prezius.validation.domain.valueobject.Order;
import ch.admin.bazg.prezius.validation.domain.valueobject.Position;
import ch.admin.bit.jeap.db.tx.TransactionalReadReplica;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@TransactionalReadReplica
class GetFormalExamDetailsHandler implements GetFormalExamDetailsQuery {

    private final PositionContextAccessibilityService positionContextAccessibilityService;
    private final GetOrderPort getOrderPort;


    @Override
    public List<FormalExamDetails> getByOrderId(final UUID orderId, final AuthorizationInfo authorizationInfo) {
        final var foundPositionContexts = positionContextAccessibilityService.getAccessiblePositionContexts(orderId, authorizationInfo);
        if (foundPositionContexts.isEmpty()) {
            return List.of();
        }
        final Order order = getOrderPort.getById(orderId);
        return foundPositionContexts.stream()
                                    .map(foundPositionContext -> resolveFormalExamDetails(foundPositionContext, order))
                                    .sorted(Comparator.comparingInt(FormalExamDetails::positionNumber))
                                    .toList();
    }

    private FormalExamDetails resolveFormalExamDetails(final PositionContext foundPositionContext, final Order fetchedOrder) {
        final Position relatedPosition = fetchedOrder.getPositionById(foundPositionContext.getPositionId())
                                              .orElseThrow(() -> new IllegalStateException("No position found for id %s of order %s"
                                                                                                   .formatted(foundPositionContext.getPositionId(),
                                                                                                              foundPositionContext.getOrderBusinessId())));
        return new FormalExamDetails(
                foundPositionContext.getFormalExam(),
                relatedPosition.number(),
                relatedPosition.responsibilityMark(),
                relatedPosition.pieceCount()
        );
    }

}
