package ch.admin.bazg.prezius.validation.application.implementation.updateentities;

import ch.admin.bazg.prezius.validation.application.ports.in.usecase.UpdateCertificateUploadedOnValidationUseCase;
import ch.admin.bazg.prezius.validation.application.ports.out.external.GetPositionPort;
import ch.admin.bazg.prezius.validation.application.ports.out.persistence.GetPositionContextPort;
import ch.admin.bazg.prezius.validation.domain.PositionContext;
import ch.admin.bazg.prezius.validation.domain.Validation;
import ch.admin.bazg.prezius.validation.domain.domainservice.OrderTypeService;
import ch.admin.bazg.prezius.validation.domain.valueobject.Position;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
@Transactional
class UpdateCertificateUploadedOnValidationHandler implements UpdateCertificateUploadedOnValidationUseCase {

    private final GetPositionPort getPositionPort;
    private final GetPositionContextPort getPositionContextPort;

    @Override
    public void process(final UUID positionId, final String orderType) {
        if (!OrderTypeService.isSupportedOrderType(orderType)) {
            return;
        }

        final Optional<PositionContext> positionContextOptional = getPositionContextPort.findByPositionId(positionId);
        if (positionContextOptional.isEmpty()) {
            return;
        }

        final PositionContext positionContext = positionContextOptional.get();
        final Validation validation = positionContext.getValidation();
        final Position position = getPositionPort.getPositionById(positionId);
        validation.updateCertificateUploaded(position.certificateUploaded());
        log.info("Updated validation of position {} and order {} with the following values: certificateUploaded = {}",
                 positionContext.getPositionId(), positionContext.getOrderId(), position.certificateUploaded());
    }

}
