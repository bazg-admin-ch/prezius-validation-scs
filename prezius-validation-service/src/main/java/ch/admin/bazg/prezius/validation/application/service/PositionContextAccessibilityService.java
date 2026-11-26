package ch.admin.bazg.prezius.validation.application.service;

import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;
import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.validation.application.ports.out.persistence.GetPositionContextPort;
import ch.admin.bazg.prezius.validation.domain.PositionContext;
import ch.admin.bazg.prezius.validation.domain.exception.PositionContextNotFoundException;
import ch.admin.bit.jeap.db.tx.TransactionalReadReplica;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class PositionContextAccessibilityService {

    private final GetPositionContextPort getPositionContextPort;

    @TransactionalReadReplica
    public List<PositionContext> getAccessiblePositionContexts(final UUID orderId, final AuthorizationInfo authorizationInfo) {
        return getPositionContextPort.findAllByOrderId(orderId).stream()
                .filter(pc -> authorizationInfo.isAllowedToAccess(pc.getControlOffice().getTenant(), null))
                .toList();
    }

    @TransactionalReadReplica
    public void validateAccessibility(final PositionContext positionContext, final AuthorizationInfo authorizationInfo) {
        if (positionContext == null) {
            throw new PositionContextNotFoundException("");
        }
        this.isAccessibleOrThrowException(positionContext.getOrderBusinessId(), positionContext.getControlOffice(), authorizationInfo);
    }

    private void isAccessibleOrThrowException(final String orderBusinessId, final ControlOffice retrievedControlOffice, final AuthorizationInfo authorizationInfo) {
        if (!authorizationInfo.isAllowedToAccess(
                retrievedControlOffice.getTenant(),
                null, null)) {
            throw new AccessDeniedException("Authenticated user is not allowed to access positionContext with order %s".formatted(orderBusinessId));
        }
    }
}

