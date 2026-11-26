package ch.admin.bazg.prezius.validation.application.implementation.updateentities;

import ch.admin.bazg.prezius.validation.application.ports.in.usecase.UpdateValidationUseCase;
import ch.admin.bazg.prezius.validation.application.ports.out.external.GetOrderPort;
import ch.admin.bazg.prezius.validation.application.ports.out.messaging.PublishTransactionalEventsPort;
import ch.admin.bazg.prezius.validation.application.ports.out.persistence.GetValidationPort;
import ch.admin.bazg.prezius.validation.application.service.ComplaintCreationService;
import ch.admin.bazg.prezius.validation.application.service.ComplaintDeletionService;
import ch.admin.bazg.prezius.validation.application.service.PositionContextAccessibilityService;
import ch.admin.bazg.prezius.validation.domain.ExamStatus;
import ch.admin.bazg.prezius.validation.domain.Validation;
import ch.admin.bazg.prezius.validation.domain.valueobject.Order;
import ch.admin.bazg.prezius.validation.domain.valueobject.Position;
import ch.admin.bazg.prezius.validation.domain.valueobject.ValidationDetails;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Transactional
class UpdateValidationHandler implements UpdateValidationUseCase {

    private final PositionContextAccessibilityService positionContextAccessibilityService;
    private final GetOrderPort getOrderPort;
    private final GetValidationPort getValidationPort;
    private final PublishTransactionalEventsPort publishTransactionalEventsPort;
    private final ComplaintCreationService complaintCreationService;
    private final ComplaintDeletionService complaintDeletionService;

    @Override
    public ValidationDetails process(final Input input) {
        final Validation validationToUpdate = getValidationPort.findById(input.validationId())
                                                               .orElseThrow(EntityNotFoundException::new);
        positionContextAccessibilityService.validateAccessibility(validationToUpdate.getPositionContext(), input.authorizationInfo());
        this.validateCertificateStatus(validationToUpdate, input.status());

        validationToUpdate.update(input.controlSampleCount(), input.status(), input.comments());
        createOrDeleteComplaint(validationToUpdate, input.status());
        publishTransactionalEventsPort.publishValidationUpdatedEvent(validationToUpdate);

        final Order foundOrder = getOrderPort.getById(validationToUpdate.getPositionContext().getOrderId());
        final Position relatedPosition = foundOrder.getPositionById(validationToUpdate.getPositionContext().getPositionId())
                                                   .orElseThrow(() -> new IllegalStateException("No position found for id %s of order %s".formatted(
                                                           validationToUpdate.getPositionContext().getPositionId(),
                                                           validationToUpdate.getPositionContext().getOrderBusinessId())));

        return ValidationDetails.builder()
                                .validation(validationToUpdate)
                                .riskProfile(foundOrder.riskProfile())
                                .positionNumber(relatedPosition.number())
                                .analysisOrderReference(relatedPosition.analysisOrderReference())
                                .build();
    }

    private void validateCertificateStatus(final Validation validationToUpdate, final ExamStatus targetStatus) {
        if (validationToUpdate.isCertificateRequired() && !validationToUpdate.isCertificateUploaded() && targetStatus == ExamStatus.CONFORM) {
            throw new NoCertificateUploadedException(
                    validationToUpdate.getPositionContext().getPositionId(),
                    validationToUpdate.getPositionContext().getOrderBusinessId()
                    );
        }
    }

    private void createOrDeleteComplaint(final Validation materialExam, final ExamStatus examStatus) {
        if (examStatus.equals(ExamStatus.NOT_CONFORM)) {
            complaintCreationService.createComplaintForPosition(materialExam.getPositionContext());
        } else if (materialExam.getStatus().equals(ExamStatus.CONFORM)) {
            complaintDeletionService.deleteIfExamsAreConformAndPublishUpdatedEvent(materialExam.getPositionContext());
        }
    }

}
