package ch.admin.bazg.prezius.validation.adapter.in.rest.ui.materialexam;

import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;
import ch.admin.bazg.prezius.validation.application.ports.in.usecase.UpdateMaterialExamUseCase;
import ch.admin.bazg.prezius.validation.domain.ExamStatus;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

@ActiveProfiles("test")
@SpringBootTest(classes = {UpdateMaterialExamRequestMapperImpl.class})
@RequiredArgsConstructor(onConstructor_ = @Autowired)
class UpdateMaterialExamRequestMapperTest {

    private final UpdateMaterialExamRequestMapper mapperUnderTest;

    @Test
    void toInput_whenUpdateDtoPassed_thenMappedCorrectly() {
        final var updateDto = MaterialExamUpdateDto.builder()
                .status(ExamStatus.CONFORM)
                .screeningTestCount(4)
                .destructiveAnalysisRequired(true)
                .certificateRequiredByEmployee(true)
                .comments("rice up let's goooo")
                .build();
        final AuthorizationInfo authorizationInfo = mock();
        final UUID materialExamId = UUID.randomUUID();

        final UpdateMaterialExamUseCase.Input mappedInput = mapperUnderTest.toInput(updateDto, materialExamId, authorizationInfo);

        final var expectedInput = UpdateMaterialExamUseCase.Input.builder()
                .status(ExamStatus.CONFORM)
                .screeningTestCount(4)
                .destructiveAnalysisRequired(true)
                .certificateRequiredByEmployee(true)
                .comments("rice up let's goooo")
                .authorizationInfo(authorizationInfo)
                .materialExamId(materialExamId)
                .build();
        assertThat(mappedInput).isEqualTo(expectedInput);
    }

}
