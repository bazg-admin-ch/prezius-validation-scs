package ch.admin.bazg.prezius.validation.adapter.out.rest.prezius.order;

import au.com.dius.pact.consumer.dsl.PactBuilder;
import au.com.dius.pact.consumer.dsl.PactDslJsonBody;
import au.com.dius.pact.consumer.junit5.PactTestFor;
import au.com.dius.pact.core.model.PactSpecVersion;
import au.com.dius.pact.core.model.V4Pact;
import au.com.dius.pact.core.model.annotations.Pact;
import ch.admin.bazg.prezius.common.domain.order.hallmarking.Category;
import ch.admin.bazg.prezius.validation.common.PactConsumerBaseTest;
import ch.admin.bazg.prezius.validation.domain.valueobject.Position;
import ch.admin.bit.jeap.security.resource.semanticAuthentication.SemanticApplicationRole;
import ch.admin.bit.jeap.security.resource.token.JeapAuthenticationContext;
import ch.admin.bit.jeap.security.test.client.MockJeapOAuth2RestClientBuilderFactory;
import ch.admin.bit.jeap.security.test.jws.JwsBuilderFactory;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@PactTestFor(pactVersion = PactSpecVersion.V4, providerName = "bazg-prezius-order-scs")
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class OrderApiGetPositionConsumerTest extends PactConsumerBaseTest {

    private final PositionRestApiAdapter positionRestApiAdapter;
    private final MockJeapOAuth2RestClientBuilderFactory restClientBuilderFactory;

    private static final String PROVIDER = "bazg-prezius-order-scs";
    private static final String API_PATH_POSITION = "/prezius-order/api/public/hallmarking-positions/%s";
    private final UUID POSITION_ID = UUID.fromString("b2301129-8651-4a82-b3d1-41991e24b0ad");

    private final int POSITION_NUMBER = 10;
    private final String RESPONSIBILITY_MARK = "resp";
    private final int BATCH_COUNT = 10;
    private final int PIECE_COUNT = 10;
    private final boolean CERTIFICATE_UPLOADED = false;

    private String orderReadToken;

    @BeforeEach
    void init(@Autowired final JwsBuilderFactory jwsBuilderFactory) {
        final var semanticApplicationRole = SemanticApplicationRole.builder()
                                                                   .system("prezius")
                                                                   .resource("order")
                                                                   .operation("read")
                                                                   .build();

        orderReadToken = jwsBuilderFactory.createValidForFixedLongPeriodBuilder("prezius-validation-scs", JeapAuthenticationContext.SYS)
                                          .withUserRoles(semanticApplicationRole)
                                          .build().serialize();
    }

    @Pact(provider = PROVIDER, consumer = CONSUMER)
    V4Pact getPositionById(final PactBuilder builder) {
        final String path = API_PATH_POSITION.formatted(POSITION_ID);
        return builder
                .given("A public position with id %s present".formatted(POSITION_ID))
                .expectsToReceiveHttpInteraction("A GET request to " + path, httpInteractionBuilder -> httpInteractionBuilder
                        .withRequest(httpRequestBuilder -> httpRequestBuilder
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + orderReadToken)
                                .method(HttpMethod.GET.name())
                                .path(path))
                        .willRespondWith(httpResponseBuilder -> httpResponseBuilder
                                .status(200)
                                .header("content-type", "application/json")
                                .body(new PactDslJsonBody()
                                        .uuid("id", POSITION_ID.toString())
                                        .uuid("orderId", "c24b0d48-b159-4c8a-8b18-ede81cee3752")
                                        .stringType("orderBusinessId", "240802-PMHM-08-327834")
                                        .numberValue("number", POSITION_NUMBER)
                                        .stringValue("responsibilityMark", RESPONSIBILITY_MARK)
                                        .numberValue("batchCount", BATCH_COUNT)
                                        .numberValue("pieceCount", PIECE_COUNT)
                                        .booleanValue("certificateUploaded", CERTIFICATE_UPLOADED)
                                        .integerType("notContestedBatchCount")
                                        .stringValue("goodsType", "WATCH_CASE")
                                        .booleanValue("ag", false)
                                        .booleanValue("au", true)
                                        .booleanValue("pt", false)
                                        .booleanValue("pd", false)
                                        .stringType("fineness")
                                        .stringType("category", Category.NORMAL.name())
                                        .integerType("notContestedPieceCount")
                                        .booleanType("formalExamDone")
                                        .booleanType("materialExamDone")
                                        .booleanType("validationDone")
                                        .booleanType("complaintResolved")
                                        .booleanType("hallmarkingDone")
                                        .booleanType("certificateRequiredBySystem"))))
                .toPact();
    }

    @Test
    @PactTestFor(pactMethod = "getPositionById")
    void getPositionById_whenCallWithPositionId_thenReceivePosition() {
        restClientBuilderFactory.getAuthTokenProvider().setAuthToken(orderReadToken);

        final Position resultPosition = positionRestApiAdapter.getPositionById(POSITION_ID);

        assertThat(resultPosition.id()).isEqualTo(POSITION_ID);
        assertThat(resultPosition.number()).isEqualTo(POSITION_NUMBER);
        assertThat(resultPosition.responsibilityMark()).isEqualTo(RESPONSIBILITY_MARK);
        assertThat(resultPosition.batchCount()).isEqualTo(BATCH_COUNT);
        assertThat(resultPosition.pieceCount()).isEqualTo(PIECE_COUNT);
        assertThat(resultPosition.certificateUploaded()).isEqualTo(CERTIFICATE_UPLOADED);
    }
}
