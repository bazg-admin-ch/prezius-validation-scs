package ch.admin.bazg.prezius.validation.application.implementation.getentities;

import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;
import ch.admin.bazg.prezius.validation.application.ports.in.query.GetComplaintsQuery;
import ch.admin.bazg.prezius.validation.application.ports.out.external.GetFileCountPort;
import ch.admin.bazg.prezius.validation.application.ports.out.external.GetOrderPort;
import ch.admin.bazg.prezius.validation.application.service.PositionContextAccessibilityService;
import ch.admin.bazg.prezius.validation.domain.PositionContext;
import ch.admin.bazg.prezius.validation.domain.valueobject.ComplaintDetails;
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
class GetComplaintsHandler implements GetComplaintsQuery {

    private final GetOrderPort getOrderPort;
    private final PositionContextAccessibilityService positionContextAccessibilityService;
    private final GetFileCountPort getFileCountPort;

    @Override
    public List<ComplaintDetails> getByOrderId(final UUID orderId, final AuthorizationInfo authorizationInfo) {
        final var foundPositionContexts = positionContextAccessibilityService.getAccessiblePositionContexts(orderId, authorizationInfo);
        if (foundPositionContexts.isEmpty()) {
            return List.of();
        }
        final Order order = getOrderPort.getById(orderId);
        return foundPositionContexts.stream()
                                    .filter(positionContext -> positionContext.getComplaint() != null)
                                    .map(found -> buildComplaintDetails(found, order))
                                    .sorted(Comparator.comparingInt(ComplaintDetails::positionNumber))
                                    .toList();
    }

    private ComplaintDetails buildComplaintDetails(final PositionContext foundPositionContext, final Order foundOrder) {
        final Position position = foundOrder.getPositionById(foundPositionContext.getPositionId())
                                            .orElseThrow(() -> new IllegalStateException("No position found for id %s of order %s"
                                                                                                 .formatted(foundPositionContext.getPositionId(),
                                                                                                            foundPositionContext.getOrderBusinessId())));
        final int fileCount = getFileCountPort.getFileCountForPosition(foundPositionContext.getPositionId());
        return new ComplaintDetails(
                foundPositionContext.getComplaint(),
                position.number(),
                foundPositionContext.getFormalExam().getStatus(),
                foundPositionContext.getMaterialExam().getStatus(),
                foundPositionContext.getValidation().getStatus(),
                position.batchCount(),
                position.pieceCount(),
                fileCount
        );
    }
}
