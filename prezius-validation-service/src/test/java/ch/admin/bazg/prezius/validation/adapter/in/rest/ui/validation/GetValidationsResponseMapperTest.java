package ch.admin.bazg.prezius.validation.adapter.in.rest.ui.validation;


import ch.admin.bazg.prezius.validation.domain.ExamStatus;
import ch.admin.bazg.prezius.validation.domain.ValidationGenerator;
import ch.admin.bazg.prezius.validation.domain.valueobject.Position;
import ch.admin.bazg.prezius.validation.domain.valueobject.RiskProfile;
import ch.admin.bazg.prezius.validation.domain.valueobject.ValidationDetails;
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
@SpringBootTest(classes = {GetValidationsResponseMapperImpl.class, ValidationGenerator.class, PositionContextGenerator.class})
@RequiredArgsConstructor(onConstructor_ = @Autowired)
class GetValidationsResponseMapperTest {

    private final GetValidationsResponseMapper mapperUnderTest;
    private final PositionContextGenerator positionContextGenerator;
    private final ValidationGenerator validationGenerator;

    @Test
    void toResponseDtoList_whenCalled_thenMappedCorrectly() {
        final var generatedValidation = validationGenerator.generate(validationBuilder -> validationBuilder
                                                                             .comments("👀")
                                                                             .controlSampleCount(11)
                                                                             .certificateRequired(true)
                                                                             .certificateUploaded(true)
                                                                             .status(ExamStatus.CONFORM)
                                                                             .positionContext(positionContextGenerator.generate(
                                                                                     positionContextBuilder -> positionContextBuilder
                                                                                             .orderId(UUID.randomUUID())
                                                                                             .orderBusinessId("PMHM-420420-69")
                                                                                             .positionId(UUID.randomUUID())
                                                                                                                               ))
                                                                    );
        final var inputValidationDetails = ValidationDetails.builder()
                                                            .validation(generatedValidation)
                                                            .positionNumber(3)
                                                            .riskProfile(RiskProfile.HIGH)
                                                            .analysisOrderReference(new Position.AnalysisOrderReference(UUID.randomUUID(), "analysisId"))
                                                            .build();

        final List<GetValidationResponseDto> mappedResponseDtoList = mapperUnderTest.toResponseDtoList(List.of(inputValidationDetails));

        final var expectedValidationResponseDto = GetValidationResponseDto.builder()
                                                                          .id(generatedValidation.getId())
                                                                          .orderBusinessId(generatedValidation.getPositionContext().getOrderBusinessId())
                                                                          .orderId(generatedValidation.getPositionContext().getOrderId())
                                                                          .positionId(generatedValidation.getPositionContext().getPositionId())
                                                                          .positionNumber(3)
                                                                          .status(generatedValidation.getStatus())
                                                                          .controlSampleCount(generatedValidation.getControlSampleCount())
                                                                          .orderRiskProfile(RiskProfile.HIGH)
                                                                          .comments(generatedValidation.getComments())
                                                                          .creationDate(generatedValidation.getCreationDate())
                                                                          .certificateRequired(generatedValidation.isCertificateRequired())
                                                                          .certificateUploaded(generatedValidation.isCertificateUploaded())
                                                                          .certificateCheckStatus(generatedValidation.getCertificateCheckStatus())
                                                                          .analysisOrderReference(new GetValidationResponseDto.AnalysisOrderReferenceDto(
                                                                                  inputValidationDetails.analysisOrderReference().orderId(),
                                                                                  inputValidationDetails.analysisOrderReference().orderBusinessId()))
                                                                          .build();

        assertThat(mappedResponseDtoList).isEqualTo(List.of(expectedValidationResponseDto));
    }

}
