package ch.admin.bazg.prezius.validation.application.implementation.order;

import ch.admin.bazg.prezius.validation.application.ports.in.query.GetOrderIdQuery;
import ch.admin.bazg.prezius.validation.application.ports.out.persistence.GetPositionContextPort;
import ch.admin.bazg.prezius.validation.domain.PositionContext;
import ch.admin.bazg.prezius.validation.domain.exception.PositionContextNotFoundException;
import ch.admin.bit.jeap.db.tx.TransactionalReadReplica;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@TransactionalReadReplica
class GetOrderIdHandler implements GetOrderIdQuery {

    private final GetPositionContextPort getPositionContextPort;

    @Override
    @Cacheable("orderIds")
    public UUID getByOrderBusinessId(final String orderBusinessId) {
        return getPositionContextPort.findAllByOrderBusinessId(orderBusinessId)
                .stream()
                .findFirst()
                .map(PositionContext::getOrderId)
                .orElseThrow(() -> new PositionContextNotFoundException(orderBusinessId));
    }
}
