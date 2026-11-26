package ch.admin.bazg.prezius.validation.adapter.in.rest.ui.formalexam;

import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;
import ch.admin.bazg.prezius.validation.application.ports.in.usecase.UpdateFormalExamUseCase;
import org.mapstruct.Mapper;

import java.util.UUID;


@Mapper(componentModel = "spring")
interface UpdateFormalExamRequestMapper {

    UpdateFormalExamUseCase.Input toInput(FormalExamUpdateDto formalExamUpdateDto, UUID formalExamId, AuthorizationInfo authorizationInfo);
}
