package ch.admin.bazg.prezius.validation.adapter.in.kafka;

import ch.admin.bazg.prezius.validation.generators.event.PreziusOrderMaterialReceivedEventGenerator;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
@SpringBootTest(classes = OrderMaterialReceivedEventMapperImpl.class)
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
class OrderMaterialReceivedEventMapperTest {

    private final OrderMaterialReceivedEventMapper mapperUnderTest;
    private final PreziusOrderMaterialReceivedEventGenerator eventGenerator = new PreziusOrderMaterialReceivedEventGenerator();

    @Test
    void toInput_whenValid_thenReturnMapped() {
        final var orderType = "myType";
        final var event = eventGenerator.generate(e -> {
            e.getOrderReference().setOrderId(UUID.randomUUID().toString());
            e.getOrderReference().setType(orderType);
        });

        final var mapped = mapperUnderTest.toInput(event);

        assertThat(mapped.orderId()).hasToString(event.getReferences().getOrderReference().getOrderId());
        assertThat(mapped.orderType()).isEqualTo(orderType);
    }
}