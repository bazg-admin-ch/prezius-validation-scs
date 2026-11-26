package ch.admin.bazg.prezius.validation.adapter.in.rest.publicapi.audit;

import ch.admin.bazg.prezius.validation.application.ports.in.query.GetLastEditedEntitiesQuery;
import ch.admin.bazg.prezius.validation.common.ITBase;
import ch.admin.bazg.prezius.validation.domain.Complaint;
import ch.admin.bazg.prezius.validation.domain.FormalExam;
import ch.admin.bazg.prezius.validation.domain.MaterialExam;
import ch.admin.bazg.prezius.validation.domain.Validation;
import ch.admin.bit.jeap.security.resource.semanticAuthentication.SemanticApplicationRole;
import ch.admin.bit.jeap.security.resource.token.JeapAuthenticationToken;
import ch.admin.bit.jeap.security.test.resource.JeapAuthenticationTestTokenBuilder;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
class AuditUiRestAdapterIT extends ITBase {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GetLastEditedEntitiesQuery getLastEditedEntitiesQuery;
    @MockitoBean
    private ValidationAuditPublicRestDtoMapper mapper;

    private static final String BASE_URL = "/api/public/v2/orders/%s/modifications";
    private static final SemanticApplicationRole PREZIUS_FORMAL_EXAM_READ_ROLE = SemanticApplicationRole.builder()
            .system("prezius")
            .resource("formalexam")
            .operation("read")
            .build();
    private static final SemanticApplicationRole PREZIUS_MATERIAL_EXAM_READ_ROLE = SemanticApplicationRole.builder()
            .system("prezius")
            .resource("materialexam")
            .operation("read")
            .build();
    private static final SemanticApplicationRole PREZIUS_COMPLAINT_READ_ROLE = SemanticApplicationRole.builder()
            .system("prezius")
            .resource("complaint")
            .operation("read")
            .build();
    private static final JeapAuthenticationToken AUTHENTICATION_READ = createAuthenticationForUserRoles(
            PREZIUS_FORMAL_EXAM_READ_ROLE,
            PREZIUS_MATERIAL_EXAM_READ_ROLE,
            PREZIUS_COMPLAINT_READ_ROLE);

    private static final JeapAuthenticationToken AUTHENTICATION_READ_MISSING = createAuthenticationForUserRoles(
            PREZIUS_FORMAL_EXAM_READ_ROLE,
            PREZIUS_COMPLAINT_READ_ROLE);

    @Test
    void getRecentAuditData_whenRoleIsOk_thenReturnStatusOk() {
        final UUID orderId = UUID.fromString("fa68a066-5240-43cd-b900-2a5e26ff5c79");
        final var queryOutput = new GetLastEditedEntitiesQuery.LastModifiedEntitiesOutput(
                mock(FormalExam.class),
                mock(MaterialExam.class),
                mock(Validation.class),
                mock(Complaint.class)
        );
        when(this.getLastEditedEntitiesQuery.get(orderId)).thenReturn(queryOutput);
        when(this.mapper.toRestDto(queryOutput)).thenReturn(mock());

        assertDoesNotThrow(() -> {
            this.mockMvc.perform(get(BASE_URL.formatted(orderId)).with(authentication(AUTHENTICATION_READ))).
                    andExpect(status().isOk());
        });
        verify(getLastEditedEntitiesQuery).get(orderId);
        verify(mapper).toRestDto(queryOutput);
    }

    @Test
    void getRecentAuditData_whenRoleMissing_thenReturnStatusForbidden() {
        final UUID orderId = UUID.fromString("fa68a066-5240-43cd-b900-2a5e26ff5c79");

        assertDoesNotThrow(() -> {
            this.mockMvc.perform(get(BASE_URL.formatted(orderId)).with(authentication(AUTHENTICATION_READ_MISSING))).
                    andExpect(status().isForbidden());
        });
    }

    private static JeapAuthenticationToken createAuthenticationForUserRoles(final SemanticApplicationRole... userroles) {
        return JeapAuthenticationTestTokenBuilder.create().withUserRoles(userroles).build();
    }

}