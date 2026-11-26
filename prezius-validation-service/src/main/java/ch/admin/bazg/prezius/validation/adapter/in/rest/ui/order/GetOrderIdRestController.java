package ch.admin.bazg.prezius.validation.adapter.in.rest.ui.order;

import ch.admin.bazg.prezius.validation.application.ports.in.query.GetOrderIdQuery;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@Tag(name = "Get orderId by orderBusinessId UI API", description = "The UI API for an orderId by orderBusinessid")
@RestController
@RequestMapping("/api/ui/orders")
@RequiredArgsConstructor
class GetOrderIdRestController {

    private final GetOrderIdQuery getOrderIdQuery;

    @Operation(summary = "Get orderId by orderBusinessId")
    @PreAuthorize("hasRoleForAllPartners('materialexam', 'read')")
    @GetMapping("{orderBusinessId}/id")
    public GetOrderIdResponseDto getByOrderBusinessId(@PathVariable final String orderBusinessId) {
        final var orderId = getOrderIdQuery.getByOrderBusinessId(orderBusinessId);
        return new GetOrderIdResponseDto(orderId);
    }

    record GetOrderIdResponseDto(UUID orderId) {}

}
