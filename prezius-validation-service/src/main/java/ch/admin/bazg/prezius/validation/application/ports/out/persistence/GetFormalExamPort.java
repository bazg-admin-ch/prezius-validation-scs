package ch.admin.bazg.prezius.validation.application.ports.out.persistence;

import ch.admin.bazg.prezius.validation.domain.FormalExam;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GetFormalExamPort {

    Optional<FormalExam> findById(UUID id);
    Optional<FormalExam> findLastEditedFormalExamByOrderBusinessId(String orderBusinessId);
    Optional<FormalExam> findLastEditedByOrderId(UUID orderId);
    Optional<FormalExam> findByPositionId(UUID positionId);
    List<FormalExam> findAllByOrderId(UUID orderId);
}
