package ch.admin.bazg.prezius.validation.adapter.in.rest.publicapi.materialexam;


import ch.admin.bazg.prezius.validation.application.ports.in.query.GetMaterialExamsQuery;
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

@Tag(name = "Get material exams Public API", description = "The Public API for retrieving material exams")
@RestController
@RequestMapping("/api/public/orders")
@RequiredArgsConstructor
class GetMaterialExamsPublicRestController {

    private final GetMaterialExamsQuery getMaterialExamsQuery;
    private final GetMaterialExamsResponsePublicDtoMapper getMaterialExamsResponsePublicDtoMapper;

    @Operation(summary = "Get material exams by order id")
    @PreAuthorize("hasRoleForAllPartners('', 'materialexam', 'read')")
    @GetMapping("{orderId}/materialexams")
    public List<GetMaterialExamResponsePublicDto> findAllByOrderId(@PathVariable final UUID orderId) {
        return getMaterialExamsResponsePublicDtoMapper.toResponseDtoList(getMaterialExamsQuery.getByOrderId(orderId));
    }
}
