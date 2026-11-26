package ch.admin.bazg.prezius.validation.application.implementation.updateentities;

import ch.admin.bazg.prezius.validation.application.ports.in.usecase.UpdateMaterialExamUseCase;
import ch.admin.bazg.prezius.validation.application.ports.out.external.GetOrderPort;
import ch.admin.bazg.prezius.validation.application.ports.out.messaging.SendNotificationPort;
import ch.admin.bazg.prezius.validation.application.ports.out.messaging.PublishTransactionalEventsPort;
import ch.admin.bazg.prezius.validation.application.ports.out.persistence.GetMaterialExamPort;
import ch.admin.bazg.prezius.validation.application.service.ComplaintCreationService;
import ch.admin.bazg.prezius.validation.application.service.ComplaintDeletionService;
import ch.admin.bazg.prezius.validation.application.service.PositionContextAccessibilityService;
import ch.admin.bazg.prezius.validation.domain.ExamStatus;
import ch.admin.bazg.prezius.validation.domain.MaterialExam;
import ch.admin.bazg.prezius.validation.domain.service.MaterialExamRecommendationService;
import ch.admin.bazg.prezius.validation.domain.valueobject.MaterialExamDetails;
import ch.admin.bazg.prezius.validation.domain.valueobject.Order;
import ch.admin.bazg.prezius.validation.domain.valueobject.Position;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
@Transactional
class UpdateMaterialExamHandler implements UpdateMaterialExamUseCase {
    private final GetOrderPort getOrderPort;
    private final PositionContextAccessibilityService positionContextAccessibilityService;
    private final SendNotificationPort sendNotificationPort;
    private final GetMaterialExamPort getMaterialExamPort;
    private final ComplaintCreationService complaintCreationService;
    private final ComplaintDeletionService complaintDeletionService;
    private final PublishTransactionalEventsPort publishTransactionalEventsPort;


    @Override
    public MaterialExamDetails process(final Input input) {
        final MaterialExam materialExamToUpdate = getMaterialExamPort.findById(input.materialExamId())
                                                                     .orElseThrow(EntityNotFoundException::new);
        positionContextAccessibilityService.validateAccessibility(materialExamToUpdate.getPositionContext(), input.authorizationInfo());
        materialExamToUpdate.update(
                input.destructiveAnalysisRequired(),
                input.status(),
                input.certificateRequiredByEmployee(),
                input.screeningTestCount(),
                input.comments()
                                   );

        final Order foundOrder = getOrderPort.getById(materialExamToUpdate.getPositionContext().getOrderId());
        final Position relatedPosition = foundOrder.getPositionById(materialExamToUpdate.getPositionContext().getPositionId())
                                                   .orElseThrow(() -> new IllegalStateException("No position found for id %s of order %s".formatted(
                                                           materialExamToUpdate.getPositionContext().getPositionId(),
                                                           materialExamToUpdate.getPositionContext().getOrderBusinessId())));

        if (input.certificateRequiredByEmployee()) {
            sendNotificationPort.sendMaterialCertificateRequiredNotification(foundOrder, String.valueOf(relatedPosition.number()));
        }
        createOrDeleteComplaint(materialExamToUpdate, input.status());
        this.updateValidationCertificateRequiredAndStatus(materialExamToUpdate);

        publishTransactionalEventsPort.publishMaterialExamUpdatedEvent(materialExamToUpdate);

        final int recommendedScreeningTestCount = MaterialExamRecommendationService.getRecommendedScreeningTestCount(
                relatedPosition.pieceCount(),
                relatedPosition.batchCount(),
                foundOrder.riskProfile());
        final int recommendedAnalysisCount = MaterialExamRecommendationService.getRecommendedAnalysisCount(
                relatedPosition.pieceCount(),
                relatedPosition.batchCount());

        log.info("Updated formalExam of position {} and order {} with the following values: status = {}, screenTestCount = {}, destructiveAnalysisRequired = {} and certificateRequiredByEmployee = {}",
                relatedPosition.id(), materialExamToUpdate.getPositionContext().getOrderBusinessId(), materialExamToUpdate.getStatus().name(),
                materialExamToUpdate.getScreeningTestCount(), input.destructiveAnalysisRequired(),
                materialExamToUpdate.isCertificateRequiredByEmployee());
        return MaterialExamDetails.builder()
                .materialExam(materialExamToUpdate)
                .positionNumber(relatedPosition.number())
                .recommendedAnalysisCount(recommendedAnalysisCount)
                .recommendedScreeningTestCount(recommendedScreeningTestCount)
                                  .build();
    }


    private void createOrDeleteComplaint(final MaterialExam materialExam, final ExamStatus examStatus) {
        if (examStatus.equals(ExamStatus.NOT_CONFORM)) {
            complaintCreationService.createComplaintForPosition(materialExam.getPositionContext());
        } else if (materialExam.getStatus().equals(ExamStatus.CONFORM)) {
            complaintDeletionService.deleteIfExamsAreConformAndPublishUpdatedEvent(materialExam.getPositionContext());
        }
    }

    private void updateValidationCertificateRequiredAndStatus(final MaterialExam updatedMaterialExam) {
        final var validationToUpdate = updatedMaterialExam.getPositionContext().getValidation();
        validationToUpdate.updateCertificateRequiredAndStatus(
                updatedMaterialExam.isCertificateRequired(),
                updatedMaterialExam.isDestructiveAnalysisRequired(),
                updatedMaterialExam.getStatus()
        );
        publishTransactionalEventsPort.publishValidationUpdatedEvent(validationToUpdate);
    }
}
