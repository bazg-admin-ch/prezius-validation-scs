package ch.admin.bazg.prezius.validation.adapter.in.rest.publicapi.complaint;

import ch.admin.bazg.prezius.validation.application.ports.in.query.GetPositionIdComplaintsMapQuery;
import ch.admin.bazg.prezius.validation.domain.ComplaintGenerator;
import ch.admin.bazg.prezius.validation.domain.ExamStatus;
import ch.admin.bazg.prezius.validation.generators.PositionContextGenerator;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
@SpringBootTest(classes = {GetComplaintResponseRestDtoMapperImpl.class})
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
class GetComplaintResponseRestDtoMapperTest {

    private final GetComplaintResponseRestDtoMapper mapperUnderTest;
    private final ComplaintGenerator complaintGenerator = new ComplaintGenerator();
    private final PositionContextGenerator positionContextGenerator = new PositionContextGenerator();

    @Test
    void whenCalled_thenReturnMapped() {
        final var positionId = UUID.randomUUID();
        final var item = new GetPositionIdComplaintsMapQuery.ComplaintOutputItem(
                complaintGenerator.generate(c -> c.positionContext(positionContextGenerator.generate(pc -> pc.positionId(positionId)))),
                ExamStatus.CONFORM,
                ExamStatus.NOT_CONFORM,
                ExamStatus.ONGOING
        );
        final var outputItemMap = Map.of(positionId, item);

        final var mappedMap = mapperUnderTest.toResponseMapDto(outputItemMap);

        assertThat(mappedMap).hasSize(1);
        assertThat(mappedMap.get(positionId).complaintId()).isEqualTo(item.complaint().getId());
        assertThat(mappedMap.get(positionId).orderId()).isEqualTo(item.complaint().getPositionContext().getOrderId());
        assertThat(mappedMap.get(positionId).orderBusinessId()).isEqualTo(item.complaint().getPositionContext().getOrderBusinessId());
        assertThat(mappedMap.get(positionId).positionId()).isEqualTo(positionId);
        assertThat(mappedMap.get(positionId).formalExamStatus()).isEqualTo(item.formalExamStatus());
        assertThat(mappedMap.get(positionId).materialExamStatus()).isEqualTo(item.materialExamStatus());
        assertThat(mappedMap.get(positionId).validationStatus()).isEqualTo(item.validationStatus());
        assertThat(mappedMap.get(positionId).immediateCompliance()).isEqualTo(item.complaint().getImmediateCompliance());
        assertThat(mappedMap.get(positionId).contestedBatchCount()).isEqualTo(item.complaint().getContestedBatchCount());
        assertThat(mappedMap.get(positionId).contestedPieceCount()).isEqualTo(item.complaint().getContestedPieceCount());
        assertThat(mappedMap.get(positionId).description()).isEqualTo(item.complaint().getDescription());
        assertThat(mappedMap.get(positionId).complaintControlFeeHours()).isEqualTo(item.complaint().getComplaintControlFeeHours());
    }

}