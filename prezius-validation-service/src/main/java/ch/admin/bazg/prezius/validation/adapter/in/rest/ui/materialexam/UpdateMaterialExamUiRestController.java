package ch.admin.bazg.prezius.validation.adapter.in.rest.ui.materialexam;

import ch.admin.bazg.prezius.common.authorization.PreziusAuthorizationService;
import ch.admin.bazg.prezius.validation.application.ports.in.usecase.UpdateMaterialExamUseCase;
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

@Tag(name = "Material exams update UI API", description = "The API for updating material exams")
@RestController
@RequestMapping("/api/ui/materialexams")
@RequiredArgsConstructor
class UpdateMaterialExamUiRestController {

    private final UpdateMaterialExamUseCase updateMaterialExamUseCase;
    private final UpdateMaterialExamRequestMapper updateMaterialExamRequestMapper;
    private final PreziusAuthorizationService preziusAuthorizationService;
    private final GetMaterialExamsResponseMapper getMaterialExamsResponseMapper;

    @Operation(summary = "Update a material exam")
    @PreAuthorize("hasRoleForAllPartners('materialexam', 'update')")
    @PutMapping(
            value = "/{id}",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public GetMaterialExamResponseDto update(@PathVariable final UUID id, @Valid @RequestBody final MaterialExamUpdateDto dto) {
        final var authorizationInfo = preziusAuthorizationService.generateAuthorizationInfo("materialexam", "update");
        return getMaterialExamsResponseMapper.toResponseDto(updateMaterialExamUseCase.process(updateMaterialExamRequestMapper.toInput(dto, id, authorizationInfo)));
    }

}
