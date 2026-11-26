package ch.admin.bazg.prezius.validation.adapter.in.rest.ui.formalexam;

import ch.admin.bazg.prezius.common.authorization.PreziusAuthorizationService;
import ch.admin.bazg.prezius.validation.application.ports.in.query.GetFormalExamDetailsQuery;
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

@Tag(name = "Formal exams  API", description = "The API for retrieving formal exams by order id")
@RestController
@RequestMapping("/api/ui/orders")
@RequiredArgsConstructor
class GetFormalExamsUiRestController {

    private final GetFormalExamDetailsQuery getFormalExamDetailsQuery;
    private final GetFormalExamsResponseMapper getFormalExamsResponseMapper;
    private final PreziusAuthorizationService preziusAuthorizationService;

    @Operation(summary = "Get formal exams by order id")
    @PreAuthorize("hasRoleForAllPartners('formalexam', 'read')")
    @GetMapping(path = "/{orderId}/formalexams", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<GetFormalExamResponseDto> findAllByOrderId(@PathVariable final UUID orderId) {
        final var authorizationInfo = preziusAuthorizationService.generateAuthorizationInfo("formalexam", "read");
        return getFormalExamsResponseMapper.toResponseDtoList(getFormalExamDetailsQuery.getByOrderId(orderId, authorizationInfo));
    }
}
