package ch.admin.bazg.prezius.validation.adapter.out.jpa;

import ch.admin.bazg.prezius.validation.domain.Complaint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ComplaintRepository extends JpaRepository<Complaint, UUID> {

    @Query("""
        SELECT c FROM Complaint c
        WHERE c.positionContext.orderBusinessId = :orderBusinessId
        ORDER BY c.auditMetadata.modifiedDate DESC LIMIT 1
        """)
    Optional<Complaint> findLastEditedByOrderBusinessId(@Param("orderBusinessId") String orderBusinessId);

    @Query("""
        SELECT c FROM Complaint c
        WHERE c.positionContext.orderId = :orderId
        ORDER BY c.auditMetadata.modifiedDate DESC LIMIT 1
        """)
    Optional<Complaint> findLastEditedByOrderId(@Param("orderId") UUID orderId);

    List<Complaint> findByPositionContextOrderIdInAndImmediateCompliance(List<UUID> orderIds, boolean immediateCompliance);

    Optional<Complaint> findByPositionContextPositionId(UUID positionId);

}
