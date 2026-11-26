package ch.admin.bazg.prezius.validation.adapter.in.rest.ui.validation;

import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;
import ch.admin.bazg.prezius.common.authorization.PreziusAuthorizationService;
import ch.admin.bazg.prezius.validation.application.ports.in.usecase.UpdateValidationUseCase;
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

@Tag(name = "Validation Update UI API", description = "The API for updating validations")
@RestController
@RequestMapping("/api/ui/validations")
@RequiredArgsConstructor
class UpdateValidationUiRestController {

    private final UpdateValidationUseCase updateValidationUseCase;
    private final PreziusAuthorizationService preziusAuthorizationService;
    private final GetValidationsResponseMapper getValidationsResponseMapper;
    private final UpdateValidationRequestMapper updateValidationRequestMapper;

    @Operation(summary = "Update a validation")
    @PutMapping(
            value = "/{id}",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRoleForAllPartners('formalexam', 'update') && hasRoleForAllPartners('materialexam', 'update')")
    public GetValidationResponseDto update(@PathVariable final UUID id, @Valid @RequestBody final ValidationUpdateDto dto) {
        final AuthorizationInfo authorizationInfo = preziusAuthorizationService.generateAuthorizationInfo("materialexam", "update");
        return getValidationsResponseMapper.toResponseDto(updateValidationUseCase.process(updateValidationRequestMapper.toInput(dto, id, authorizationInfo)));
    }

}
