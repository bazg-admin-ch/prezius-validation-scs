package ch.admin.bazg.prezius.validation.application.ports.out.persistence;

import ch.admin.bazg.prezius.validation.domain.MaterialExam;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GetMaterialExamPort {

    Optional<MaterialExam> findById(UUID id);
    Optional<MaterialExam> findLastEditedMaterialExamByOrderBusinessId(String orderBusinessId);
    Optional<MaterialExam> findLastEditedByOrderId(UUID orderId);
    List<MaterialExam> findAllByOrderId(UUID orderId);

    // MARSCHA-2927 Contract: delete this
    Optional<MaterialExam> findByPositionId(UUID positionId);
}
