package ch.admin.bazg.prezius.validation.adapter.out.rest.prezius.order;

import ch.admin.bazg.prezius.common.dto.HallmarkingPositionPublicRestDto;
import ch.admin.bazg.prezius.common.orderPublicApiClient.PreziusOrderPublicApiClient;
import ch.admin.bazg.prezius.validation.application.ports.out.external.GetPositionPort;
import ch.admin.bazg.prezius.validation.domain.valueobject.Position;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@Profile("!mock-restclient")
@RequiredArgsConstructor
class PositionRestApiAdapter implements GetPositionPort {

    private final PreziusOrderPublicApiClient preziusOrderPublicApiClient;
    private final PublicOrderResponseDtoMapper publicOrderResponseDtoMapper;

    @Override
    @Retryable
    public Position getPositionById(final UUID positionId) {
        final HallmarkingPositionPublicRestDto responseDto = preziusOrderPublicApiClient.fetchHallmarkingPositionById(positionId);
        return publicOrderResponseDtoMapper.toPositionModel(responseDto);
    }
}
