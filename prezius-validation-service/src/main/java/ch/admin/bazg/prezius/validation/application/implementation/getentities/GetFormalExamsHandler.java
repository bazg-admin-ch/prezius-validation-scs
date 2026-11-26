package ch.admin.bazg.prezius.validation.application.implementation.getentities;

import ch.admin.bazg.prezius.validation.application.ports.in.query.GetFormalExamsQuery;
import ch.admin.bazg.prezius.validation.application.ports.out.persistence.GetFormalExamPort;
import ch.admin.bazg.prezius.validation.domain.FormalExam;
import ch.admin.bit.jeap.db.tx.TransactionalReadReplica;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@TransactionalReadReplica
class GetFormalExamsHandler implements GetFormalExamsQuery {

    private final GetFormalExamPort getFormalExamPort;

    @Override
    public List<FormalExam> getByOrderId(final UUID orderId) {
        return getFormalExamPort.findAllByOrderId(orderId);
    }

}
