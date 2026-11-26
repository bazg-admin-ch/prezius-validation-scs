package ch.admin.bazg.prezius.validation.adapter.in.rest.ui.formalexam;

import ch.admin.bazg.prezius.common.authorization.PreziusAuthorizationService;
import ch.admin.bazg.prezius.validation.application.ports.in.usecase.UpdateFormalExamUseCase;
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

@Tag(name = "Formal exams update API", description = "The API for updating formal exams")
@RestController
@RequestMapping("/api/ui/formalexams")
@RequiredArgsConstructor
class UpdateFormalExamUiRestController {

    private final UpdateFormalExamUseCase updateFormalExamUseCase;
    private final GetFormalExamsResponseMapper getFormalExamsResponseMapper;
    private final UpdateFormalExamRequestMapper updateFormalExamRequestMapper;
    private final PreziusAuthorizationService preziusAuthorizationService;

    @Operation(summary = "Update a formal exam")
    @PreAuthorize("hasRoleForAllPartners('formalexam', 'update')")
    @PutMapping(
            value = "/{id}",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public GetFormalExamResponseDto update(@PathVariable final UUID id, @Valid @RequestBody final FormalExamUpdateDto dto) {
        final var authorizationInfo = preziusAuthorizationService.generateAuthorizationInfo("formalexam", "update");
        final var updateInput = updateFormalExamRequestMapper.toInput(dto, id, authorizationInfo);
        return getFormalExamsResponseMapper.toResponseDto(updateFormalExamUseCase.process(updateInput));
    }
}
