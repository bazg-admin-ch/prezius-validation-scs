package ch.admin.bazg.prezius.validation.domain;

import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
class PositionContextTest {

    @Test
    void createNew_whenInputValid_thenCreateNewPositionContext() {
        final UUID positionId = UUID.randomUUID();
        final UUID orderId = UUID.randomUUID();
        final var formalExam = new FormalExam();
        final var materialExam = new MaterialExam();
        final var validation = new Validation();

        final PositionContext positionContext = PositionContext.createNew(
                positionId, orderId, "businessId",
                ControlOffice.GDPC,
                formalExam, materialExam, validation
        );

        assertThat(positionContext.getPositionId()).isEqualTo(positionId);
        assertThat(positionContext.getOrderId()).isEqualTo(orderId);
        assertThat(positionContext.getOrderBusinessId()).isEqualTo("businessId");
        assertThat(positionContext.getControlOffice()).isEqualTo(ControlOffice.GDPC);
        assertThat(positionContext.getCreationDate())
                .isBefore(LocalDateTime.now().plusMinutes(1))
                .isAfter(LocalDateTime.now().minusSeconds(1));
        assertThat(positionContext.getFormalExam()).isEqualTo(formalExam);
        assertThat(positionContext.getMaterialExam()).isEqualTo(materialExam);
        assertThat(positionContext.getValidation()).isEqualTo(validation);
        assertThat(positionContext.getComplaint()).isNull();
    }
  
}