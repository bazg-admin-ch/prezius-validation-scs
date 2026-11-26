package ch.admin.bazg.prezius.validation.adapter.in.rest.ui.formalexam;

import ch.admin.bazg.prezius.validation.domain.FormalExamGenerator;
import ch.admin.bazg.prezius.validation.domain.valueobject.FormalExamDetails;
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
@SpringBootTest(classes = {GetFormalExamsResponseMapperImpl.class, FormalExamGenerator.class, PositionContextGenerator.class})
@RequiredArgsConstructor(onConstructor_ = @Autowired)
class GetFormalExamsResponseMapperTest {

    private final FormalExamGenerator formalExamGenerator;
    private final PositionContextGenerator positionContextGenerator;
    private final GetFormalExamsResponseMapper mapperUnderTest;

    @Test
    void toResponseDtoList_whenCalled_thenMappedCorrectly() {
        final var generatedFormalExam = formalExamGenerator.generate(formalExamBuilder -> formalExamBuilder
                                                                             .examCount(3)
                                                                             .comments("a boring test comment")
                                                                             .positionContext(positionContextGenerator.generate(
                                                                                     positionContextBuilder -> positionContextBuilder
                                                                                             .orderId(UUID.randomUUID())
                                                                                             .orderBusinessId("PMHD-33241-3")
                                                                                             .positionId(UUID.randomUUID())
                                                                                                                               ))
                                                                    );
        final var inputFormalExamDetails = FormalExamDetails.builder()
                                                            .formalExam(generatedFormalExam)
                                                            .responsibilityMark("123472")
                                                            .positionPieceCount(4)
                                                            .positionNumber(2)
                                                            .build();

        final List<GetFormalExamResponseDto> mappedResponseDto = mapperUnderTest.toResponseDtoList(List.of(inputFormalExamDetails));
        final GetFormalExamResponseDto expectedResponseDto = GetFormalExamResponseDto.builder()
                                                                                     .id(inputFormalExamDetails.formalExam().getId())
                                                                                     .orderBusinessId(inputFormalExamDetails.formalExam().getPositionContext().getOrderBusinessId())
                                                                                     .orderId(inputFormalExamDetails.formalExam().getPositionContext().getOrderId())
                                                                                     .positionId(inputFormalExamDetails.formalExam().getPositionContext().getPositionId())
                                                                                     .positionNumber(inputFormalExamDetails.positionNumber())
                                                                                     .status(inputFormalExamDetails.formalExam().getStatus())
                                                                                     .responsibilityMark(inputFormalExamDetails.responsibilityMark())
                                                                                     .examCount(inputFormalExamDetails.formalExam().getExamCount())
                                                                                     .comments(inputFormalExamDetails.formalExam().getComments())
                                                                                     .creationDate(inputFormalExamDetails.formalExam().getCreationDate())
                                                                                     .positionPieceCount(inputFormalExamDetails.positionPieceCount())
                                                                                     .build();
        assertThat(mappedResponseDto).isEqualTo(List.of(expectedResponseDto));
    }
}
