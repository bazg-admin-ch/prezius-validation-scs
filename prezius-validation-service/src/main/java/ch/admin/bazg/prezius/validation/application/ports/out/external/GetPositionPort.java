package ch.admin.bazg.prezius.validation.application.ports.out.external;

import ch.admin.bazg.prezius.validation.domain.valueobject.Position;

import java.util.UUID;

public interface GetPositionPort {
    Position getPositionById(UUID positionId);

}
