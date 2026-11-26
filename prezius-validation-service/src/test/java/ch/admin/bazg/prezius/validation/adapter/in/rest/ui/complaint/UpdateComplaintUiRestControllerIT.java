package ch.admin.bazg.prezius.validation.adapter.in.rest.ui.complaint;

import ch.admin.bazg.prezius.validation.application.ports.in.usecase.UpdateComplaintUseCase;
import ch.admin.bazg.prezius.validation.common.ITBase;
import ch.admin.bazg.prezius.validation.domain.ExamStatus;
import ch.admin.bazg.prezius.validation.domain.valueobject.ComplaintDetails;
import ch.admin.bit.jeap.security.resource.semanticAuthentication.SemanticApplicationRole;
import ch.admin.bit.jeap.security.resource.token.JeapAuthenticationToken;
import ch.admin.bit.jeap.security.test.resource.JeapAuthenticationTestTokenBuilder;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
class UpdateComplaintUiRestControllerIT extends ITBase {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UpdateComplaintUseCase updateComplaintUseCase;

    private static final SemanticApplicationRole PREZIUS_UPLOAD_ROLE = SemanticApplicationRole.builder()
            .system("prezius")
            .resource("complaint")
            .operation("upload")
            .build();

    private static final SemanticApplicationRole PREZIUS_TEST_ROLE = SemanticApplicationRole.builder()
            .system("prezius")
            .resource("complaint")
            .operation("test")
            .build();

    private static final String BASE_URL = "/api/ui/complaints";

    private final JeapAuthenticationToken AUTHENTICATION_TEST = createAuthenticationForUserRoles(PREZIUS_TEST_ROLE);
    private final JeapAuthenticationToken AUTHENTICATION_UPLOAD = createAuthenticationForUserRoles(PREZIUS_UPLOAD_ROLE);

    @Test
    void whenBodyIsCorrect_thenReturnStatusOk() {
        final var complaintId = UUID.randomUUID();
        final String url = BASE_URL + "/" + complaintId;
        final String body = """
                {
                        "immediateCompliance": false,
                        "contestedBatchCount": 4,
                        "contestedPieceCount": 5,
                        "description": "description",
                        "complaintControlFeeHours": 1.25
                }
                """;
        when(updateComplaintUseCase.process(any())).thenReturn(createComplaintDetails());

        assertDoesNotThrow(() -> {
            this.mockMvc.perform(put(url).content(body).with(authentication(this.AUTHENTICATION_UPLOAD))
                            .contentType(MediaType.APPLICATION_JSON_VALUE))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.documentCount", is(23)));
            final var argumentCaptor = ArgumentCaptor.forClass(UpdateComplaintUseCase.Input.class);
            verify(updateComplaintUseCase).process(argumentCaptor.capture());
            assertThat(argumentCaptor.getValue().complaintId()).isEqualTo(complaintId);
            assertThat(argumentCaptor.getValue().authorizationInfo().canAccessAll()).isTrue();
            assertThat(argumentCaptor.getValue().immediateCompliance()).isFalse();
            assertThat(argumentCaptor.getValue().contestedBatchCount()).isEqualTo(4);
            assertThat(argumentCaptor.getValue().contestedPieceCount()).isEqualTo(5);
            assertThat(argumentCaptor.getValue().description()).isEqualTo("description");
            assertThat(argumentCaptor.getValue().complaintControlFeeHours().doubleValue()).isEqualTo(1.25);
        });
    }

    @Test
    void update_whenBodyIsInWrongFormat_thenReturnStatusBadRequest() {
        final String url = BASE_URL + "/" + UUID.randomUUID();
        final String body = """
                {
                        "immediateCompliance": false,
                        "contestedBatchCount": 1,
                        "contestedPieceCount": 1,
                        "description": "description",
                }
                """;

        assertDoesNotThrow(() -> {
            this.mockMvc.perform(put(url).content(body).with(authentication(this.AUTHENTICATION_UPLOAD)).contentType(MediaType.APPLICATION_JSON_VALUE)).
                    andExpect(status().isBadRequest());
        });
    }

    @Test
    void update_whenRoleIsNotCorrect_thenReturnStatusForbidden() {
        final String url = BASE_URL + "/" + UUID.randomUUID();
        final String body = """
                {
                        "immediateCompliance": false,
                        "contestedBatchCount": 1,
                        "contestedPieceCount": 1,
                        "description": "description",
                        "complaintControlFeeHours": 0
                }
                """;

        assertDoesNotThrow(() -> {
            this.mockMvc.perform(put(url).content(body).with(authentication(this.AUTHENTICATION_TEST)).contentType(MediaType.APPLICATION_JSON_VALUE)).
                    andExpect(status().isForbidden());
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