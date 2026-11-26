package ch.admin.bazg.prezius.validation.adapter.in.rest.ui.complaint;

import ch.admin.bazg.prezius.common.authorization.PreziusAuthorizationService;
import ch.admin.bazg.prezius.validation.application.ports.in.query.GetComplaintsQuery;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@Tag(name = "Complaints  API", description = "The API for complaints")
@RestController
@RequestMapping("/api/ui/orders")
@RequiredArgsConstructor
class GetComplaintsUiRestController {

    private final GetComplaintsResponseMapper getComplaintsResponseMapper;
    private final GetComplaintsQuery getComplaintsQuery;
    private final PreziusAuthorizationService preziusAuthorizationService;

    @Operation(summary = "Get complaints by orderId")
    @PreAuthorize("hasRoleForAllPartners('complaint', 'read')")
    @GetMapping(
            value = "/{orderId}/complaints",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public List<GetComplaintUiResponseDto> findAllByOrderId(@PathVariable final UUID orderId) {
        final var complaintDetails = getComplaintsQuery.getByOrderId(
                orderId,
                preziusAuthorizationService.generateAuthorizationInfo("complaint", "read"));
        return getComplaintsResponseMapper.toResponseDtoList(complaintDetails);
    }
}
