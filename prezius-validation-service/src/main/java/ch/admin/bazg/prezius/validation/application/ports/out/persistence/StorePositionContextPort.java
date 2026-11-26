package ch.admin.bazg.prezius.validation.application.ports.out.persistence;

import ch.admin.bazg.prezius.validation.domain.PositionContext;

public interface StorePositionContextPort {

    PositionContext store(PositionContext positionContext);

}
