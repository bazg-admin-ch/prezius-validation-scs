package ch.admin.bazg.prezius.validation.adapter.in.rest.publicapi.validation;

import ch.admin.bazg.prezius.validation.domain.ValidationGenerator;
import ch.admin.bazg.prezius.validation.generators.PositionContextGenerator;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
@SpringBootTest(classes = {GetValidationsResponsePublicDtoMapperImpl.class, ValidationGenerator.class, PositionContextGenerator.class})
@RequiredArgsConstructor(onConstructor_ = @Autowired)
class GetValidationsResponsePublicDtoMapperTest {

    private final GetValidationsResponsePublicDtoMapper mapperUnderTest;
    private final PositionContextGenerator positionContextGenerator;
    private final ValidationGenerator validationGenerator;

    @Test
    void toResponseDtoList_whenCalled_thenMappedCorrectly() {
        final var generatedValidation = validationGenerator.generate(materialExamBuilder -> materialExamBuilder
                                                                             .comments("👀")
                                                                             .controlSampleCount(11)
                                                                             .positionContext(positionContextGenerator.generate(
                                                                                     positionContextBuilder -> positionContextBuilder
                                                                                             .positionId(UUID.randomUUID())
                                                                                                                               ))
                                                                    );

        final List<GetValidationResponsePublicDto> mappedResponseDtoList = mapperUnderTest.toResponseDtoList(List.of(generatedValidation));

        final var expectedValidationResponseDto = GetValidationResponsePublicDto.builder()
                                                                                .positionId(generatedValidation.getPositionContext().getPositionId())
                                                                                .status(generatedValidation.getStatus())
                                                                                .build();

        assertThat(mappedResponseDtoList).isEqualTo(List.of(expectedValidationResponseDto));
    }


}
