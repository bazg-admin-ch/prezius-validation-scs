package ch.admin.bazg.prezius.validation.adapter.in.rest.publicapi.audit;

import ch.admin.bazg.prezius.validation.application.ports.in.query.GetLastEditedEntitiesQuery;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Audit Public API", description = "The public API for getting audit information")
@RestController
@RequestMapping("/api/public/validations")
@RequiredArgsConstructor
@Deprecated(forRemoval = true)
// still used by order-scs
// remove this deprecated controller as soon as all consumers have migrated to GET //api/public/v2/orders/{orderId}/modifications
class GetLastValidationModificationPublicRestController {

    private final GetLastEditedEntitiesQuery getLastEditedEntitiesQuery;
    private final ValidationAuditPublicRestDtoMapper mapper;

    @Operation(
            summary = "Return the most recent audit record among validation, formalExam, materialExam and complaint rows with the given orderBusinessId",
            responses = @ApiResponse(responseCode = "200", description = "Success")
    )
    @GetMapping(value = "/{orderBusinessId}/modifications", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRoleForAllPartners('', 'formalexam', 'read') && hasRoleForAllPartners('', 'materialexam', 'read') && hasRoleForAllPartners('', 'complaint', 'read') ")
    public ResponseEntity<ValidationAuditPublicRestDto> getRecentAuditData(@PathVariable("orderBusinessId") final String orderBusinessId) {
        final var output = getLastEditedEntitiesQuery.get(orderBusinessId);
        final ValidationAuditPublicRestDto auditPublicDtos = mapper.toRestDto(output);
        return auditPublicDtos != null ? ResponseEntity.ok(auditPublicDtos) : ResponseEntity.notFound().build();
    }

}
