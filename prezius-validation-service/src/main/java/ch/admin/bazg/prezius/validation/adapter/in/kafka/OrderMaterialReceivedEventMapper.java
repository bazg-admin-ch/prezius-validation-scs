package ch.admin.bazg.prezius.validation.adapter.in.kafka;

import ch.admin.bazg.prezius.event.v1.PreziusOrderMaterialReceivedEvent;
import ch.admin.bazg.prezius.validation.application.ports.in.usecase.CreateEntitiesForOrderUseCase;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
interface OrderMaterialReceivedEventMapper {

    @Mapping(source = "references.orderReference.orderId", target = "orderId")
    @Mapping(source = "references.orderReference.type", target = "orderType")
    CreateEntitiesForOrderUseCase.Input toInput(PreziusOrderMaterialReceivedEvent event);
}
