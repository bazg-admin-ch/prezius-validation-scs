package ch.admin.bazg.prezius.validation.adapter.out.rest.prezius.order;

import ch.admin.bazg.prezius.common.dto.HallmarkingOrderPublicRestDto;
import ch.admin.bazg.prezius.common.orderPublicApiClient.PreziusOrderPublicApiClient;
import ch.admin.bazg.prezius.validation.application.ports.out.external.GetOrderPort;
import ch.admin.bazg.prezius.validation.domain.valueobject.Order;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@Profile("!mock-restclient")
@RequiredArgsConstructor
class OrderRestApiAdapter implements GetOrderPort {

    private final PreziusOrderPublicApiClient preziusOrderPublicApiClient;
    private final PublicOrderResponseDtoMapper publicOrderResponseDtoMapper;

    @Override
    @Retryable
    public Order getById(final UUID orderId) {
        final HallmarkingOrderPublicRestDto responseDto = this.preziusOrderPublicApiClient.fetchHallmarkingOrderById(orderId);
        return publicOrderResponseDtoMapper.toModel(responseDto);
    }
}
