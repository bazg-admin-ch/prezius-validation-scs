package ch.admin.bazg.prezius.validation.adapter.in.rest.publicapi.formalexam;

import ch.admin.bazg.prezius.validation.application.ports.in.query.GetFormalExamsQuery;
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

@Tag(name = "Get Formal exams public API", description = "The public API for retrieving formal exams by order id")
@RestController
@RequestMapping("/api/public/orders")
@RequiredArgsConstructor
class GetFormalExamsPublicRestController {

    private final GetFormalExamsQuery getFormalExamsQuery;
    private final GetFormalExamsResponsePublicDtoMapper getFormalExamsResponsePublicDtoMapper;

    @Operation(summary = "Get formal exams by order id")
    @PreAuthorize("hasRoleForAllPartners('', 'formalexam', 'read')")
    @GetMapping(path = "/{orderId}/formalexams", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<GetFormalExamResponsePublicDto> findAllByOrderId(@PathVariable final UUID orderId) {
        return getFormalExamsResponsePublicDtoMapper.toResponseDtoList(getFormalExamsQuery.getByOrderId(orderId));
    }
}
