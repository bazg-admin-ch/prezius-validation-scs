package ch.admin.bazg.prezius.validation.adapter.in.rest.ui.validation;

import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;
import ch.admin.bazg.prezius.validation.application.ports.in.usecase.UpdateValidationUseCase;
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
@SpringBootTest(classes = {UpdateValidationRequestMapperImpl.class})
@RequiredArgsConstructor(onConstructor_ = @Autowired)
class UpdateValidationRequestMapperTest {

    private final UpdateValidationRequestMapper mapperUnderTest;

    @Test
    void toInput_whenValidationUpdateDtoPassed_whenMappedCorrectly() {
        final var validationUpdateDto = ValidationUpdateDto.builder()
                .status(ExamStatus.CONFORM)
                .controlSampleCount(17)
                .comments("metallo precioso")
                .build();
        final UUID validationId = UUID.randomUUID();
        final AuthorizationInfo authorizationInfo = mock();

        final UpdateValidationUseCase.Input mappedInput = mapperUnderTest.toInput(validationUpdateDto, validationId, authorizationInfo);
        final var expectedInput = UpdateValidationUseCase.Input.builder()
                .authorizationInfo(authorizationInfo)
                .validationId(validationId)
                .status(ExamStatus.CONFORM)
                .controlSampleCount(17)
                .comments("metallo precioso")
                .build();
        assertThat(mappedInput).isEqualTo(expectedInput);
    }

}
