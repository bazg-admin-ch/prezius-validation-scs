package ch.admin.bazg.prezius.validation.adapter.out.jpa;

import ch.admin.bazg.prezius.validation.domain.FormalExam;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface FormalExamRepository extends JpaRepository<FormalExam, UUID> {

    @Query("""
        SELECT fe FROM FormalExam fe
        WHERE fe.positionContext.orderBusinessId = :orderBusinessId
        ORDER BY fe.auditMetadata.modifiedDate DESC LIMIT 1
        """)
    Optional<FormalExam> findLastEditedByOrderBusinessId(@Param("orderBusinessId") String orderBusinessId);

    @Query("""
        SELECT fe FROM FormalExam fe
        WHERE fe.positionContext.orderId = :orderId
        ORDER BY fe.auditMetadata.modifiedDate DESC LIMIT 1
        """)
    Optional<FormalExam> findLastEditedByOrderId(@Param("orderId") UUID orderId);

    List<FormalExam> findByPositionContextOrderId(UUID orderId);

    Optional<FormalExam> findByPositionContextPositionId(UUID positionId);

    void deleteByPositionContextPositionId(UUID positionId);
}
