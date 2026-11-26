package ch.admin.bazg.prezius.validation.domain.valueobject;

import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.function.Function;

@Component
public class PositionGenerator {

    public Position generate() {
        return this.generate(null);
    }

    public Position generate(final Function<Position.PositionBuilder, Position.PositionBuilder> decorator) {
        final var position = new Position(
                UUID.randomUUID(), 0, "123",
                1, 2, false, false,
                null
        );
        if (decorator != null) {
            return decorator.apply(position.toBuilder()).build();
        }
        return position;
    }
}
