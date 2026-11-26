package ch.admin.bazg.prezius.validation.application.ports.out.persistence;

import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.validation.domain.PositionContext;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GetPositionContextPort {

    Optional<PositionContext> findByPositionId(UUID positionId);
    Optional<ControlOffice> findControlOfficeByOrderBusinessId(final String orderBusinessId);
    List<PositionContext> findAllByOrderId(UUID orderId);
    List<PositionContext> findAllByOrderBusinessId(String orderBusinessId);
}
