package ch.admin.bazg.prezius.validation.domain.domainservice;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

class OrderTypeServiceTest {

    @ParameterizedTest(name = "When orderType is {0} then return {1}")
    @CsvSource({
            "HALLMARKING, true",
            "OTHER, false"
    })
    void isSupportedOrderType(final String orderTypeValue, final boolean expectedIsSupported) {
        assertThat(OrderTypeService.isSupportedOrderType(orderTypeValue)).isEqualTo(expectedIsSupported);
    }

}