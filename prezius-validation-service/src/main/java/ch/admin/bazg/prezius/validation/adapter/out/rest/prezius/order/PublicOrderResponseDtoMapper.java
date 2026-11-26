package ch.admin.bazg.prezius.validation.adapter.out.rest.prezius.order;

import ch.admin.bazg.prezius.common.dto.HallmarkingOrderPublicRestDto;
import ch.admin.bazg.prezius.common.dto.HallmarkingPositionPublicRestDto;
import ch.admin.bazg.prezius.validation.domain.valueobject.Order;
import ch.admin.bazg.prezius.validation.domain.valueobject.Position;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
interface PublicOrderResponseDtoMapper {

    @Mapping(target = "orderId", source = "id")
    @Mapping(target = "controlOffice", source = "office")
    Order toModel(HallmarkingOrderPublicRestDto hallmarkingOrderPublicRestDto);

    List<Position> toPositionModelList(List<HallmarkingPositionPublicRestDto> hallmarkingPositionPublicRestDtos);

    Position toPositionModel(HallmarkingPositionPublicRestDto hallmarkingPositionPublicRestDto);
}
