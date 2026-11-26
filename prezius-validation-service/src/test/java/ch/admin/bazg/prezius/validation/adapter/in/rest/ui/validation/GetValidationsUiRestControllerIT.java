package ch.admin.bazg.prezius.validation.adapter.in.rest.ui.validation;

import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;
import ch.admin.bazg.prezius.validation.application.ports.in.query.GetValidationDetailsQuery;
import ch.admin.bazg.prezius.validation.common.ITBase;
import ch.admin.bazg.prezius.validation.domain.valueobject.RiskProfile;
import ch.admin.bazg.prezius.validation.domain.valueobject.ValidationDetails;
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
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
class GetValidationsUiRestControllerIT extends ITBase {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GetValidationDetailsQuery getValidationDetailsQuery;


    private static final UUID ORDER_ID = UUID.randomUUID();
    private static final String URL = "/api/ui/orders/%s/validations".formatted(ORDER_ID);
    private static final SemanticApplicationRole PREZIUS_READ_ROLE_MATERIALEXAM = SemanticApplicationRole.builder()
                                                                                                         .system("prezius")
                                                                                                         .resource("materialexam")
                                                                                                         .operation("read")
                                                                                                         .build();

    private static final SemanticApplicationRole PREZIUS_READ_ROLE_FORMALEXAM = SemanticApplicationRole.builder()
                                                                                                       .system("prezius")
                                                                                                       .resource("formalexam")
                                                                                                       .operation("read")
                                                                                                       .build();

    private static final SemanticApplicationRole PREZIUS_TEST_ROLE = SemanticApplicationRole.builder()
                                                                                            .system("prezius")
                                                                                            .resource("materialexam")
                                                                                            .operation("test")
                                                                                            .build();


    private static final JeapAuthenticationToken AUTHENTICATION_READ = createAuthenticationForUserRoles(PREZIUS_READ_ROLE_MATERIALEXAM, PREZIUS_READ_ROLE_FORMALEXAM);
    private static final JeapAuthenticationToken AUTHENTICATION_TEST = createAuthenticationForUserRoles(PREZIUS_TEST_ROLE);

    @Test
    void findAllByOrderBusinessId_whenValidationExists_thenReturnStatusOk() {
        final ValidationDetails validationDetail = ValidationDetails.builder()
                                                                    .positionNumber(1)
                                                                    .riskProfile(RiskProfile.MEDIUM)
                                                                    .validation(mock())
                                                                    .build();
        when(getValidationDetailsQuery.getByOrderId(eq(ORDER_ID), any())).thenReturn(List.of(validationDetail));

        assertDoesNotThrow(() -> {
            this.mockMvc.perform(get(URL).with(authentication(AUTHENTICATION_READ))).
                        andExpect(status().isOk());
        });
    }

    @Test
    void findAllByOrderBusinessId_whenRoleOk_thenResolveAuthInfoCorrectly() {
        final ValidationDetails validationDetail = ValidationDetails.builder()
                                                                    .positionNumber(1)
                                                                    .riskProfile(RiskProfile.MEDIUM)
                                                                    .validation(mock())
                                                                    .build();
        when(getValidationDetailsQuery.getByOrderId(eq(ORDER_ID), any())).thenReturn(List.of(validationDetail));

        assertDoesNotThrow(() -> {
            this.mockMvc.perform(get(URL).with(authentication(AUTHENTICATION_READ))).
                        andExpect(status().isOk());
        });
        verify(getValidationDetailsQuery).getByOrderId(eq(ORDER_ID), argThat(AuthorizationInfo::canAccessAll));
    }

    @Test
    void findAllByOrderBusinessId_whenRoleIsNotCorrect_thenReturnStatusForbidden() {
        when(getValidationDetailsQuery.getByOrderId(eq(ORDER_ID), any())).thenReturn(List.of(mock(ValidationDetails.class)));

        assertDoesNotThrow(() -> {
            this.mockMvc.perform(get(URL).with(authentication(AUTHENTICATION_TEST))).
                        andExpect(status().isForbidden());
        });
    }

    private static JeapAuthenticationToken createAuthenticationForUserRoles(SemanticApplicationRole... userroles) {
        return JeapAuthenticationTestTokenBuilder.create().withUserRoles(userroles).build();
    }

}
