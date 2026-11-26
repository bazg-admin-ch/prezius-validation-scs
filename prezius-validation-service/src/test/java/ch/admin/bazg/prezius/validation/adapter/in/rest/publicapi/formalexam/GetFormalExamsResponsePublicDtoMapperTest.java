package ch.admin.bazg.prezius.validation.adapter.in.rest.publicapi.formalexam;

import ch.admin.bazg.prezius.validation.domain.ExamStatus;
import ch.admin.bazg.prezius.validation.domain.FormalExamGenerator;
import ch.admin.bazg.prezius.validation.generators.PositionContextGenerator;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
@SpringBootTest(classes = {GetFormalExamsResponsePublicDtoMapperImpl.class, FormalExamGenerator.class, PositionContextGenerator.class})
@RequiredArgsConstructor(onConstructor_ = @Autowired)
class GetFormalExamsResponsePublicDtoMapperTest {

    private final FormalExamGenerator formalExamGenerator;
    private final PositionContextGenerator positionContextGenerator;
    private final GetFormalExamsResponsePublicDtoMapper mapperUnderTest;

    @Test
    void toResponseDtoList_whenCalled_thenMappedCorrectly() {
        final UUID positionId = UUID.randomUUID();
        final var generatedFormalExam = formalExamGenerator.generate(formalExamBuilder -> formalExamBuilder
                                                                             .status(ExamStatus.NOT_CONFORM)
                                                                             .positionContext(positionContextGenerator.generate(
                                                                                     positionContextBuilder -> positionContextBuilder.positionId(positionId)))
                                                                    );

        final GetFormalExamResponsePublicDto mappedResponseDto = mapperUnderTest.toResponseDto(generatedFormalExam);
        final GetFormalExamResponsePublicDto expectedResponseDto = GetFormalExamResponsePublicDto.builder()
                                                                                                 .positionId(positionId)
                                                                                                 .status(ExamStatus.NOT_CONFORM)
                                                                                                 .build();
        assertThat(mappedResponseDto).isEqualTo(expectedResponseDto);
    }
}
