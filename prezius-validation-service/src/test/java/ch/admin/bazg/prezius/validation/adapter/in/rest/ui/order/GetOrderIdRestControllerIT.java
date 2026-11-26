package ch.admin.bazg.prezius.validation.adapter.in.rest.ui.order;

import ch.admin.bazg.prezius.validation.application.ports.in.query.GetOrderIdQuery;
import ch.admin.bazg.prezius.validation.common.ITBase;
import ch.admin.bit.jeap.security.resource.semanticAuthentication.SemanticApplicationRole;
import ch.admin.bit.jeap.security.resource.token.JeapAuthenticationToken;
import ch.admin.bit.jeap.security.test.resource.JeapAuthenticationTestTokenBuilder;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
class GetOrderIdRestControllerIT extends ITBase {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GetOrderIdQuery getOrderIdQuery;

    private static final SemanticApplicationRole PREZIUS_READ_ROLE = SemanticApplicationRole.builder()
            .system("prezius")
            .resource("materialexam")
            .operation("read")
            .build();

    private static final SemanticApplicationRole PREZIUS_TEST_ROLE = SemanticApplicationRole.builder()
            .system("prezius")
            .resource("materialexam")
            .operation("test")
            .build();

    private static final String ORDER_BUSINESS_ID = "orderBusinessId";
    private static final String URL = "/api/ui/orders/%s/id".formatted(ORDER_BUSINESS_ID);

    @Test
    void whenExists_thenReturnStatusOk() {
        final var orderId = UUID.randomUUID();
        when(getOrderIdQuery.getByOrderBusinessId(ORDER_BUSINESS_ID)).thenReturn(orderId);

        final JeapAuthenticationToken authenticationToken = JeapAuthenticationTestTokenBuilder.create().withUserRoles(PREZIUS_READ_ROLE).build();
        assertDoesNotThrow(() -> {
            this.mockMvc.perform(get(URL).with(authentication(authenticationToken)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.orderId", equalTo(orderId.toString())));
        });
    }

    @Test
    void whenMissingRole_thenReturnForbidden() {
        final JeapAuthenticationToken authenticationToken = JeapAuthenticationTestTokenBuilder.create()
                .withBusinessPartnerRoles("bp", PREZIUS_TEST_ROLE).build();
        assertDoesNotThrow(() -> {
            this.mockMvc.perform(get(URL).with(authentication(authenticationToken)))
                    .andExpect(status().isForbidden());
        });
    }

}