package ch.admin.bazg.prezius.validation.application.ports.out.persistence;

import java.util.UUID;

public interface DeleteMaterialExamPort {

    void deleteByPositionId(UUID positionId);
}
