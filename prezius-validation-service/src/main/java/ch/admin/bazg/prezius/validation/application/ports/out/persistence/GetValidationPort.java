package ch.admin.bazg.prezius.validation.application.ports.out.persistence;

import ch.admin.bazg.prezius.validation.domain.Validation;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GetValidationPort {

    Optional<Validation> findById(UUID id);
    Optional<Validation> findLastEditedByOrderBusinessId(String orderBusinessId);
    Optional<Validation> findLastEditedByOrderId(UUID orderId);
    List<Validation> findAllByOrderId(UUID orderId);
}
