package ch.admin.bazg.prezius.validation.application.implementation.createentities;

import ch.admin.bazg.prezius.validation.application.ports.in.usecase.CreateEntitiesForOrderUseCase;
import ch.admin.bazg.prezius.validation.application.ports.out.external.GetOrderPort;
import ch.admin.bazg.prezius.validation.application.ports.out.persistence.DeleteFormalExamPort;
import ch.admin.bazg.prezius.validation.application.ports.out.persistence.DeleteMaterialExamPort;
import ch.admin.bazg.prezius.validation.application.ports.out.persistence.DeletePositionContextPort;
import ch.admin.bazg.prezius.validation.application.ports.out.persistence.DeleteValidationPort;
import ch.admin.bazg.prezius.validation.application.ports.out.persistence.GetPositionContextPort;
import ch.admin.bazg.prezius.validation.application.ports.out.persistence.StorePositionContextPort;
import ch.admin.bazg.prezius.validation.domain.FormalExam;
import ch.admin.bazg.prezius.validation.domain.MaterialExam;
import ch.admin.bazg.prezius.validation.domain.PositionContext;
import ch.admin.bazg.prezius.validation.domain.Validation;
import ch.admin.bazg.prezius.validation.domain.domainservice.OrderTypeService;
import ch.admin.bazg.prezius.validation.domain.valueobject.Order;
import ch.admin.bazg.prezius.validation.domain.valueobject.Position;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Component
@Slf4j
@Transactional
class CreateEntitiesForOrderHandler implements CreateEntitiesForOrderUseCase {

    private final GetOrderPort getOrderPort;
    private final StorePositionContextPort storePositionContextPort;
    private final GetPositionContextPort getPositionContextPort;
    private final DeletePositionContextPort deletePositionContextPort;
    private final DeleteValidationPort deleteValidationPort;
    private final DeleteMaterialExamPort deleteMaterialExamPort;
    private final DeleteFormalExamPort deleteFormalExamPort;

    @Override
    public void process(final Input input) {
        if(!OrderTypeService.isSupportedOrderType(input.orderType())) {
            return;
        }

        final Order foundOrder = getOrderPort.getById(input.orderId());
        final var createdPositionContextIds = foundOrder.positions().stream()
                .map(position -> this.createPositionContext(foundOrder, position))
                .map(storePositionContextPort::store)
                .map(PositionContext::getPositionId)
                .toList();

        log.info("FormalExams, MaterialExams and Validations for PositionContexts {} for order {} was saved.",
                createdPositionContextIds,
                foundOrder.orderBusinessId());

    }

    private PositionContext createPositionContext(final Order order, final Position position) {
        getPositionContextPort.findByPositionId(position.id())
                .ifPresent(positionContext -> {
                    deleteFormalExamPort.deleteByPositionId(positionContext.getPositionId());
                    deleteMaterialExamPort.deleteByPositionId(positionContext.getPositionId());
                    deleteValidationPort.deleteByPositionId(positionContext.getPositionId());
                    deletePositionContextPort.delete(positionContext.getPositionId());
                });
        return PositionContext.createNew(
                position.id(), order.orderId(), order.orderBusinessId(),
                order.controlOffice(),
                FormalExam.createNew(),
                MaterialExam.createNew(position.certificateRequiredBySystem()),
                Validation.createNew(position.certificateRequiredBySystem(), position.certificateUploaded())
        );
    }
}
