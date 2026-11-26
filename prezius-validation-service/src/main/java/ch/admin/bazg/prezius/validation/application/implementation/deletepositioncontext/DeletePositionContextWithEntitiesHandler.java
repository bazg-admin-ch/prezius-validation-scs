package ch.admin.bazg.prezius.validation.application.implementation.deletepositioncontext;

import ch.admin.bazg.prezius.validation.application.ports.in.usecase.DeletePositionContextWithEntitiesUseCase;
import ch.admin.bazg.prezius.validation.application.ports.out.persistence.DeleteFormalExamPort;
import ch.admin.bazg.prezius.validation.application.ports.out.persistence.DeleteMaterialExamPort;
import ch.admin.bazg.prezius.validation.application.ports.out.persistence.DeletePositionContextPort;
import ch.admin.bazg.prezius.validation.application.ports.out.persistence.DeleteValidationPort;
import ch.admin.bazg.prezius.validation.application.ports.out.persistence.GetPositionContextPort;
import ch.admin.bazg.prezius.validation.application.service.ComplaintDeletionService;
import ch.admin.bazg.prezius.validation.domain.PositionContext;
import ch.admin.bazg.prezius.validation.domain.domainservice.OrderTypeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Transactional
@Component
@RequiredArgsConstructor
@Slf4j
class DeletePositionContextWithEntitiesHandler implements DeletePositionContextWithEntitiesUseCase {

    private final GetPositionContextPort getPositionContextPort;
    private final DeleteFormalExamPort deleteFormalExamPort;
    private final DeleteMaterialExamPort deleteMaterialExamPort;
    private final DeleteValidationPort deleteValidationPort;
    private final ComplaintDeletionService complaintDeletionService;
    private final DeletePositionContextPort deletePositionContextPort;

    @Override
    public void process(final UUID positionId, final String orderType) {
        if(!OrderTypeService.isSupportedOrderType(orderType)) {
            return;
        }
        getPositionContextPort.findByPositionId(positionId).ifPresentOrElse(
                this::deleteEntitiesWithPositionContext,
                () -> deleteEntitiesWithoutPositionContext(positionId)
        );

        log.info("PositionContext and it's subentities for position {} were deleted.", positionId);
    }

    private void deleteEntitiesWithoutPositionContext(final UUID positionId) {
        deleteFormalExamPort.deleteByPositionId(positionId);
        deleteMaterialExamPort.deleteByPositionId(positionId);
        deleteValidationPort.deleteByPositionId(positionId);
        complaintDeletionService.deleteAndPublishUpdatedEvent(positionId);
    }

    private void deleteEntitiesWithPositionContext(final PositionContext positionContext) {
        deleteFormalExamPort.deleteByPositionId(positionContext.getPositionId());
        deleteMaterialExamPort.deleteByPositionId(positionContext.getPositionId());
        deleteValidationPort.deleteByPositionId(positionContext.getPositionId());
        complaintDeletionService.deleteAndPublishUpdatedEvent(positionContext.getPositionId());
        deletePositionContextPort.delete(positionContext.getPositionId());
    }
}
