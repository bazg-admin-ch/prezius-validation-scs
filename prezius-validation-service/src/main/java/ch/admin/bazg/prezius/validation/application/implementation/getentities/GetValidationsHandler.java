package ch.admin.bazg.prezius.validation.application.implementation.getentities;

import ch.admin.bazg.prezius.validation.application.ports.in.query.GetValidationsQuery;
import ch.admin.bazg.prezius.validation.application.ports.out.persistence.GetValidationPort;
import ch.admin.bazg.prezius.validation.domain.Validation;
import ch.admin.bit.jeap.db.tx.TransactionalReadReplica;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@TransactionalReadReplica
class GetValidationsHandler implements GetValidationsQuery {

    private final GetValidationPort getValidationPort;

    @Override
    public List<Validation> getByOrderId(final UUID orderId) {
        return getValidationPort.findAllByOrderId(orderId);
    }

}
