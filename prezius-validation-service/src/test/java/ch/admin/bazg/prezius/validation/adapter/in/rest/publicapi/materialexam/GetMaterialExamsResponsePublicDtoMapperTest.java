package ch.admin.bazg.prezius.validation.adapter.in.rest.publicapi.materialexam;

import ch.admin.bazg.prezius.validation.domain.ExamStatus;
import ch.admin.bazg.prezius.validation.domain.MaterialExamGenerator;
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
@SpringBootTest(classes = {GetMaterialExamsResponsePublicDtoMapperImpl.class, MaterialExamGenerator.class, PositionContextGenerator.class})
@RequiredArgsConstructor(onConstructor_ = @Autowired)
class GetMaterialExamsResponsePublicDtoMapperTest {

    private final PositionContextGenerator positionContextGenerator;
    private final MaterialExamGenerator materialExamGenerator;
    private final GetMaterialExamsResponsePublicDtoMapper mapperUnderTest;

    @Test
    void toResponseDtoList_whenNotEmptyListPassed_thenMappedCorrectly() {
        final UUID positionId = UUID.randomUUID();
        final var inputMaterialExam = materialExamGenerator.generate(materialExamBuilder -> materialExamBuilder
                                                                             .status(ExamStatus.NOT_CONFORM)
                                                                             .positionContext(positionContextGenerator.generate(
                                                                                     positionContextBuilder -> positionContextBuilder.positionId(positionId)))
                                                                    );
        final List<GetMaterialExamResponsePublicDto> mappedResponseDto = mapperUnderTest.toResponseDtoList(List.of(inputMaterialExam));
        final List<GetMaterialExamResponsePublicDto> expectedResponseDto = List.of(GetMaterialExamResponsePublicDto.builder()
                                                                                                                   .positionId(positionId)
                                                                                                                   .status(ExamStatus.NOT_CONFORM)
                                                                                                                   .certificateRequiredByEmployee(false)
                                                                                                                   .build());
        assertThat(mappedResponseDto).isEqualTo(expectedResponseDto);
    }

}
