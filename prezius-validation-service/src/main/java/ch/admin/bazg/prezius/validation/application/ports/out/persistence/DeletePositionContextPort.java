package ch.admin.bazg.prezius.validation.application.ports.out.persistence;

import java.util.UUID;

public interface DeletePositionContextPort {

    void delete(UUID positionId);
}
