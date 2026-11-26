package ch.admin.bazg.prezius.validation.adapter.in.rest.publicapi.validation;

import ch.admin.bazg.prezius.validation.application.ports.in.query.GetValidationsQuery;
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


@Tag(name = "Get Validations Public API", description = "The Public API for retrieving validations")
@RestController
@RequestMapping("/api/public/orders")
@RequiredArgsConstructor
class GetValidationsPublicRestController {

    private final GetValidationsQuery getValidationsQuery;
    private final GetValidationsResponsePublicDtoMapper getValidationsResponsePublicDtoMapper;

    @Operation(summary = "Get validations by order id")
    @GetMapping("/{orderId}/validations")
    @PreAuthorize("hasRoleForAllPartners('', 'formalexam', 'read') && hasRoleForAllPartners('', 'materialexam', 'read')")
    public List<GetValidationResponsePublicDto> findAllByOrderId(@PathVariable final UUID orderId) {
        return getValidationsResponsePublicDtoMapper.toResponseDtoList(getValidationsQuery.getByOrderId(orderId));
    }
}
