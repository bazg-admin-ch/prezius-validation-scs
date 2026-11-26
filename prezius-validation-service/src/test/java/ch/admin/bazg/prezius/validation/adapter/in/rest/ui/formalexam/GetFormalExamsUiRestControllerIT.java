package ch.admin.bazg.prezius.validation.adapter.in.rest.ui.formalexam;

import ch.admin.bazg.prezius.validation.application.ports.in.query.GetFormalExamDetailsQuery;
import ch.admin.bazg.prezius.validation.common.ITBase;
import ch.admin.bazg.prezius.validation.domain.valueobject.FormalExamDetails;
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

import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
class GetFormalExamsUiRestControllerIT extends ITBase {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GetFormalExamDetailsQuery getFormalExamDetailsQuery;
    private static final SemanticApplicationRole PREZIUS_READ_ROLE = SemanticApplicationRole.builder()
                                                                                            .system("prezius")
                                                                                            .resource("formalexam")
                                                                                            .operation("read")
                                                                                            .build();

    private static final SemanticApplicationRole PREZIUS_TEST_ROLE = SemanticApplicationRole.builder()
                                                                                            .system("prezius")
                                                                                            .resource("formalexam")
                                                                                            .operation("test")
                                                                                            .build();

    private static final UUID ORDER_ID = UUID.randomUUID();
    private static final String URL = "/api/ui/orders/%s/formalexams".formatted(ORDER_ID);

    @Test
    void findAllByOrderId_whenExists_thenReturnStatusOk() {
        when(getFormalExamDetailsQuery.getByOrderId(eq(ORDER_ID), any())).thenReturn(List.of(generateFormalExamDetails()));

        final JeapAuthenticationToken authenticationToken = JeapAuthenticationTestTokenBuilder.create().withUserRoles(PREZIUS_READ_ROLE).build();
        assertDoesNotThrow(() -> {
            this.mockMvc.perform(get(URL).with(authentication(authenticationToken)))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$[0].responsibilityMark", equalTo("161261")));
        });
    }

    @Test
    void findAllByOrderId_whenMissingRole_thenReturnForbidden() {
        final JeapAuthenticationToken authenticationToken = JeapAuthenticationTestTokenBuilder.create().withUserRoles(PREZIUS_TEST_ROLE).build();
        assertDoesNotThrow(() -> {
            this.mockMvc.perform(get(URL).with(authentication(authenticationToken)))
                        .andExpect(status().isForbidden());
        });
    }

    private FormalExamDetails generateFormalExamDetails() {
        final var generatedFormalExam = formalExamGenerator.generate(formalExamBuilder -> formalExamBuilder
                                                                             .examCount(3)
                                                                             .comments("a very interesting test comment")
                                                                             .positionContext(positionContextGenerator.generate(
                                                                                     positionContextBuilder -> positionContextBuilder
                                                                                             .orderId(UUID.randomUUID())
                                                                                             .orderBusinessId("PMHD-33241-3")
                                                                                             .positionId(UUID.randomUUID())
                                                                                                                               ))
                                                                    );
        return FormalExamDetails.builder()
                                .formalExam(generatedFormalExam)
                                .responsibilityMark("161261")
                                .positionPieceCount(200)
                                .positionNumber(1)
                                .build();
    }
}
