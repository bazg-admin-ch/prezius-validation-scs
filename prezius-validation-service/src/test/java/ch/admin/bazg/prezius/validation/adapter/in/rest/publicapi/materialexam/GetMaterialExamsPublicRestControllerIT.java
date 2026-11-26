package ch.admin.bazg.prezius.validation.adapter.in.rest.publicapi.materialexam;

import ch.admin.bazg.prezius.common.domain.order.Tenant;
import ch.admin.bazg.prezius.validation.application.ports.in.query.GetMaterialExamsQuery;
import ch.admin.bazg.prezius.validation.common.ITBase;
import ch.admin.bazg.prezius.validation.domain.ExamStatus;
import ch.admin.bazg.prezius.validation.domain.MaterialExam;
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
class GetMaterialExamsPublicRestControllerIT extends ITBase {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GetMaterialExamsQuery getMaterialExamsQuery;

    private static final SemanticApplicationRole PREZIUS_READ_ROLE = SemanticApplicationRole.builder()
                                                                                            .system("prezius")
                                                                                            .resource("materialexam")
                                                                                            .operation("read")
                                                                                            .build();

    private static final SemanticApplicationRole PREZIUS_READ_TENANT_BAZG_ROLE = SemanticApplicationRole.builder()
                                                                                                        .system("prezius")
                                                                                                        .resource("materialexam")
                                                                                                        .operation("read")
                                                                                                        .tenant(Tenant.BAZG.name())
                                                                                                        .build();

    private static final SemanticApplicationRole PREZIUS_TEST_ROLE = SemanticApplicationRole.builder()
                                                                                            .system("prezius")
                                                                                            .resource("materialexam")
                                                                                            .operation("test")
                                                                                            .build();

    private static final UUID ORDER_ID = UUID.randomUUID();
    private static final String URL = "/api/public/orders/%s/materialexams".formatted(ORDER_ID);

    @Test
    void findAllByOrderId_whenExists_thenReturnStatusOk() {
        final MaterialExam generatedMaterialExam = generateMaterialExam();
        when(getMaterialExamsQuery.getByOrderId(ORDER_ID)).thenReturn(List.of(generatedMaterialExam));

        final JeapAuthenticationToken authenticationToken = JeapAuthenticationTestTokenBuilder.create().withUserRoles(PREZIUS_READ_ROLE).build();
        assertDoesNotThrow(() -> {
            this.mockMvc.perform(get(URL).with(authentication(authenticationToken)))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$[0].positionId", equalTo(generatedMaterialExam.getPositionContext().getPositionId().toString())))
                        .andExpect(jsonPath("$[0].certificateRequiredByEmployee", equalTo(generatedMaterialExam.isCertificateRequiredByEmployee())));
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

    @Test
    void findAllByOrderId_whenTenantRole_thenReturnForbidden() {
        final JeapAuthenticationToken authenticationToken = JeapAuthenticationTestTokenBuilder.create().withUserRoles(PREZIUS_READ_TENANT_BAZG_ROLE).build();
        assertDoesNotThrow(() -> {
            this.mockMvc.perform(get(URL).with(authentication(authenticationToken)))
                        .andExpect(status().isForbidden());
        });
    }

    private MaterialExam generateMaterialExam() {
        return materialExamGenerator.generate(materialExamBuilder -> materialExamBuilder
                                                      .positionContext(positionContextGenerator.generate(
                                                              positionContextBuilder -> positionContextBuilder
                                                                      .orderId(UUID.randomUUID())
                                                                      .orderBusinessId("PMHD-332441-3")
                                                                      .positionId(UUID.randomUUID())))
                                                      .status(ExamStatus.CONFORM)
                                             );
    }
}
