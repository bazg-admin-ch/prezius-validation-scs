package ch.admin.bazg.prezius.validation.application.implementation.getentities;

import ch.admin.bazg.prezius.validation.application.ports.in.query.GetContestedPieceCountQuery;
import ch.admin.bazg.prezius.validation.application.ports.out.persistence.GetComplaintPort;
import ch.admin.bazg.prezius.validation.domain.Complaint;
import ch.admin.bit.jeap.db.tx.TransactionalReadReplica;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@TransactionalReadReplica
class GetContestedPieceCountHandler implements GetContestedPieceCountQuery {

    private final GetComplaintPort getComplaintPort;

    @Override
    public int get(final List<UUID> orderIds) {
        return getComplaintPort.findAllByOrderIdsInAndImmediateCompliance(orderIds, false)
                .stream()
                .filter(complaint -> complaint.getContestedPieceCount() != null)
                .mapToInt(Complaint::getContestedPieceCount)
                .sum();
    }
}
