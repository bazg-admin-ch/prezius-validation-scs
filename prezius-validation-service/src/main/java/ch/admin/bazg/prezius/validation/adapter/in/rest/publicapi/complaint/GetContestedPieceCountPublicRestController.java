package ch.admin.bazg.prezius.validation.adapter.in.rest.publicapi.complaint;

import ch.admin.bazg.prezius.validation.application.ports.in.query.GetContestedPieceCountQuery;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@Tag(name = "Complaints  API", description = "The API for complaints")
@RestController
@RequestMapping("/api/public/complaints")
@RequiredArgsConstructor
class GetContestedPieceCountPublicRestController {

    private final GetContestedPieceCountQuery getContestedPieceCountQuery;

    @Operation(summary = "Get contested piece count for a collection of orders")
    @PreAuthorize("hasRole('', 'complaint', 'read')")
    @PostMapping(
            value = "/contested-piece-count",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ContestedPieceCountDto getContestedPieceCountForOrders(@RequestBody final List<UUID> orderIds) {
        final int contestedPieceCount = getContestedPieceCountQuery.get(orderIds);
        return new ContestedPieceCountDto(contestedPieceCount);
    }

    record ContestedPieceCountDto(int contestedPieceCount) {
    }
}
