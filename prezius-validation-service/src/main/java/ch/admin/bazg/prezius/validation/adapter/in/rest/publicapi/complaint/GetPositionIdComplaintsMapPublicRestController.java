package ch.admin.bazg.prezius.validation.adapter.in.rest.publicapi.complaint;

import ch.admin.bazg.prezius.validation.application.ports.in.query.GetPositionIdComplaintsMapQuery;
import ch.admin.bazg.prezius.validation.domain.ExamStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

@Tag(name = "Complaints Public API", description = "The public API for complaints")
@RestController
@RequestMapping("/api/public")
@RequiredArgsConstructor
class GetPositionIdComplaintsMapPublicRestController {

    private final GetPositionIdComplaintsMapQuery getPositionIdComplaintsMapQuery;
    private final GetComplaintResponseRestDtoMapper responseMapper;

    @Operation(summary = "Get complaints for their positionId by order")
    @PreAuthorize("hasRoleForAllPartners('', 'complaint', 'read')")
    @GetMapping(value = "/orders/v2/{orderId}/complaints", produces = MediaType.APPLICATION_JSON_VALUE)
    public Map<UUID, GetComplaintResponseRestDto> findAllWithPositionIdByOrderId(@PathVariable final UUID orderId) {
        final var resultMap = getPositionIdComplaintsMapQuery.getComplaintsWithPositionId(orderId);
        return responseMapper.toResponseMapDto(resultMap);
    }


    record GetComplaintResponseRestDto(
            UUID complaintId,
            String orderBusinessId,
            UUID orderId,
            UUID positionId,
            ExamStatus formalExamStatus,
            ExamStatus materialExamStatus,
            ExamStatus validationStatus,
            Boolean immediateCompliance,
            Integer contestedBatchCount,
            Integer contestedPieceCount,
            String description,
            BigDecimal complaintControlFeeHours
    ) {}
}
