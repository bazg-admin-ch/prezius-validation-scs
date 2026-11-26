package ch.admin.bazg.prezius.validation.adapter.out.jpa;

import ch.admin.bazg.prezius.validation.domain.Validation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ValidationRepository extends JpaRepository<Validation, UUID> {

    @Query("""
        SELECT v FROM Validation v
        WHERE v.positionContext.orderBusinessId = :orderBusinessId
        ORDER BY v.auditMetadata.modifiedDate DESC LIMIT 1
        """)
    Optional<Validation> findLastEditedByOrderBusinessId(@Param("orderBusinessId") String orderBusinessId);

    @Query("""
        SELECT v FROM Validation v
        WHERE v.positionContext.orderId = :orderId
        ORDER BY v.auditMetadata.modifiedDate DESC LIMIT 1
        """)
    Optional<Validation> findLastEditedByOrderId(@Param("orderId") UUID orderId);

    List<Validation> findByPositionContextOrderId(UUID orderId);

    void deleteByPositionContextPositionId(UUID positionId);
}
