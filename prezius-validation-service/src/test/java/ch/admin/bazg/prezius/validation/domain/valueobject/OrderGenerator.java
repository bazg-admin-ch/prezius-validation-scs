package ch.admin.bazg.prezius.validation.domain.valueobject;

import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;
import java.util.function.Function;

@Component
public class OrderGenerator {

    private final PositionGenerator positionGenerator = new PositionGenerator();

    public Order generate() {
        return this.generate(null);
    }

    public Order generate(final Function<Order.OrderBuilder, Order.OrderBuilder> decorator) {
        final var order = new Order(
                UUID.randomUUID(), "order-".concat(UUID.randomUUID().toString()),
                ControlOffice.BASC, "100310", null,
                RiskProfile.NO_DATA,
                List.of(positionGenerator.generate())
        );
        if (decorator != null) {
            return decorator.apply(order.toBuilder()).build();
        }
        return order;
    }
}
