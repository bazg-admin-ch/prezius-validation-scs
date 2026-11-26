package ch.admin.bazg.prezius.validation.application.implementation.updateentities;

import ch.admin.bazg.prezius.validation.application.ports.in.usecase.UpdateComplaintUseCase;
import ch.admin.bazg.prezius.validation.application.ports.out.external.GetFileCountPort;
import ch.admin.bazg.prezius.validation.application.ports.out.external.GetOrderPort;
import ch.admin.bazg.prezius.validation.application.ports.out.messaging.SendNotificationPort;
import ch.admin.bazg.prezius.validation.application.ports.out.persistence.GetComplaintPort;
import ch.admin.bazg.prezius.validation.application.ports.out.persistence.StoreComplaintPort;
import ch.admin.bazg.prezius.validation.application.ports.out.messaging.PublishTransactionalEventsPort;
import ch.admin.bazg.prezius.validation.application.service.PositionContextAccessibilityService;
import ch.admin.bazg.prezius.validation.domain.Complaint;
import ch.admin.bazg.prezius.validation.domain.PositionContext;
import ch.admin.bazg.prezius.validation.domain.exception.ComplaintNotFoundException;
import ch.admin.bazg.prezius.validation.domain.valueobject.ComplaintDetails;
import ch.admin.bazg.prezius.validation.domain.valueobject.Order;
import ch.admin.bazg.prezius.validation.domain.valueobject.Position;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Transactional
@Component
@RequiredArgsConstructor
@Slf4j
class UpdateComplaintHandler implements UpdateComplaintUseCase {

    private final GetComplaintPort getComplaintPort;
    private final PositionContextAccessibilityService positionContextAccessibilityService;
    private final GetOrderPort getOrderPort;
    private final StoreComplaintPort storeComplaintPort;
    private final PublishTransactionalEventsPort publishTransactionalEventsPort;
    private final SendNotificationPort sendNotificationPort;
    private final GetFileCountPort getFileCountPort;

    @Override
    public ComplaintDetails process(final Input input) {
        final var complaintToUpdate = getComplaintPort.findById(input.complaintId())
                .orElseThrow(() -> new ComplaintNotFoundException(input.complaintId()));
        positionContextAccessibilityService.validateAccessibility(complaintToUpdate.getPositionContext(), input.authorizationInfo());

        final var foundOrder = getOrderPort.getById(complaintToUpdate.getPositionContext().getOrderId());
        final var relatedPosition = findRelatedPosition(complaintToUpdate.getPositionContext(), foundOrder);
        this.validateContestedBatchAndPieceCount(relatedPosition, input, complaintToUpdate.getPositionContext().getOrderBusinessId());

        complaintToUpdate.update(
                input.immediateCompliance(), input.contestedBatchCount(),
                input.contestedPieceCount(), input.description(),
                input.complaintControlFeeHours()
        );

        storeComplaintPort.store(complaintToUpdate);
        publishTransactionalEventsPort.publishComplaintUpdatedEvent(complaintToUpdate);
        sendNotificationIfImmediateComplianceIsFalse(relatedPosition, foundOrder, input);

        log.info("Updated complaint {} of position {} and order {}",
                complaintToUpdate.getId(), complaintToUpdate.getPositionContext().getPositionId(),
                complaintToUpdate.getPositionContext().getOrderBusinessId());
        return buildComplaintDetails(relatedPosition, complaintToUpdate);
    }

    private Position findRelatedPosition(final PositionContext positionContext, final Order order) {
        return order.getPositionById(positionContext.getPositionId())
                .orElseThrow(() -> new IllegalStateException("No position found for id %s of order %s"
                        .formatted(positionContext.getPositionId(), positionContext.getOrderBusinessId())));
    }

    private void validateContestedBatchAndPieceCount(final Position relatedPosition, final Input input, final String orderBusinessId) {
        if (relatedPosition.batchCount() < input.contestedBatchCount()) {
            throw new InvalidContestedBatchCountException(relatedPosition.id(), orderBusinessId);
        }
        if (relatedPosition.pieceCount() < input.contestedPieceCount()) {
            throw new InvalidContestedPieceCountException(relatedPosition.id(), orderBusinessId);
        }
    }

    private void sendNotificationIfImmediateComplianceIsFalse(
            final Position relatedPosition, final Order order,
            final Input input
    ) {
        if (!input.immediateCompliance()) {
            sendNotificationPort.sendComplaintNotification(
                    order,
                    String.valueOf(relatedPosition.number()),
                    input.description()
            );
        }
    }

    private ComplaintDetails buildComplaintDetails(final Position relatedPosition, final Complaint updatedComplaint) {
        final int fileCount = getFileCountPort.getFileCountForPosition(updatedComplaint.getPositionContext().getPositionId());
        return new ComplaintDetails(
                updatedComplaint,
                relatedPosition.number(),
                updatedComplaint.getPositionContext().getFormalExam().getStatus(),
                updatedComplaint.getPositionContext().getMaterialExam().getStatus(),
                updatedComplaint.getPositionContext().getValidation().getStatus(),
                relatedPosition.batchCount(),
                relatedPosition.pieceCount(),
                fileCount
        );
    }
}
