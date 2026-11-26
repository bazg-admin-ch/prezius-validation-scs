package ch.admin.bazg.prezius.validation.adapter.out.rest.prezius.order;

import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.common.domain.order.RiskProfile;
import ch.admin.bazg.prezius.common.dto.HallmarkingOrderPublicRestDto;
import ch.admin.bazg.prezius.common.dto.HallmarkingPositionPublicRestDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
@SpringBootTest(classes = {PublicOrderResponseDtoMapperImpl.class})
class PublicOrderResponseDtoMapperTest {

    @Autowired
    private PublicOrderResponseDtoMapper mapperUnderTest;

    @Test
    void whenCalled_thenReturnMapped() {
        final var positionDto = new HallmarkingPositionPublicRestDto(
                null, null,
                null, 1,
                1, 1,
                null, false, false,
                false, false,
                "respMark", "tool", 2,
                0, false,
                false, false,
                false, true, true, false,
                new HallmarkingPositionPublicRestDto.AnalysisOrderReferenceDto(UUID.randomUUID(), "analysisOrderId"),
                null, null,
                null, null
        );
        final var orderDto = new HallmarkingOrderPublicRestDto(
                UUID.randomUUID(), "order_123", ControlOffice.NOIC,
                null, "intermediary", true,
                true, true, null,
                null,
                null, null,
                null,
                List.of(positionDto), RiskProfile.LOW,
                false
        );

        final var mapped = mapperUnderTest.toModel(orderDto);

        assertThat(mapped.orderId()).isEqualTo(orderDto.id());
        assertThat(mapped.orderBusinessId()).isEqualTo(orderDto.orderBusinessId());
        assertThat(mapped.controlOffice()).isEqualTo(orderDto.office());
        assertThat(mapped.businessPartnerId()).isEqualTo(orderDto.businessPartnerId());
        assertThat(mapped.intermediaryBusinessPartnerId()).isEqualTo(orderDto.intermediaryBusinessPartnerId());
        assertThat(mapped.riskProfile()).isEqualTo(ch.admin.bazg.prezius.validation.domain.valueobject.RiskProfile.LOW);
        assertThat(mapped.positions()).hasSize(1);
        assertThat(mapped.positions().getFirst().id()).isEqualTo(positionDto.id());
        assertThat(mapped.positions().getFirst().number()).isEqualTo(positionDto.number());
        assertThat(mapped.positions().getFirst().responsibilityMark()).isEqualTo(positionDto.responsibilityMark());
        assertThat(mapped.positions().getFirst().batchCount()).isEqualTo(positionDto.batchCount());
        assertThat(mapped.positions().getFirst().pieceCount()).isEqualTo(positionDto.pieceCount());
        assertThat(mapped.positions().getFirst().certificateRequiredBySystem()).isEqualTo(positionDto.certificateRequiredBySystem());
        assertThat(mapped.positions().getFirst().certificateUploaded()).isEqualTo(positionDto.certificateUploaded());
        assertThat(mapped.positions().getFirst().analysisOrderReference().orderId()).isEqualTo(positionDto.analysisOrderReference().orderId());
        assertThat(mapped.positions().getFirst().analysisOrderReference().orderBusinessId()).isEqualTo(positionDto.analysisOrderReference().orderBusinessId());
    }

    @Test
    void toPositionModel_whenAnalysisOrderReferenceIsNull_thenMapWithout() {
        final var positionDto = new HallmarkingPositionPublicRestDto(
                null, null,
                null, 1,
                1, 1,
                null, false, false,
                false, false,
                "respMark", "tool", 2,
                0, false,
                false, false,
                false, true, true,
                false, null,
                null, null,
                null, null
        );

        final var mapped = mapperUnderTest.toPositionModel(positionDto);

        assertThat(mapped.id()).isEqualTo(positionDto.id());
        assertThat(mapped.analysisOrderReference()).isNull();
    }

}
