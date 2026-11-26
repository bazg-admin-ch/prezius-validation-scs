package ch.admin.bazg.prezius.validation.adapter.in.rest.ui.complaint;

import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;
import ch.admin.bazg.prezius.validation.application.ports.in.query.GetComplaintsQuery;
import ch.admin.bazg.prezius.validation.common.ITBase;
import ch.admin.bazg.prezius.validation.domain.ExamStatus;
import ch.admin.bazg.prezius.validation.domain.valueobject.ComplaintDetails;
import ch.admin.bit.jeap.security.resource.semanticAuthentication.SemanticApplicationRole;
import ch.admin.bit.jeap.security.resource.token.JeapAuthenticationToken;
import ch.admin.bit.jeap.security.test.resource.JeapAuthenticationTestTokenBuilder;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.hamcrest.Matchers.is;

@AutoConfigureMockMvc
class GetComplaintsUiRestControllerIT extends ITBase {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GetComplaintsQuery getComplaintsQuery;

    private static final SemanticApplicationRole PREZIUS_READ_ROLE = SemanticApplicationRole.builder()
            .system("prezius")
            .resource("complaint")
            .operation("read")
            .build();

    private static final SemanticApplicationRole PREZIUS_TEST_ROLE = SemanticApplicationRole.builder()
            .system("prezius")
            .resource("complaint")
            .operation("test")
            .build();

    private static final String BASE_URL = "/api/ui/orders/%s/complaints";
    private final JeapAuthenticationToken AUTHENTICATION_READ = createAuthenticationForUserRoles(PREZIUS_READ_ROLE);
    private final JeapAuthenticationToken AUTHENTICATION_TEST = createAuthenticationForUserRoles(PREZIUS_TEST_ROLE);

    @Test
    void findAllByOrderId_whenRoleIsCorrect_thenReturnOk() {
        final var orderId = UUID.randomUUID();
        final var url = BASE_URL.formatted(orderId);
        when(this.getComplaintsQuery.getByOrderId(eq(orderId), any())).thenReturn(List.of(createComplaintDetails()));

        assertDoesNotThrow(() -> {
            this.mockMvc.perform(get(url).with(authentication(this.AUTHENTICATION_READ)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[0].documentCount", is(23)));
            verify(getComplaintsQuery).getByOrderId(orderId, AuthorizationInfo.createCanAccessAll());
        });
    }

    @Test
    void findAllByOrderId_whenRoleIsNotCorrect_thenReturnStatusForbidden() {
        final var url = BASE_URL.formatted(UUID.randomUUID());
        assertDoesNotThrow(() -> {
            this.mockMvc.perform(get(url).with(authentication(this.AUTHENTICATION_TEST)))
                    .andExpect(status().isForbidden());
        });
    }

    private JeapAuthenticationToken createAuthenticationForUserRoles(final SemanticApplicationRole... userRoles) {
        return JeapAuthenticationTestTokenBuilder.create().withUserRoles(userRoles).build();
    }

    private ComplaintDetails createComplaintDetails() {
        return new ComplaintDetails(
                complaintGenerator.generate(),
                0,
                ExamStatus.CONFORM,
                ExamStatus.CONFORM,
                ExamStatus.CONFORM,
                1,
                2,
                23
        );
    }
}