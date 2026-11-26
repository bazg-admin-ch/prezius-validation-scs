package ch.admin.bazg.prezius.validation.adapter.out.jpa;

import ch.admin.bazg.prezius.validation.application.ports.out.persistence.DeleteComplaintPort;
import ch.admin.bazg.prezius.validation.application.ports.out.persistence.GetComplaintPort;
import ch.admin.bazg.prezius.validation.application.ports.out.persistence.StoreComplaintPort;
import ch.admin.bazg.prezius.validation.domain.Complaint;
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
class ComplaintJpaAdapter implements GetComplaintPort, DeleteComplaintPort, StoreComplaintPort {

    private final ComplaintRepository repository;

    @Override
    @TransactionalReadReplica
    public Optional<Complaint> findById(final UUID id) {
        return repository.findById(id);
    }

    @Override
    @TransactionalReadReplica
    public Optional<Complaint> findLastEditedComplaintByOrderBusinessId(final String orderBusinessId) {
        return repository.findLastEditedByOrderBusinessId(orderBusinessId);
    }

    @Override
    @TransactionalReadReplica
    public Optional<Complaint> findLastEditedByOrderId(final UUID orderId) {
        return repository.findLastEditedByOrderId(orderId);
    }

    @Override
    @TransactionalReadReplica
    public Optional<Complaint> findByPositionId(final UUID positionId) {
        return repository.findByPositionContextPositionId(positionId);
    }

    @Override
    @TransactionalReadReplica
    public List<Complaint> findAllByOrderIdsInAndImmediateCompliance(final List<UUID> orderIds, final boolean immediateCompliance) {
        return repository.findByPositionContextOrderIdInAndImmediateCompliance(orderIds, immediateCompliance);
    }

    @Override
    public void deleteById(final UUID id) {
        repository.deleteById(id);
    }

    @Override
    public Complaint store(final Complaint complaint) {
        return repository.save(complaint);
    }
}
