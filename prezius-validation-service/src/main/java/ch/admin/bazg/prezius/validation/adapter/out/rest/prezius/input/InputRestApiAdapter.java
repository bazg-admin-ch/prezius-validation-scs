package ch.admin.bazg.prezius.validation.adapter.out.rest.prezius.input;

import ch.admin.bazg.prezius.validation.application.ports.out.external.GetFileCountPort;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Profile;
import org.springframework.http.MediaType;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Objects;
import java.util.UUID;

@Component
@Profile("!mock-restclient")
@RequiredArgsConstructor
class InputRestApiAdapter implements GetFileCountPort {

    @Qualifier("preziusInputRestClient") final RestClient restClient;
    private static final String COMPLAINT_GROUP = "COMPLAINT";

    @Override
    @Retryable
    public int getFileCountForPosition(final UUID positionId) {
        final var response = restClient
                .get()
                .uri(uriBuilder -> uriBuilder
                        .path("/public-api/resources/{correlationId}/files/count")
                        .queryParam("documentGroup", COMPLAINT_GROUP)
                        .build(positionId))
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(GetFileCountResponseDto.class);
        return Objects.requireNonNull(response).fileCount();
    }
}
