package ch.admin.bazg.prezius.validation.domain.service;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.math.BigDecimal;
import java.util.stream.Stream;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class BigDecimalServiceTest {
    @ParameterizedTest(name = "Should round quarter up: {0} to {1} ")
    @MethodSource("provideValues")
    void testRoundQuarterUp(final String input, final String result) {
        assertThat(new BigDecimal(result)).isEqualTo(BigDecimalService.roundQuarterUp(new BigDecimal(input)));
    }

    private static Stream<Arguments> provideValues() {
        return Stream.of(
                Arguments.of("1", "1.00"),
                Arguments.of("2", "2.00"),
                Arguments.of("0", "0.00"),
                Arguments.of("1.25", "1.25"),
                Arguments.of("2.55", "2.75"),
                Arguments.of("10.001", "10.25"),
                Arguments.of("7.99", "8.00")
                        );
    }
}
