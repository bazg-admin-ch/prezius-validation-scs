package ch.admin.bazg.prezius.validation.adapter.out.jpa;

import ch.admin.bazg.prezius.validation.application.ports.out.persistence.DeleteMaterialExamPort;
import ch.admin.bazg.prezius.validation.application.ports.out.persistence.GetMaterialExamPort;
import ch.admin.bazg.prezius.validation.application.ports.out.persistence.StoreMaterialExamPort;
import ch.admin.bazg.prezius.validation.domain.MaterialExam;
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
class MaterialExamJpaAdapter implements GetMaterialExamPort, DeleteMaterialExamPort, StoreMaterialExamPort {

    private final MaterialExamRepository repository;

    @Override
    public MaterialExam store(final MaterialExam materialExam) {
        return repository.save(materialExam);
    }

    @Override
    @TransactionalReadReplica
    public Optional<MaterialExam> findById(final UUID id) {
        return repository.findById(id);
    }

    @Override
    @TransactionalReadReplica
    public Optional<MaterialExam> findLastEditedMaterialExamByOrderBusinessId(final String orderBusinessId) {
        return repository.findLastEditedByOrderBusinessId(orderBusinessId);
    }

    @Override
    @TransactionalReadReplica
    public Optional<MaterialExam> findLastEditedByOrderId(final UUID orderId) {
        return repository.findLastEditedByOrderId(orderId);
    }

    @Override
    @TransactionalReadReplica
    public List<MaterialExam> findAllByOrderId(final UUID orderId) {
        return repository.findByPositionContextOrderId(orderId);
    }

    @Override
    @TransactionalReadReplica
    public Optional<MaterialExam> findByPositionId(final UUID positionId) {
        return repository.findByPositionContextPositionId(positionId);
    }

    @Override
    public void deleteByPositionId(final UUID positionId) {
        repository.deleteByPositionContextPositionId(positionId);
    }
}
