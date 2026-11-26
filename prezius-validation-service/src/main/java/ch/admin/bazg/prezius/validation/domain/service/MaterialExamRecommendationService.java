package ch.admin.bazg.prezius.validation.domain.service;


import ch.admin.bazg.prezius.validation.domain.valueobject.RiskProfile;

import java.util.List;
import java.util.Map;
import java.util.function.ToIntFunction;

public class MaterialExamRecommendationService {

    private static final List<BatchSizeRange> recommendationMatrix = List.of(
            new BatchSizeRange(1, 1, Map.of(RiskProfile.LOW, 1, RiskProfile.MEDIUM, 1, RiskProfile.HIGH, 1), 1),
            new BatchSizeRange(2, 8, Map.of(RiskProfile.LOW, 2, RiskProfile.MEDIUM, 2, RiskProfile.HIGH, 2), 1),
            new BatchSizeRange(9, 15, Map.of(RiskProfile.LOW, 2, RiskProfile.MEDIUM, 2, RiskProfile.HIGH, 3), 1),
            new BatchSizeRange(16, 25, Map.of(RiskProfile.LOW, 2, RiskProfile.MEDIUM, 3, RiskProfile.HIGH, 5), 1),
            new BatchSizeRange(26, 50, Map.of(RiskProfile.LOW, 2, RiskProfile.MEDIUM, 5, RiskProfile.HIGH, 8), 1),
            new BatchSizeRange(51, 90, Map.of(RiskProfile.LOW, 2, RiskProfile.MEDIUM, 5, RiskProfile.HIGH, 13), 1),
            new BatchSizeRange(91, 150, Map.of(RiskProfile.LOW, 3, RiskProfile.MEDIUM, 8, RiskProfile.HIGH, 20), 1),
            new BatchSizeRange(151, 280, Map.of(RiskProfile.LOW, 5, RiskProfile.MEDIUM, 13, RiskProfile.HIGH, 32), 1),
            new BatchSizeRange(281, 500, Map.of(RiskProfile.LOW, 5, RiskProfile.MEDIUM, 20, RiskProfile.HIGH, 50), 2),
            new BatchSizeRange(501, 1200, Map.of(RiskProfile.LOW, 8, RiskProfile.MEDIUM, 32, RiskProfile.HIGH, 80), 2),
            new BatchSizeRange(1201, 3200, Map.of(RiskProfile.LOW, 13, RiskProfile.MEDIUM, 50, RiskProfile.HIGH, 125), 3),
            new BatchSizeRange(3201, 10000, Map.of(RiskProfile.LOW, 13, RiskProfile.MEDIUM, 80, RiskProfile.HIGH, 200), 4),
            new BatchSizeRange(10001, Integer.MAX_VALUE, Map.of(RiskProfile.LOW, 20, RiskProfile.MEDIUM, 125, RiskProfile.HIGH, 315), 5)
                                                                            );

    public static int getRecommendedScreeningTestCount(int pieceCount, int batchCount, final ch.admin.bazg.prezius.validation.domain.valueobject.RiskProfile riskProfile) {
        return getRecommendedCount(pieceCount, batchCount,
                                   range -> range.riskProfileRecommendedScreeningTestCountMap().get(riskProfile == ch.admin.bazg.prezius.validation.domain.valueobject.RiskProfile.NO_DATA ? RiskProfile.HIGH : riskProfile));
    }

    public static int getRecommendedAnalysisCount(int pieceCount, int batchCount) {
        return getRecommendedCount(pieceCount, batchCount, BatchSizeRange::recommendedAnalysisCount);
    }

    private static int getRecommendedCount(int pieceCount, int batchCount, ToIntFunction<BatchSizeRange> getCount) {
        if (batchCount <= 0 || pieceCount <= 0) {
            return 0;
        }
        int batchSize = (int) Math.ceil((double) pieceCount / batchCount);

        return recommendationMatrix.stream()
                                   .filter(range -> range.isInRange(batchSize))
                                   .findFirst()
                                   .map(range -> getCount.applyAsInt(range) * batchCount)
                                   .orElse(0);
    }

    private record BatchSizeRange(
            int lowerBound,
            int upperBound,
            Map<RiskProfile, Integer> riskProfileRecommendedScreeningTestCountMap,
            int recommendedAnalysisCount
    ) {
        public boolean isInRange(int numberOfPieces) {
            return numberOfPieces >= lowerBound && numberOfPieces <= upperBound;
        }
    }
}
