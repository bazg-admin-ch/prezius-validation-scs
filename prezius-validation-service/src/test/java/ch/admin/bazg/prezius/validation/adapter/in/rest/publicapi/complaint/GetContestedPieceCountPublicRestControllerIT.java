package ch.admin.bazg.prezius.validation.adapter.in.rest.publicapi.complaint;

import ch.admin.bazg.prezius.common.domain.order.Tenant;
import ch.admin.bazg.prezius.validation.application.ports.in.query.GetContestedPieceCountQuery;
import ch.admin.bazg.prezius.validation.common.ITBase;
import ch.admin.bit.jeap.security.resource.semanticAuthentication.SemanticApplicationRole;
import ch.admin.bit.jeap.security.resource.token.JeapAuthenticationToken;
import ch.admin.bit.jeap.security.test.resource.JeapAuthenticationTestTokenBuilder;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
class GetContestedPieceCountPublicRestControllerIT extends ITBase {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GetContestedPieceCountQuery getContestedPieceCountQuery;

    private static final SemanticApplicationRole PREZIUS_READ_ROLE = SemanticApplicationRole.builder()
                                                                                            .system("prezius")
                                                                                            .resource("complaint")
                                                                                            .operation("read")
                                                                                            .build();

    private static final SemanticApplicationRole PREZIUS_READ_TENANT_BAZG_ROLE = SemanticApplicationRole.builder()
                                                                                                        .system("prezius")
                                                                                                        .resource("complaint")
                                                                                                        .operation("read")
                                                                                                        .tenant(Tenant.BAZG.name())
                                                                                                        .build();

    private static final SemanticApplicationRole PREZIUS_TEST_ROLE = SemanticApplicationRole.builder()
                                                                                            .system("prezius")
                                                                                            .resource("complaint")
                                                                                            .operation("test")
                                                                                            .build();

    private static final String BASE_URL = "/api/public/complaints";
    private static final JeapAuthenticationToken AUTHENTICATION_READ = createAuthenticationForUserRoles(PREZIUS_READ_ROLE);
    private static final JeapAuthenticationToken AUTHENTICATION_READ_TENANT_BAZG = createAuthenticationForUserRoles(PREZIUS_READ_TENANT_BAZG_ROLE);
    private static final JeapAuthenticationToken AUTHENTICATION_TEST = createAuthenticationForUserRoles(PREZIUS_TEST_ROLE);

    @Test
    void whenRoleIsCorrect_thenReturnStatusOk() {
        final String url = BASE_URL + "/contested-piece-count";
        final var orderId1 = UUID.randomUUID();
        final var orderId2 = UUID.randomUUID();
        final String body = "[\"%s\", \"%s\"]".formatted(orderId1.toString(), orderId2.toString());
        when(getContestedPieceCountQuery.get(anyList())).thenReturn(45);

        assertDoesNotThrow(() -> {
            this.mockMvc.perform(post(url).content(body).with(authentication(AUTHENTICATION_READ)).contentType(MediaType.APPLICATION_JSON_VALUE))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$.contestedPieceCount", is(45)));
            verify(getContestedPieceCountQuery).get(List.of(orderId1, orderId2));
        });
    }

    @Test
    void whenRoleIsNotCorrect_thenReturnForbidden() {
        final String url = BASE_URL + "/contested-piece-count";
        final var orderId1 = UUID.randomUUID();
        final String body = "[\"%s\"]".formatted(orderId1.toString());

        assertDoesNotThrow(() -> {
            this.mockMvc.perform(post(url).content(body).with(authentication(AUTHENTICATION_TEST)).contentType(MediaType.APPLICATION_JSON_VALUE)).
                        andExpect(status().isForbidden());
        });
    }


    @Test
    void whenTenantRole_thenReturnForbidden() {
        final String url = BASE_URL + "/contested-piece-count";
        final var orderId1 = UUID.randomUUID();
        final String body = "[\"%s\"]".formatted(orderId1.toString());

        assertDoesNotThrow(() -> {
            this.mockMvc.perform(post(url).content(body).with(authentication(AUTHENTICATION_READ_TENANT_BAZG)).contentType(MediaType.APPLICATION_JSON_VALUE)).
                        andExpect(status().isForbidden());
        });
    }

    @Test
    void whenBodyIsNotCorrect_thenReturnBadRequest() {
        final String url = BASE_URL + "/contested-piece-count";
        final String body = """
                    {}
                """;

        assertDoesNotThrow(() -> {
            this.mockMvc.perform(post(url).content(body).with(authentication(AUTHENTICATION_READ)).contentType(MediaType.APPLICATION_JSON_VALUE)).
                        andExpect(status().isBadRequest());
        });
    }

    private static JeapAuthenticationToken createAuthenticationForUserRoles(SemanticApplicationRole... userroles) {
        return JeapAuthenticationTestTokenBuilder.create().withUserRoles(userroles).build();
    }
}
