package ch.admin.bazg.prezius.validation.adapter.out.jpa;

import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.validation.application.ports.out.persistence.DeletePositionContextPort;
import ch.admin.bazg.prezius.validation.application.ports.out.persistence.GetPositionContextPort;
import ch.admin.bazg.prezius.validation.application.ports.out.persistence.StorePositionContextPort;
import ch.admin.bazg.prezius.validation.domain.PositionContext;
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
class PositionContextJpaAdapter implements GetPositionContextPort, StorePositionContextPort, DeletePositionContextPort {

    private final PositionContextRepository positionContextRepository;

    @Override
    public void delete(final UUID positionId) {
        positionContextRepository.deleteById(positionId);
    }

    @Override
    public PositionContext store(final PositionContext positionContext) {
        if (positionContext.getFormalExam() != null) {
            positionContext.getFormalExam().updatePositionContext(positionContext);
        }
        if (positionContext.getMaterialExam() != null) {
            positionContext.getMaterialExam().updatePositionContext(positionContext);
        }
        if (positionContext.getValidation() != null) {
            positionContext.getValidation().updatePositionContext(positionContext);
        }
        if (positionContext.getComplaint() != null) {
            positionContext.getComplaint().updatePositionContext(positionContext);
        }
        return positionContextRepository.save(positionContext);
    }

    @Override
    @TransactionalReadReplica
    public Optional<PositionContext> findByPositionId(final UUID positionId) {
        return positionContextRepository.findById(positionId);
    }

    @Override
    @TransactionalReadReplica
    public Optional<ControlOffice> findControlOfficeByOrderBusinessId(final String orderBusinessId) {
        return positionContextRepository.findFirstByOrderBusinessId(orderBusinessId)
                .map(PositionContext::getControlOffice);
    }

    @Override
    @TransactionalReadReplica
    public List<PositionContext> findAllByOrderId(final UUID orderId) {
        return positionContextRepository.findByOrderId(orderId);
    }

    @Override
    @TransactionalReadReplica
    public List<PositionContext> findAllByOrderBusinessId(final String orderBusinessId) {
        return positionContextRepository.findByOrderBusinessId(orderBusinessId);
    }
}
