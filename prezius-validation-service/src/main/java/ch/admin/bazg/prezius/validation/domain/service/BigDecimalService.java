package ch.admin.bazg.prezius.validation.domain.service;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class BigDecimalService {
    public static BigDecimal roundQuarterUp(BigDecimal value) {
        BigDecimal quarter = new BigDecimal("0.25");
        BigDecimal scaledValue = value.divide(quarter, 0, RoundingMode.UP);
        BigDecimal result = scaledValue.multiply(quarter);
        return result.setScale(2, RoundingMode.FLOOR);
    }
}
