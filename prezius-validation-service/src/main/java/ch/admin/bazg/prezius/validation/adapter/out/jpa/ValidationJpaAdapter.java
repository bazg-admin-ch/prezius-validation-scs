package ch.admin.bazg.prezius.validation.adapter.out.jpa;

import ch.admin.bazg.prezius.validation.application.ports.out.persistence.DeleteValidationPort;
import ch.admin.bazg.prezius.validation.application.ports.out.persistence.GetValidationPort;
import ch.admin.bazg.prezius.validation.application.ports.out.persistence.StoreValidationPort;
import ch.admin.bazg.prezius.validation.domain.Validation;
import ch.admin.bit.jeap.db.tx.TransactionalReadReplica;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Transactional
class ValidationJpaAdapter implements GetValidationPort, DeleteValidationPort, StoreValidationPort {

    private final ValidationRepository repository;

    @Override
    public Validation store(final Validation validation) {
        return repository.save(validation);
    }

    @Override
    @TransactionalReadReplica
    public Optional<Validation> findById(final UUID id) {
        return repository.findById(id);
    }

    @Override
    @TransactionalReadReplica
    public Optional<Validation> findLastEditedByOrderBusinessId(final String orderBusinessId) {
        return repository.findLastEditedByOrderBusinessId(orderBusinessId);
    }

    @Override
    @TransactionalReadReplica
    public Optional<Validation> findLastEditedByOrderId(final UUID orderId) {
        return repository.findLastEditedByOrderId(orderId);
    }

    @Override
    @TransactionalReadReplica
    public List<Validation> findAllByOrderId(final UUID orderId) {
        return repository.findByPositionContextOrderId(orderId);
    }

    @Override
    public void deleteByPositionId(final UUID positionId) {
        repository.deleteByPositionContextPositionId(positionId);
    }
}
