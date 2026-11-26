package ch.admin.bazg.prezius.validation.domain.valueobject;

import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import lombok.Builder;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Builder(toBuilder = true)
public record Order(
        UUID orderId,
        String orderBusinessId,
        ControlOffice controlOffice,
        String businessPartnerId,
        String intermediaryBusinessPartnerId,
        RiskProfile riskProfile,
        List<Position> positions
) {

    public Optional<Position> getPositionById(final UUID positionId) {
        return positions.stream()
                .filter(p -> p.id().equals(positionId))
                .findFirst();
    }
}
