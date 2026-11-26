package ch.admin.bazg.prezius.validation.adapter.in.rest.ui.validation;

import ch.admin.bazg.prezius.validation.application.ports.in.usecase.UpdateValidationUseCase;
import ch.admin.bazg.prezius.validation.common.ITBase;
import ch.admin.bit.jeap.security.resource.semanticAuthentication.SemanticApplicationRole;
import ch.admin.bit.jeap.security.resource.token.JeapAuthenticationToken;
import ch.admin.bit.jeap.security.test.resource.JeapAuthenticationTestTokenBuilder;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
class UpdateValidationUiRestControllerIT extends ITBase {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UpdateValidationUseCase updateValidationUseCase;

    private static final UUID VALIDATION_ID = UUID.randomUUID();
    private static final String URL = "/api/ui/validations/%s".formatted(VALIDATION_ID);

    private static final SemanticApplicationRole PREZIUS_TEST_ROLE = SemanticApplicationRole.builder()
                                                                                            .system("prezius")
                                                                                            .resource("materialexam")
                                                                                            .operation("test")
                                                                                            .build();

    private static final SemanticApplicationRole PREZIUS_UPDATE_ROLE_MATERIALEXAM = SemanticApplicationRole.builder()
                                                                                                           .system("prezius")
                                                                                                           .resource("materialexam")
                                                                                                           .operation("update")
                                                                                                           .build();

    private static final SemanticApplicationRole PREZIUS_UPDATE_ROLE_FORMALEXAM = SemanticApplicationRole.builder()
                                                                                                         .system("prezius")
                                                                                                         .resource("formalexam")
                                                                                                         .operation("update")
                                                                                                         .build();

    private static final JeapAuthenticationToken AUTHENTICATION_TEST = createAuthenticationForUserRoles(PREZIUS_TEST_ROLE);
    private static final JeapAuthenticationToken AUTHENTICATION_UPDATE = createAuthenticationForUserRoles(PREZIUS_UPDATE_ROLE_MATERIALEXAM, PREZIUS_UPDATE_ROLE_FORMALEXAM);

    @Test
    void update_whenBodyIsInCorrectFormat_thenReturnStatusOk() {
        final String body = """
                {
                        "status": "ONGOING",
                        "controlSampleCount": 1,
                        "comments": "comments"
                }
                """;

        assertDoesNotThrow(() -> {
            this.mockMvc.perform(put(URL).content(body).with(authentication(AUTHENTICATION_UPDATE)).contentType(
                        MediaType.APPLICATION_JSON_VALUE))
                        .andExpect(status().isOk());
        });
        verify(updateValidationUseCase).process(argThat(input -> input.comments().equals("comments")));
    }

    @Test
    void update_whenBodyIsInCorrectFormatCommentNull_thenReturnStatusOk() {
        final String body = """
                {
                        "status": "ONGOING",
                        "controlSampleCount": 1,
                        "comments": null
                }
                """;

        assertDoesNotThrow(() -> {
            this.mockMvc.perform(put(URL).content(body).with(authentication(AUTHENTICATION_UPDATE)).contentType(
                        MediaType.APPLICATION_JSON_VALUE))
                        .andExpect(status().isOk());
        });
    }

    @Test
    void update_whenBodyIsNotInCorrectFormatControlSampleCountNegative_thenReturnStatusOk() {
        final String body = """
                {
                        "status": "ONGOING",
                        "controlSampleCount": -1,
                        "comments": "comments"
                }
                """;

        assertDoesNotThrow(() -> {
            this.mockMvc.perform(put(URL).content(body).with(authentication(AUTHENTICATION_UPDATE)).contentType(
                        MediaType.APPLICATION_JSON_VALUE))
                        .andExpect(status().isBadRequest());
        });
    }

    @Test
    void update_whenBodyIsNotInCorrectFormatControlSampleCountLimit_thenReturnStatusOk() {
        final String body = """
                {
                        "status": "ONGOING",
                        "controlSampleCount": 51,
                        "comments": "comments"
                }
                """;

        assertDoesNotThrow(() -> {
            this.mockMvc.perform(put(URL).content(body).with(authentication(AUTHENTICATION_UPDATE)).contentType(
                        MediaType.APPLICATION_JSON_VALUE))
                        .andExpect(status().isBadRequest());
        });
    }

    @Test
    void update_whenRoleIsNotCorrect_thenReturnStatusForbidden() {
        final String body = """
                {
                        "status": "ONGOING",
                        "controlSampleCount": 1,
                        "comments": "comments"
                }
                """;

        assertDoesNotThrow(() -> {
            this.mockMvc.perform(put(URL).content(body).with(authentication(AUTHENTICATION_TEST)).contentType(MediaType.APPLICATION_JSON_VALUE))
                        .andExpect(status().isForbidden());
        });
    }

    private static JeapAuthenticationToken createAuthenticationForUserRoles(SemanticApplicationRole... userroles) {
        return JeapAuthenticationTestTokenBuilder.create().withUserRoles(userroles).build();
    }

}
