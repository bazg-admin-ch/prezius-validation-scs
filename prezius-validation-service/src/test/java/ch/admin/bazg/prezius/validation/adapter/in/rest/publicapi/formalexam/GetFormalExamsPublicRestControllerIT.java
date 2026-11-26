package ch.admin.bazg.prezius.validation.adapter.in.rest.publicapi.formalexam;

import ch.admin.bazg.prezius.common.domain.order.Tenant;
import ch.admin.bazg.prezius.validation.application.ports.in.query.GetFormalExamsQuery;
import ch.admin.bazg.prezius.validation.common.ITBase;
import ch.admin.bazg.prezius.validation.domain.ExamStatus;
import ch.admin.bazg.prezius.validation.domain.FormalExam;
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
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
class GetFormalExamsPublicRestControllerIT extends ITBase {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GetFormalExamsQuery getFormalExamsQuery;

    private static final SemanticApplicationRole PREZIUS_READ_ROLE = SemanticApplicationRole.builder()
                                                                                            .system("prezius")
                                                                                            .resource("formalexam")
                                                                                            .operation("read")
                                                                                            .build();

    private static final SemanticApplicationRole PREZIUS_READ_TENANT_BAZG_ROLE = SemanticApplicationRole.builder()
                                                                                                        .system("prezius")
                                                                                                        .resource("formalexam")
                                                                                                        .operation("read")
                                                                                                        .tenant(Tenant.BAZG.name())
                                                                                                        .build();

    private static final SemanticApplicationRole PREZIUS_TEST_ROLE = SemanticApplicationRole.builder()
                                                                                            .system("prezius")
                                                                                            .resource("formalexam")
                                                                                            .operation("test")
                                                                                            .build();

    private static final UUID ORDER_ID = UUID.randomUUID();
    private static final String URL = "/api/public/orders/%s/formalexams".formatted(ORDER_ID);

    @Test
    void findAllByOrderId_whenExists_thenReturnStatusOk() {
        final FormalExam generatedFormalExam = generateFormalExam();
        when(getFormalExamsQuery.getByOrderId(ORDER_ID)).thenReturn(List.of(generatedFormalExam));

        final JeapAuthenticationToken authenticationToken = JeapAuthenticationTestTokenBuilder.create().withUserRoles(PREZIUS_READ_ROLE).build();
        assertDoesNotThrow(() -> {
            this.mockMvc.perform(get(URL).with(authentication(authenticationToken)).param("orderId", ORDER_ID.toString()))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$[0].positionId", equalTo(generatedFormalExam.getPositionContext().getPositionId().toString())));
        });
    }

    @Test
    void findAllByOrderId_whenMissingRole_thenReturnForbidden() {
        final JeapAuthenticationToken authenticationToken = JeapAuthenticationTestTokenBuilder.create().withUserRoles(PREZIUS_TEST_ROLE).build();
        assertDoesNotThrow(() -> {
            this.mockMvc.perform(get(URL).with(authentication(authenticationToken)).param("orderId", ORDER_ID.toString()))
                        .andExpect(status().isForbidden());
        });
    }

    @Test
    void findAllByOrderId_whenTenantRole_thenReturnForbidden() {
        final JeapAuthenticationToken authenticationToken = JeapAuthenticationTestTokenBuilder.create().withUserRoles(PREZIUS_READ_TENANT_BAZG_ROLE).build();
        assertDoesNotThrow(() -> {
            this.mockMvc.perform(get(URL).with(authentication(authenticationToken)).param("orderId", ORDER_ID.toString()))
                        .andExpect(status().isForbidden());
        });
    }

    private FormalExam generateFormalExam() {
        return formalExamGenerator.generate(formalExamBuilder -> formalExamBuilder
                                                    .positionContext(positionContextGenerator.generate(
                                                            positionContextBuilder -> positionContextBuilder
                                                                    .orderId(UUID.randomUUID())
                                                                    .orderBusinessId("PMHD-33241-3")
                                                                    .positionId(UUID.randomUUID())))
                                                    .status(ExamStatus.CONFORM)
                                           );
    }

}
