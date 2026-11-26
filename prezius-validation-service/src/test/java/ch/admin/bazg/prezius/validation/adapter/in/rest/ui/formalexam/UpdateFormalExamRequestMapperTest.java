package ch.admin.bazg.prezius.validation.adapter.in.rest.ui.formalexam;


import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;
import ch.admin.bazg.prezius.validation.application.ports.in.usecase.UpdateFormalExamUseCase;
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
@SpringBootTest(classes = {UpdateFormalExamRequestMapperImpl.class})
@RequiredArgsConstructor(onConstructor_ = @Autowired)
class UpdateFormalExamRequestMapperTest {

    private final UpdateFormalExamRequestMapper mapperUnderTest;

    @Test
    void toInput_whenCalled_thenMappedCorrectly() {
        final var formalExamUpdateDto = FormalExamUpdateDto.builder()
                                                           .status(ExamStatus.CONFORM)
                                                           .examCount(13)
                                                           .comments("I hereby challenge you, UpdateFormalExamRequestMapper, to correctly map this comment")
                                                           .build();
        final UUID formalExamId = UUID.randomUUID();
        final AuthorizationInfo authorizationInfo = mock();

        final UpdateFormalExamUseCase.Input mappedValue = mapperUnderTest.toInput(formalExamUpdateDto, formalExamId, authorizationInfo);

        final var expectedValue = UpdateFormalExamUseCase.Input.builder()
                                                               .formalExamId(formalExamId)
                                                               .authorizationInfo(authorizationInfo)
                                                               .status(ExamStatus.CONFORM)
                                                               .examCount(13)
                                                               .comments("I hereby challenge you, UpdateFormalExamRequestMapper, to correctly map this comment")
                                                               .build();
        assertThat(mappedValue).isEqualTo(expectedValue);
    }

}
