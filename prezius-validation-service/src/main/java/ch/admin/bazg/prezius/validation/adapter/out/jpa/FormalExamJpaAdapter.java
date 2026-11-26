package ch.admin.bazg.prezius.validation.adapter.out.jpa;

import ch.admin.bazg.prezius.validation.application.ports.out.persistence.DeleteFormalExamPort;
import ch.admin.bazg.prezius.validation.application.ports.out.persistence.GetFormalExamPort;
import ch.admin.bazg.prezius.validation.application.ports.out.persistence.StoreFormalExamPort;
import ch.admin.bazg.prezius.validation.domain.FormalExam;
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
class FormalExamJpaAdapter implements GetFormalExamPort, DeleteFormalExamPort, StoreFormalExamPort {

    private final FormalExamRepository repository;

    @Override
    @TransactionalReadReplica
    public Optional<FormalExam> findById(final UUID id) {
        return repository.findById(id);
    }

    @Override
    @TransactionalReadReplica
    public Optional<FormalExam> findLastEditedFormalExamByOrderBusinessId(final String orderBusinessId) {
        return repository.findLastEditedByOrderBusinessId(orderBusinessId);
    }

    @Override
    @TransactionalReadReplica
    public Optional<FormalExam> findLastEditedByOrderId(final UUID orderId) {
        return repository.findLastEditedByOrderId(orderId);
    }

    @Override
    @TransactionalReadReplica
    public Optional<FormalExam> findByPositionId(final UUID positionId) {
        return repository.findByPositionContextPositionId(positionId);
    }

    @Override
    @TransactionalReadReplica
    public List<FormalExam> findAllByOrderId(final UUID orderId) {
        return repository.findByPositionContextOrderId(orderId);
    }

    @Override
    public void deleteByPositionId(final UUID positionId) {
        repository.deleteByPositionContextPositionId(positionId);
    }

    @Override
    public FormalExam store(final FormalExam formalExam) {
        return repository.save(formalExam);
    }
}
