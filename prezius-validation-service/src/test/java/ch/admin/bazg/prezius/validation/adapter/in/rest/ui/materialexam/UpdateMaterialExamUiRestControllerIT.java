package ch.admin.bazg.prezius.validation.adapter.in.rest.ui.materialexam;

import ch.admin.bazg.prezius.validation.application.ports.in.usecase.UpdateMaterialExamUseCase;
import ch.admin.bazg.prezius.validation.common.ITBase;
import ch.admin.bit.jeap.security.resource.semanticAuthentication.SemanticApplicationRole;
import ch.admin.bit.jeap.security.resource.token.JeapAuthenticationToken;
import ch.admin.bit.jeap.security.test.resource.JeapAuthenticationTestTokenBuilder;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
class UpdateMaterialExamUiRestControllerIT extends ITBase {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UpdateMaterialExamUseCase updateMaterialExamUseCase;

    private static final String BASE_URL = "/api/ui/materialexams";

    private static final SemanticApplicationRole PREZIUS_TEST_ROLE = SemanticApplicationRole.builder()
                                                                                            .system("prezius")
                                                                                            .resource("materialexam")
                                                                                            .operation("test")
                                                                                            .build();

    private static final SemanticApplicationRole PREZIUS_UPDATE_ROLE = SemanticApplicationRole.builder()
                                                                                              .system("prezius")
                                                                                              .resource("materialexam")
                                                                                              .operation("update")
                                                                                              .build();

    private final JeapAuthenticationToken AUTHENTICATION_TEST = createAuthenticationForUserRoles(PREZIUS_TEST_ROLE);
    private final JeapAuthenticationToken AUTHENTICATION_UPDATE = createAuthenticationForUserRoles(PREZIUS_UPDATE_ROLE);


    @Test
    void update_whenBodyIsInCorrectFormat_thenCallUseCaseAndReturnStatusOk() {
        final String url = BASE_URL + "/" + UUID.randomUUID();
        final String body = """
                {
                        "status": "ONGOING",
                        "screeningTestCount": 1,
                        "destructiveAnalysisRequired": false,
                        "certificateRequiredByEmployee": false,
                        "comments": "comments"
                }
                """;

        assertDoesNotThrow(() -> {
            this.mockMvc.perform(put(url).content(body).with(authentication(AUTHENTICATION_UPDATE)).contentType(MediaType.APPLICATION_JSON_VALUE))
                        .andExpect(status().isOk());
        });
        verify(updateMaterialExamUseCase).process(argThat(input -> input.authorizationInfo().canAccessAll()));
    }

    @Test
    void update_whenBodyIsInCorrectFormatWithCommentsNull_thenReturnStatusOk() {
        final String url = BASE_URL + "/" + UUID.randomUUID();
        final String body = """
                {
                        "status": "ONGOING",
                        "screeningTestCount": 1,
                        "destructiveAnalysisRequired": false,
                        "certificateRequiredByEmployee": false,
                        "comments": null
                }
                """;

        assertDoesNotThrow(() -> {
            this.mockMvc.perform(put(url).content(body).with(authentication(AUTHENTICATION_UPDATE)).contentType(MediaType.APPLICATION_JSON_VALUE))
                        .andExpect(status().isOk());
        });
    }


    @ParameterizedTest
    @MethodSource
    void update_whenBodyIsNotInCorrect_thenReturnBadRequest(final String invalidRequestBody) {
        final String url = BASE_URL + "/" + UUID.randomUUID();
        assertDoesNotThrow(() -> {
            this.mockMvc.perform(put(url).content(invalidRequestBody).with(authentication(AUTHENTICATION_UPDATE)).contentType(MediaType.APPLICATION_JSON_VALUE))
                        .andExpect(status().isBadRequest());
        });
    }

    public static Stream<Arguments> update_whenBodyIsNotInCorrect_thenReturnBadRequest() {
        final var requestBodyScreeningTestCountNegative = Arguments.of("""
                                                                               {
                                                                                       "status": "ONGOING",
                                                                                       "screeningTestCount": -1,
                                                                                       "destructiveAnalysisRequired": true,
                                                                                       "certificateRequiredByEmployee": false,
                                                                                       "comments": "comments"
                                                                               }
                                                                               """);
        final var requestBodyScreeningTestCountAboveLimit = Arguments.of("""
                                                                                 {
                                                                                         "status": "ONGOING",
                                                                                         "screeningTestCount": -1,
                                                                                         "destructiveAnalysisRequired": true,
                                                                                         "certificateRequiredByEmployee": false,
                                                                                         "comments": "comments"
                                                                                 }
                                                                                 """);
        return Stream.of(
                requestBodyScreeningTestCountNegative,
                requestBodyScreeningTestCountAboveLimit
                        );
    }

    @Test
    void update_whenRoleIsNotCorrect_thenReturnStatusForbidden() {
        final String url = BASE_URL + "/" + UUID.randomUUID();
        final String body = """
                {
                        "status": "ONGOING",
                        "screeningTestCount": 1,
                        "destructiveAnalysisRequired": true,
                        "certificateRequiredByEmployee": false,
                        "comments": "comments"
                }
                """;

        assertDoesNotThrow(() -> {
            this.mockMvc.perform(put(url).content(body).with(authentication(AUTHENTICATION_TEST)).contentType(MediaType.APPLICATION_JSON_VALUE))
                        .andExpect(status().isForbidden());
        });
    }


    private JeapAuthenticationToken createAuthenticationForUserRoles(SemanticApplicationRole... userroles) {
        return JeapAuthenticationTestTokenBuilder.create().withUserRoles(userroles).build();
    }

}
