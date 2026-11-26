package ch.admin.bazg.prezius.validation.application.ports.out.persistence;

import java.util.UUID;

public interface DeleteFormalExamPort {

    void deleteByPositionId(UUID positionId);
}
