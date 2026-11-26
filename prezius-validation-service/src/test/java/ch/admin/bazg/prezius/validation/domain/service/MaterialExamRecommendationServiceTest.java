package ch.admin.bazg.prezius.validation.domain.service;

import ch.admin.bazg.prezius.validation.domain.valueobject.RiskProfile;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class MaterialExamRecommendationServiceTest {

    @ParameterizedTest(name = "Should calculate the recommended screening test count: pieceCount: {0}, batchCount: {1}, RiskProfile: {2}, result: {3}")
    @MethodSource("provideValuesRecommendedScreeningTestCount")
    void testRecommendedScreeningTestCountDeprecated(final int pieceCount, final int batchCount, final RiskProfile riskProfile, final int result) {
        final int recommendedScreeningTestCount = MaterialExamRecommendationService.getRecommendedScreeningTestCount(pieceCount, batchCount, riskProfile);
        assertThat(recommendedScreeningTestCount).isEqualTo(result);
    }

    @ParameterizedTest(name = "Should calculate the recommended screening test count: pieceCount: {0}, batchCount: {1}, RiskProfile: {2}, result: {3}")
    @CsvSource({
            "0, 1, LOW, 0",
            "1, 0, LOW, 0",
            "1, 1, LOW, 1",
            "2, 2, LOW, 2",
            "16, 1, MEDIUM, 3",
            "16, 1, HIGH, 5",
            "16, 1, NO_DATA, 5",
            "25, 1, MEDIUM, 3",
    })
    void testRecommendedScreeningTestCount(final int pieceCount, final int batchCount, final RiskProfile riskProfile, final int result) {
        final int recommendedScreeningTestCount = MaterialExamRecommendationService.getRecommendedScreeningTestCount(pieceCount, batchCount, riskProfile);
        assertThat(recommendedScreeningTestCount).isEqualTo(result);
    }

    @ParameterizedTest(name = "Should return the recommended analysis count: pieceCount: {0}, batchCount: {1}, result: {2}")
    @MethodSource("provideValuesGetRecommendedAnalysisCount")
    void testGetRecommendedAnalysisCount(final int pieceCount, final int batchCount, final int result) {
        final int recommendedAnalysisCount = MaterialExamRecommendationService.getRecommendedAnalysisCount(pieceCount, batchCount);
        assertThat(recommendedAnalysisCount).isEqualTo(result);
    }

    private static Stream<Arguments> provideValuesRecommendedScreeningTestCount() {
        return Stream.of(
                Arguments.of(0, 1, RiskProfile.LOW, 0),
                Arguments.of(1, 0, RiskProfile.LOW, 0),
                Arguments.of(1, 1, RiskProfile.LOW, 1),
                Arguments.of(2, 2, RiskProfile.LOW, 2),
                Arguments.of(16, 1, RiskProfile.MEDIUM, 3),
                Arguments.of(16, 1, RiskProfile.HIGH, 5),
                Arguments.of(16, 1, RiskProfile.NO_DATA, 5),
                Arguments.of(25, 1, RiskProfile.MEDIUM, 3)
                        );
    }

    private static Stream<Arguments> provideValuesGetRecommendedAnalysisCount() {
        return Stream.of(
                Arguments.of(0, 1, 0),
                Arguments.of(1, 0, 0),
                Arguments.of(501, 2, 2),
                Arguments.of(1200, 1, 2),
                Arguments.of(501 * 2, 2, 4)
                        );
    }
}
