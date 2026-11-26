package ch.admin.bazg.prezius.validation.adapter.in.rest.ui.validation;


import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;
import ch.admin.bazg.prezius.common.authorization.PreziusAuthorizationService;
import ch.admin.bazg.prezius.validation.application.ports.in.query.GetValidationDetailsQuery;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@Tag(name = "Get Validation UI API", description = "The UI API for retrieving validations")
@RestController
@RequestMapping("/api/ui/orders")
@RequiredArgsConstructor
class GetValidationsUiRestController {

    private final PreziusAuthorizationService preziusAuthorizationService;
    private final GetValidationDetailsQuery getValidationDetailsQuery;
    private final GetValidationsResponseMapper getValidationsResponseMapper;

    @Operation(summary = "Get validations by order id")
    @GetMapping("/{orderId}/validations")
    @PreAuthorize("hasRoleForAllPartners('formalexam', 'read') && hasRoleForAllPartners('materialexam', 'read')")
    public List<GetValidationResponseDto> findAllByOrderId(@PathVariable final UUID orderId) {
        final AuthorizationInfo authorizationInfo = preziusAuthorizationService.generateAuthorizationInfo("materialexam", "read");
        return getValidationsResponseMapper.toResponseDtoList(getValidationDetailsQuery.getByOrderId(orderId, authorizationInfo));
    }


}
