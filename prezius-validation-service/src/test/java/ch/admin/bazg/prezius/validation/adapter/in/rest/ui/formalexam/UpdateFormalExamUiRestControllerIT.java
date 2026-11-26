package ch.admin.bazg.prezius.validation.adapter.in.rest.ui.formalexam;

import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;
import ch.admin.bazg.prezius.validation.application.ports.in.usecase.UpdateFormalExamUseCase;
import ch.admin.bazg.prezius.validation.common.ITBase;
import ch.admin.bit.jeap.security.resource.semanticAuthentication.SemanticApplicationRole;
import ch.admin.bit.jeap.security.resource.token.JeapAuthenticationToken;
import ch.admin.bit.jeap.security.test.resource.JeapAuthenticationTestTokenBuilder;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
class UpdateFormalExamUiRestControllerIT extends ITBase {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UpdateFormalExamUseCase updateFormalExamUseCase;

    private static final UUID FORMAL_EXAM_ID = UUID.randomUUID();
    private static final String URL = "/api/ui/formalexams/%s".formatted(FORMAL_EXAM_ID);


    private static final SemanticApplicationRole PREZIUS_TEST_ROLE = SemanticApplicationRole.builder()
                                                                                            .system("prezius")
                                                                                            .resource("formalexam")
                                                                                            .operation("test")
                                                                                            .build();

    private static final SemanticApplicationRole PREZIUS_UPDATE_ROLE = SemanticApplicationRole.builder()
                                                                                              .system("prezius")
                                                                                              .resource("formalexam")
                                                                                              .operation("update")
                                                                                              .build();

    private static final JeapAuthenticationToken AUTHENTICATION_TEST = JeapAuthenticationTestTokenBuilder.create().withUserRoles(PREZIUS_TEST_ROLE).build();
    private static final JeapAuthenticationToken AUTHENTICATION_UPDATE = JeapAuthenticationTestTokenBuilder.create().withUserRoles(PREZIUS_UPDATE_ROLE).build();

    @Test
    void update_whenEverythingInsideTheBodyIsOk_thenReturnStatusOk() {
        final String body = """
                {
                        "status": "ONGOING",
                        "examCount": 1,
                        "comments": "comments"
                }
                """;

        assertDoesNotThrow(() -> {
            this.mockMvc.perform(put(URL)
                                         .with(authentication(AUTHENTICATION_UPDATE))
                                         .content(body)
                                         .contentType(MediaType.APPLICATION_JSON_VALUE)
                                )
                        .andExpect(status().isOk());
        });
    }

    @ParameterizedTest
    @MethodSource
    void update_whenRequestBodyInvalid_thenReturnBadRequest(final String invalidRequestBody) {
        assertDoesNotThrow(() -> {
            this.mockMvc.perform(put(URL)
                                         .with(authentication(AUTHENTICATION_UPDATE))
                                         .content(invalidRequestBody)
                                         .contentType(MediaType.APPLICATION_JSON_VALUE)
                                )
                        .andExpect(status().isBadRequest());
        });
    }

    public static Stream<Arguments> update_whenRequestBodyInvalid_thenReturnBadRequest() {
        final var requestBodyExamCountNegative = Arguments.of("""
                {
                        "status": "ONGOING",
                        "examCount": -1,
                        "comments": "comments"
                }
                """);
        final var requestBodyExamCountAboveLimit = Arguments.of("""
                {
                        "status": "ONGOING",
                        "examCount": 100000,
                        "comments": "comments"
                }
                """);
        final var requestBodyExamCountNull = Arguments.of("""
                {
                        "status": "ONGOING",
                        "examCount": null,
                        "comments": "comments"
                }
                """);
        return Stream.of(requestBodyExamCountNegative, requestBodyExamCountAboveLimit, requestBodyExamCountNull);
    }

    @Test
    void update_whenEverythingInsideTheBodyIsOkCommentsNull_thenReturnStatusOk() {
        final String body = """
                {
                        "status": "ONGOING",
                        "examCount": 1,
                        "comments": null
                }
                """;

        assertDoesNotThrow(() -> {
            this.mockMvc.perform(put(URL)
                                         .with(authentication(AUTHENTICATION_UPDATE))
                                         .content(body)
                                         .contentType(MediaType.APPLICATION_JSON_VALUE)
                                )
                        .andExpect(status().isOk());
        });
    }

    @Test
    void update_whenRoleIsNotOk_thenReturnStatusForbidden() {
        final String body = """
                {
                        "status": "ONGOING",
                        "examCount": 1,
                        "comments": "comments"
                }
                """;

        assertDoesNotThrow(() -> {
            this.mockMvc.perform(put(URL)
                                         .with(authentication(AUTHENTICATION_TEST))
                                         .content(body)
                                         .contentType(MediaType.APPLICATION_JSON_VALUE)
                                )
                        .andExpect(status().isForbidden());
        });
    }

    @Test
    void update_whenRoleIsOk_thenResolveAuthorizationInfoCorrectly() {
        final String body = """
                {
                        "status": "ONGOING",
                        "examCount": 1,
                        "comments": "comments"
                }
                """;

        assertDoesNotThrow(() -> {
            this.mockMvc.perform(put(URL)
                                         .with(authentication(AUTHENTICATION_UPDATE))
                                         .content(body)
                                         .contentType(MediaType.APPLICATION_JSON_VALUE)
                                )
                        .andExpect(status().isOk());
        });

        final var useCaseInputCaptor = ArgumentCaptor.forClass(UpdateFormalExamUseCase.Input.class);
        verify(updateFormalExamUseCase).process(useCaseInputCaptor.capture());
        final AuthorizationInfo expectedAuthorizationInfo = AuthorizationInfo.createCanAccessAll();
        assertThat(useCaseInputCaptor.getValue().authorizationInfo()).isEqualTo(expectedAuthorizationInfo);
    }

}
