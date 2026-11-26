package ch.admin.bazg.prezius.validation.application.implementation.getentities;

import ch.admin.bazg.prezius.validation.application.ports.in.query.GetPositionIdComplaintsMapQuery;
import ch.admin.bazg.prezius.validation.application.ports.out.persistence.GetPositionContextPort;
import ch.admin.bazg.prezius.validation.domain.PositionContext;
import ch.admin.bit.jeap.db.tx.TransactionalReadReplica;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@TransactionalReadReplica
class GetPositionIdComplaintsMapHandler implements GetPositionIdComplaintsMapQuery {

    private final GetPositionContextPort getPositionContextPort;

    @Override
    public Map<UUID, ComplaintOutputItem> getComplaintsWithPositionId(final UUID orderId) {
        return getPositionContextPort.findAllByOrderId(orderId).stream()
                .filter(positionContext -> positionContext.getComplaint() != null)
                .map(this::mapToOutputItem)
                .collect(Collectors.toMap(
                        item -> item.complaint().getPositionContext().getPositionId(),
                        item -> item));
    }

    private ComplaintOutputItem mapToOutputItem(final PositionContext positionContext) {
        return new ComplaintOutputItem(
                positionContext.getComplaint(),
                positionContext.getFormalExam().getStatus(),
                positionContext.getMaterialExam().getStatus(),
                positionContext.getValidation().getStatus()
        );
    }
}
