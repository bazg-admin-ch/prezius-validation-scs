package ch.admin.bazg.prezius.validation.adapter.in.rest.ui.materialexam;

import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;
import ch.admin.bazg.prezius.common.authorization.PreziusAuthorizationService;
import ch.admin.bazg.prezius.validation.application.ports.in.query.GetMaterialExamDetailsQuery;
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

@Tag(name = "Get material exams UI API", description = "The UI API for retrieving material exams")
@RestController
@RequestMapping("/api/ui/orders")
@RequiredArgsConstructor
class GetMaterialExamsUiRestController {

    private final PreziusAuthorizationService preziusAuthorizationService;
    private final GetMaterialExamDetailsQuery getMaterialExamDetailsQuery;
    private final GetMaterialExamsResponseMapper getMaterialExamsResponseMapper;

    @Operation(summary = "Get material exams by order id")
    @PreAuthorize("hasRoleForAllPartners('materialexam', 'read')")
    @GetMapping("{orderId}/materialexams")
    public List<GetMaterialExamResponseDto> findAllByOrderId(@PathVariable final UUID orderId) {
        final AuthorizationInfo authorizationInfo = preziusAuthorizationService.generateAuthorizationInfo("materialexam", "read");
        return getMaterialExamsResponseMapper.toResponseDtoList(getMaterialExamDetailsQuery.getByOrderId(orderId, authorizationInfo));
    }

}
