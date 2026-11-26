package ch.admin.bazg.prezius.validation.adapter.in.rest.ui.materialexam;

import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;
import ch.admin.bazg.prezius.validation.application.ports.in.usecase.UpdateMaterialExamUseCase;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.UUID;

@Mapper(componentModel = "spring")
interface UpdateMaterialExamRequestMapper {

    @Mapping(target = "status", source = "materialExamUpdateDto.status")
    @Mapping(target = "screeningTestCount", source = "materialExamUpdateDto.screeningTestCount")
    @Mapping(target = "destructiveAnalysisRequired", source = "materialExamUpdateDto.destructiveAnalysisRequired")
    @Mapping(target = "certificateRequiredByEmployee", source = "materialExamUpdateDto.certificateRequiredByEmployee")
    @Mapping(target = "comments", source = "materialExamUpdateDto.comments")
    UpdateMaterialExamUseCase.Input toInput(MaterialExamUpdateDto materialExamUpdateDto, UUID materialExamId, AuthorizationInfo authorizationInfo);

}
