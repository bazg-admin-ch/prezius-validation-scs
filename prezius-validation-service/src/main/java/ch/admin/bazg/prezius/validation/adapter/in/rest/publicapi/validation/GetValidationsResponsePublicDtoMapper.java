package ch.admin.bazg.prezius.validation.adapter.in.rest.publicapi.validation;

import ch.admin.bazg.prezius.validation.domain.Validation;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
interface GetValidationsResponsePublicDtoMapper {

    @Mapping(target = "positionId", source = "validation.positionContext.positionId")
    GetValidationResponsePublicDto toResponseDto(Validation validation);

    List<GetValidationResponsePublicDto> toResponseDtoList(List<Validation> validations);

}
