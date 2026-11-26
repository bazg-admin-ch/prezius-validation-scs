package ch.admin.bazg.prezius.validation.adapter.out.rest.prezius.input;

import au.com.dius.pact.consumer.dsl.PactDslJsonBody;
import au.com.dius.pact.consumer.dsl.PactDslWithProvider;
import au.com.dius.pact.consumer.junit5.PactTestFor;
import au.com.dius.pact.core.model.RequestResponsePact;
import au.com.dius.pact.core.model.annotations.Pact;
import ch.admin.bazg.prezius.validation.common.PactConsumerBaseTest;
import ch.admin.bit.jeap.security.resource.semanticAuthentication.SemanticApplicationRole;
import ch.admin.bit.jeap.security.resource.token.JeapAuthenticationContext;
import ch.admin.bit.jeap.security.test.client.MockJeapOAuth2RestClientBuilderFactory;
import ch.admin.bit.jeap.security.test.jws.JwsBuilderFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class InputApiGetFileCountPactConsumerTest extends PactConsumerBaseTest {

    private static final String PROVIDER = "bazg-prezius-input-scs";
    private static final String API_PATH = "/prezius-input/public-api";
    private final UUID POSITION_ID = UUID.fromString("c8f05ef5-8d03-402a-9b50-3004874a17ec");

    @Autowired
    private MockJeapOAuth2RestClientBuilderFactory mockRestClientBuilderFactory;
    @Autowired
    private InputRestApiAdapter inputRestApiAdapter;
    private String inputReadToken;

    @BeforeEach
    void init(@Autowired final JwsBuilderFactory jwsBuilderFactory) {
        // We prepare access tokens with different authorizations to be used in the consumer tests
        final SemanticApplicationRole semanticApplicationRole = SemanticApplicationRole.builder()
                .system("prezius")
                .resource("certificate")
                .operation("read")
                .build();
        inputReadToken = jwsBuilderFactory.createValidForFixedLongPeriodBuilder("prezius-client", JeapAuthenticationContext.SYS)
                .withUserRoles(semanticApplicationRole)
                .build().serialize();
    }


    @Pact(provider = PROVIDER, consumer = CONSUMER)
    @SuppressWarnings("unused")
    private RequestResponsePact getFileCountForPosition(final PactDslWithProvider builder) {
        final String documentGroup = "COMPLAINT";
        final String path = API_PATH + "/resources/%s/files/count".formatted(POSITION_ID);
        return builder
                .given("A fileCount for position with id c8f05ef5-8d03-402a-9b50-3004874a17ec and complaint present")
                .uponReceiving("A GET request to " + path)
                .path(path)
                .method("GET")
                .headers(HttpHeaders.AUTHORIZATION, "Bearer " + inputReadToken)
                .headers(HttpHeaders.ACCEPT, "application/json")
                .query("documentGroup=" + documentGroup)
                .willRespondWith()
                .status(200)
                .matchHeader(HttpHeaders.CONTENT_TYPE, "application/json", "application/json")
                .body(new PactDslJsonBody()
                        .integerType("fileCount", 2)
                        .asBody())
                .toPact();
    }

    @Test
    @PactTestFor(pactMethod = "getFileCountForPosition")
    void testGetFileCountForPosition() {
        mockRestClientBuilderFactory.getAuthTokenProvider().setAuthToken(inputReadToken);
        assertThat(inputRestApiAdapter.getFileCountForPosition(POSITION_ID)).isEqualTo(2);
    }
}
