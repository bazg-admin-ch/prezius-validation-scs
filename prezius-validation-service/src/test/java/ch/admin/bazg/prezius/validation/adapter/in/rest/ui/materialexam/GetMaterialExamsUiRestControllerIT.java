package ch.admin.bazg.prezius.validation.adapter.in.rest.ui.materialexam;

import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;
import ch.admin.bazg.prezius.validation.application.ports.in.query.GetMaterialExamDetailsQuery;
import ch.admin.bazg.prezius.validation.common.ITBase;
import ch.admin.bazg.prezius.validation.domain.valueobject.MaterialExamDetails;
import ch.admin.bit.jeap.security.resource.semanticAuthentication.SemanticApplicationRole;
import ch.admin.bit.jeap.security.resource.token.JeapAuthenticationToken;
import ch.admin.bit.jeap.security.test.resource.JeapAuthenticationTestTokenBuilder;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
class GetMaterialExamsUiRestControllerIT extends ITBase {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GetMaterialExamDetailsQuery getMaterialExamDetailsQuery;

    private static final SemanticApplicationRole PREZIUS_READ_ROLE = SemanticApplicationRole.builder()
                                                                                            .system("prezius")
                                                                                            .resource("materialexam")
                                                                                            .operation("read")
                                                                                            .build();

    private static final SemanticApplicationRole PREZIUS_TEST_ROLE = SemanticApplicationRole.builder()
                                                                                            .system("prezius")
                                                                                            .resource("materialexam")
                                                                                            .operation("test")
                                                                                            .build();

    private static final UUID ORDER_ID = UUID.randomUUID();
    private static final String URL = "/api/ui/orders/%s/materialexams".formatted(ORDER_ID);

    @Test
    void findAllByOrderId_whenExists_thenReturnStatusOk() {
        final MaterialExamDetails materialExamDetails = generateMaterialExamDetails();
        when(getMaterialExamDetailsQuery.getByOrderId(eq(ORDER_ID), any())).thenReturn(List.of(materialExamDetails));

        final JeapAuthenticationToken authenticationToken = JeapAuthenticationTestTokenBuilder.create().withUserRoles(PREZIUS_READ_ROLE).build();
        assertDoesNotThrow(() -> {
            this.mockMvc.perform(get(URL).with(authentication(authenticationToken)))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$[0].recommendedScreeningTestCount", equalTo(32)))
                        .andExpect(jsonPath("$[0].certificateRequiredBySystem", equalTo(materialExamDetails.materialExam().isCertificateRequiredBySystem())))
                        .andExpect(jsonPath("$[0].certificateRequiredByEmployee", equalTo(materialExamDetails.materialExam().isCertificateRequiredByEmployee())));
        });
    }

    @Test
    void findAllByOrderId_whenRoleIsOk_thenResolveCorrectAuthorizationInfo() {
        when(getMaterialExamDetailsQuery.getByOrderId(eq(ORDER_ID), any())).thenReturn(List.of(generateMaterialExamDetails()));

        final JeapAuthenticationToken authenticationToken = JeapAuthenticationTestTokenBuilder.create().withUserRoles(PREZIUS_READ_ROLE).build();
        assertDoesNotThrow(() -> {
            this.mockMvc.perform(get(URL).with(authentication(authenticationToken)))
                        .andExpect(status().isOk());
        });

        final var authInfoArgumentCaptor = ArgumentCaptor.forClass(AuthorizationInfo.class);
        verify(getMaterialExamDetailsQuery).getByOrderId(eq(ORDER_ID), authInfoArgumentCaptor.capture());
        assertThat(authInfoArgumentCaptor.getValue()).isEqualTo(AuthorizationInfo.createCanAccessAll());
    }

    @Test
    void findAllByOrderId_whenMissingRole_thenReturnForbidden() {
        final JeapAuthenticationToken authenticationToken = JeapAuthenticationTestTokenBuilder.create().withUserRoles(PREZIUS_TEST_ROLE).build();
        assertDoesNotThrow(() -> {
            this.mockMvc.perform(get(URL).with(authentication(authenticationToken)))
                        .andExpect(status().isForbidden());
        });
    }

    private MaterialExamDetails generateMaterialExamDetails() {
        final var generatedMaterialExam = materialExamGenerator.generate(formalExamBuilder -> formalExamBuilder
                                                                                 .comments("buongiorno")
                                                                                 .certificateRequiredByEmployee(true)
                                                                                 .certificateRequiredBySystem(true)
                                                                                 .positionContext(positionContextGenerator.generate(
                                                                                         positionContextBuilder -> positionContextBuilder
                                                                                                 .orderId(UUID.randomUUID())
                                                                                                 .orderBusinessId("PMHD-332416-3")
                                                                                                 .positionId(UUID.randomUUID())
                                                                                                                                   ))
                                                                        );
        return MaterialExamDetails.builder()
                                  .materialExam(generatedMaterialExam)
                                  .positionNumber(1)
                                  .recommendedScreeningTestCount(32)
                                  .recommendedAnalysisCount(3)
                                  .build();
    }

}
