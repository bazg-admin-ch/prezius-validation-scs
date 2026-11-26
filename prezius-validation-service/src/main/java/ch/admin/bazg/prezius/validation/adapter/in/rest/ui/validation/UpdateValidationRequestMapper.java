package ch.admin.bazg.prezius.validation.adapter.in.rest.ui.validation;

import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;
import ch.admin.bazg.prezius.validation.application.ports.in.usecase.UpdateValidationUseCase;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.UUID;

@Mapper(componentModel = "spring")
interface UpdateValidationRequestMapper {

    @Mapping(target = "validationId", source = "validationId")
    @Mapping(target = "authorizationInfo", source = "authorizationInfo")
    @Mapping(target = "status", source = "validationUpdateDto.status")
    @Mapping(target = "controlSampleCount", source = "validationUpdateDto.controlSampleCount")
    @Mapping(target = "comments", source = "validationUpdateDto.comments")
    UpdateValidationUseCase.Input toInput(ValidationUpdateDto validationUpdateDto, UUID validationId, AuthorizationInfo authorizationInfo);
}
