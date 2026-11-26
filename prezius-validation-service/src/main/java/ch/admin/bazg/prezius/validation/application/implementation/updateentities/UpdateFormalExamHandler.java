package ch.admin.bazg.prezius.validation.application.implementation.updateentities;

import ch.admin.bazg.prezius.validation.application.ports.in.usecase.UpdateFormalExamUseCase;
import ch.admin.bazg.prezius.validation.application.ports.out.external.GetOrderPort;
import ch.admin.bazg.prezius.validation.application.ports.out.messaging.PublishTransactionalEventsPort;
import ch.admin.bazg.prezius.validation.application.ports.out.persistence.GetFormalExamPort;
import ch.admin.bazg.prezius.validation.application.ports.out.persistence.StoreFormalExamPort;
import ch.admin.bazg.prezius.validation.application.service.ComplaintCreationService;
import ch.admin.bazg.prezius.validation.application.service.ComplaintDeletionService;
import ch.admin.bazg.prezius.validation.application.service.PositionContextAccessibilityService;
import ch.admin.bazg.prezius.validation.domain.ExamStatus;
import ch.admin.bazg.prezius.validation.domain.FormalExam;
import ch.admin.bazg.prezius.validation.domain.PositionContext;
import ch.admin.bazg.prezius.validation.domain.exception.FormalExamNotFoundException;
import ch.admin.bazg.prezius.validation.domain.valueobject.FormalExamDetails;
import ch.admin.bazg.prezius.validation.domain.valueobject.Position;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Transactional
@Component
@RequiredArgsConstructor
@Slf4j
class UpdateFormalExamHandler implements UpdateFormalExamUseCase {

    private final GetFormalExamPort getFormalExamPort;
    private final StoreFormalExamPort storeFormalExamPort;
    private final PositionContextAccessibilityService positionContextAccessibilityService;
    private final GetOrderPort getOrderPort;
    private final PublishTransactionalEventsPort publishTransactionalEventsPort;
    private final ComplaintCreationService complaintCreationService;
    private final ComplaintDeletionService complaintDeletionService;

    @Override
    public FormalExamDetails process(final Input input) {
        final var formalExamToUpdate = getFormalExamPort.findById(input.formalExamId())
                .orElseThrow(() -> new FormalExamNotFoundException(input.formalExamId()));
        positionContextAccessibilityService.validateAccessibility(formalExamToUpdate.getPositionContext(), input.authorizationInfo());
        final var relatedPosition = findRelatedPosition(formalExamToUpdate.getPositionContext());

        formalExamToUpdate.update(input.examCount(), input.status(), input.comments());
        storeFormalExamPort.store(formalExamToUpdate);

        createOrDeleteComplaint(formalExamToUpdate, input);
        publishTransactionalEventsPort.publishFormalExamUpdatedEvent(formalExamToUpdate);

        log.info("Updated formalExam {} of position {} and order {}",
                formalExamToUpdate.getId(), formalExamToUpdate.getPositionContext().getPositionId(),
                formalExamToUpdate.getPositionContext().getOrderBusinessId());
        return buildFormalExamDetails(relatedPosition, formalExamToUpdate);
    }

    private Position findRelatedPosition(final PositionContext positionContext) {
        final var foundOrder = getOrderPort.getById(positionContext.getOrderId());
        return foundOrder.getPositionById(positionContext.getPositionId())
                .orElseThrow(() -> new IllegalStateException("No position found for id %s of order %s"
                        .formatted(positionContext.getPositionId(), positionContext.getOrderBusinessId())));
    }

    private void createOrDeleteComplaint(final FormalExam formalExam, final Input input) {
        if (input.status().equals(ExamStatus.NOT_CONFORM)) {
            complaintCreationService.createComplaintForPosition(formalExam.getPositionContext());
        } else if (formalExam.getStatus().equals(ExamStatus.CONFORM)) {
            complaintDeletionService.deleteIfExamsAreConformAndPublishUpdatedEvent(formalExam.getPositionContext());
        }
    }

    private FormalExamDetails buildFormalExamDetails(final Position relatedPosition, final FormalExam updatedFormalExam) {
        return new FormalExamDetails(
                updatedFormalExam,
                relatedPosition.number(),
                relatedPosition.responsibilityMark(),
                relatedPosition.pieceCount()
        );
    }
}
