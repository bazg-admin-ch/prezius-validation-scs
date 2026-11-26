package ch.admin.bazg.prezius.validation.application.ports.out.persistence;

import ch.admin.bazg.prezius.validation.domain.Complaint;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GetComplaintPort {

    Optional<Complaint> findById(UUID id);
    Optional<Complaint> findLastEditedComplaintByOrderBusinessId(String orderBusinessId);
    Optional<Complaint> findLastEditedByOrderId(UUID orderId);
    Optional<Complaint> findByPositionId(UUID positionId);
    List<Complaint> findAllByOrderIdsInAndImmediateCompliance(List<UUID> orderIds, boolean immediateCompliance);

}
