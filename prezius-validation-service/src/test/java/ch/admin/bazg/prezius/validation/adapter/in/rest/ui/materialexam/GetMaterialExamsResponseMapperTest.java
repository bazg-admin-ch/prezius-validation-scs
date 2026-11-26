package ch.admin.bazg.prezius.validation.adapter.in.rest.ui.materialexam;

import ch.admin.bazg.prezius.validation.domain.MaterialExamGenerator;
import ch.admin.bazg.prezius.validation.domain.valueobject.MaterialExamDetails;
import ch.admin.bazg.prezius.validation.domain.valueobject.Position;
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
@SpringBootTest(classes = {GetMaterialExamsResponseMapperImpl.class, MaterialExamGenerator.class, PositionContextGenerator.class})
@RequiredArgsConstructor(onConstructor_ = @Autowired)
class GetMaterialExamsResponseMapperTest {

    private final PositionContextGenerator positionContextGenerator;
    private final MaterialExamGenerator materialExamGenerator;
    private final GetMaterialExamsResponseMapper mapperUnderTest;

    @Test
    void toResponseDtoList_whenCalled_thenMappedCorrectly() {
        final var generatedMaterialExam = materialExamGenerator.generate(materialExamBuilder -> materialExamBuilder
                                                                                 .comments("hello there")
                                                                                 .screeningTestCount(6)
                                                                                 .destructiveAnalysisRequired(true)
                                                                                 .certificateRequiredBySystem(true)
                                                                                 .certificateRequiredByEmployee(true)
                                                                                 .positionContext(positionContextGenerator.generate(
                                                                                         positionContextBuilder -> positionContextBuilder
                                                                                                 .orderId(UUID.randomUUID())
                                                                                                 .orderBusinessId("PMHM-240852-3")
                                                                                                 .positionId(UUID.randomUUID())
                                                                                                                                   ))
                                                                        );
        final var inputMaterialExamDetails = MaterialExamDetails.builder()
                                                                .materialExam(generatedMaterialExam)
                                                                .positionNumber(3)
                                                                .recommendedScreeningTestCount(4)
                                                                .recommendedAnalysisCount(10)
                                                                .build();

        final List<GetMaterialExamResponseDto> mappedResponseDtoList = mapperUnderTest.toResponseDtoList(List.of(inputMaterialExamDetails));
        final var expectedMaterialExamResponseDto = GetMaterialExamResponseDto.builder()
                                                                              .id(inputMaterialExamDetails.materialExam().getId())
                                                                              .orderBusinessId(inputMaterialExamDetails.materialExam().getPositionContext().getOrderBusinessId())
                                                                              .orderId(inputMaterialExamDetails.materialExam().getPositionContext().getOrderId())
                                                                              .positionId(inputMaterialExamDetails.materialExam().getPositionContext().getPositionId())
                                                                              .positionNumber(inputMaterialExamDetails.positionNumber())
                                                                              .status(inputMaterialExamDetails.materialExam().getStatus())
                                                                              .screeningTestCount(inputMaterialExamDetails.materialExam().getScreeningTestCount())
                                                                              .destructiveAnalysisRequired(inputMaterialExamDetails.materialExam().isDestructiveAnalysisRequired())
                                                                              .recommendedScreeningTestCount(inputMaterialExamDetails.recommendedScreeningTestCount())
                                                                              .recommendedAnalysisCount(inputMaterialExamDetails.recommendedAnalysisCount())
                                                                              .certificateRequiredByEmployee(inputMaterialExamDetails.materialExam().isCertificateRequiredByEmployee())
                                                                              .certificateRequiredBySystem(inputMaterialExamDetails.materialExam().isCertificateRequiredBySystem())
                                                                              .comments(inputMaterialExamDetails.materialExam().getComments())
                                                                              .creationDate(inputMaterialExamDetails.materialExam().getCreationDate())
                                                                              .hasReferencedAnalysisOrder(false)
                                                                              .build();

        assertThat(mappedResponseDtoList).isEqualTo(List.of(expectedMaterialExamResponseDto));
    }

    @Test
    void toResponseDtoList_whenAnalysisOrderReferenceIsPresent_thenSetHasLinkedAnalysisOrderToTrue() {
        final var inputMaterialExamDetails = MaterialExamDetails.builder()
                                                                .analysisOrderReference(new Position.AnalysisOrderReference(UUID.randomUUID(), "b"))
                                                                .build();

        final List<GetMaterialExamResponseDto> mappedResponseDtoList = mapperUnderTest.toResponseDtoList(List.of(inputMaterialExamDetails));

        assertThat(mappedResponseDtoList.getFirst().hasReferencedAnalysisOrder()).isTrue();
    }

}
