package ch.admin.bazg.prezius.validation.adapter.out.jpa;

import ch.admin.bazg.prezius.validation.domain.PositionContext;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PositionContextRepository extends JpaRepository<PositionContext, UUID> {

    List<PositionContext> findByOrderId(UUID orderId);
    List<PositionContext> findByOrderBusinessId(String orderBusinessId);
    Optional<PositionContext> findFirstByOrderBusinessId(String orderBusinessId);

}