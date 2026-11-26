package ch.admin.bazg.prezius.validation.application.ports.out.external;

import ch.admin.bazg.prezius.validation.domain.valueobject.Order;

import java.util.UUID;

public interface GetOrderPort {

    Order getById(UUID orderId);
}
