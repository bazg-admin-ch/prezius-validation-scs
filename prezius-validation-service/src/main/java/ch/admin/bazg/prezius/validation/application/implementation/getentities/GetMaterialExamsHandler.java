package ch.admin.bazg.prezius.validation.application.implementation.getentities;

import ch.admin.bazg.prezius.validation.application.ports.in.query.GetMaterialExamsQuery;
import ch.admin.bazg.prezius.validation.application.ports.out.persistence.GetMaterialExamPort;
import ch.admin.bazg.prezius.validation.domain.MaterialExam;
import ch.admin.bit.jeap.db.tx.TransactionalReadReplica;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@TransactionalReadReplica
class GetMaterialExamsHandler implements GetMaterialExamsQuery {

    private final GetMaterialExamPort getMaterialExamPort;

    @Override
    public List<MaterialExam> getByOrderId(final UUID orderId) {
        return getMaterialExamPort.findAllByOrderId(orderId);
    }
}
