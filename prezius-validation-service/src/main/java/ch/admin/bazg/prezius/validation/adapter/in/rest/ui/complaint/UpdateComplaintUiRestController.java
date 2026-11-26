package ch.admin.bazg.prezius.validation.adapter.in.rest.ui.complaint;

import ch.admin.bazg.prezius.common.authorization.PreziusAuthorizationService;
import ch.admin.bazg.prezius.validation.application.ports.in.usecase.UpdateComplaintUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@Tag(name = "Complaints  API", description = "The API for complaints")
@RestController
@RequestMapping("/api/ui/complaints")
@RequiredArgsConstructor
class UpdateComplaintUiRestController {

    private final UpdateComplaintUseCase updateComplaintUseCase;
    private final PreziusAuthorizationService preziusAuthorizationService;
    private final UpdateComplaintRequestMapper requestMapper;
    private final GetComplaintsResponseMapper responseMapper;

    @Operation(summary = "Update a complaint")
    @PreAuthorize("hasRoleForAllPartners('complaint', 'upload')")
    @PutMapping(
            value = "/{complaintId}",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public GetComplaintUiResponseDto update(@PathVariable final UUID complaintId,
                               @Valid @RequestBody final ComplaintUpdateDto complaintUpdateDto
    ) {
        final var input = requestMapper.toInput(
                complaintUpdateDto,
                preziusAuthorizationService.generateAuthorizationInfo("complaint", "upload"),
                complaintId);
        final var complaintDetails = updateComplaintUseCase.process(input);
        return responseMapper.toResponseDto(complaintDetails);
    }
}
