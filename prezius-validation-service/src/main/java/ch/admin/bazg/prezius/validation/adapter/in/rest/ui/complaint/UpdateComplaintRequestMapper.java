package ch.admin.bazg.prezius.validation.adapter.in.rest.ui.complaint;

import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;
import ch.admin.bazg.prezius.validation.application.ports.in.usecase.UpdateComplaintUseCase;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper(componentModel = "spring")
interface UpdateComplaintRequestMapper {

    UpdateComplaintUseCase.Input toInput(ComplaintUpdateDto complaintUpdateDto, AuthorizationInfo authorizationInfo, UUID complaintId);
}
