package ch.admin.bazg.prezius.validation.adapter.out.jpa;

import ch.admin.bazg.prezius.validation.domain.MaterialExam;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface MaterialExamRepository extends JpaRepository<MaterialExam, UUID> {

    @Query("""
        SELECT me FROM MaterialExam me
        WHERE me.positionContext.orderBusinessId = :orderBusinessId
        ORDER BY me.auditMetadata.modifiedDate DESC LIMIT 1
        """)
    Optional<MaterialExam> findLastEditedByOrderBusinessId(@Param("orderBusinessId") String orderBusinessId);

    @Query("""
        SELECT me FROM MaterialExam me
        WHERE me.positionContext.orderId = :orderId
        ORDER BY me.auditMetadata.modifiedDate DESC LIMIT 1
        """)
    Optional<MaterialExam> findLastEditedByOrderId(@Param("orderId") UUID orderId);

    List<MaterialExam> findByPositionContextOrderId(UUID orderId);

    Optional<MaterialExam> findByPositionContextPositionId(UUID positionId);

    void deleteByPositionContextPositionId(UUID positionId);
}
