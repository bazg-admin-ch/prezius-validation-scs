package ch.admin.bazg.prezius.validation.domain;

import ch.admin.bazg.prezius.validation.generators.PositionContextGenerator;
import ch.admin.bazg.prezius.validation.generators.model.AuditMetadataGenerator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class ComplaintTest {

    private final ComplaintGenerator complaintGenerator = new ComplaintGenerator();
    private final PositionContextGenerator positionContextGenerator = new PositionContextGenerator();
    private final AuditMetadataGenerator auditMetadataGenerator = new AuditMetadataGenerator();

    @Test
    void createNew_whenInputValid_thenCreateNewFormalExam() {
        final var positionContext = positionContextGenerator.generate();

        final Complaint complaint = Complaint.createNew(positionContext);

        assertThat(complaint.getId()).isNotNull();
        assertThat(complaint.getImmediateCompliance()).isNull();
        assertThat(complaint.getContestedBatchCount()).isNull();
        assertThat(complaint.getContestedPieceCount()).isNull();
        assertThat(complaint.getDescription()).isNull();
        assertThat(complaint.getComplaintControlFeeHours()).isEqualTo(BigDecimal.ZERO);
        assertThat(complaint.getAuditMetadata()).isNotNull();
        assertThat(complaint.getPositionContext()).isEqualTo(positionContext);
    }

    @Test
    void update_whenCalled_thenUpdateFields() {
        final var complaint = complaintGenerator.generate();

        complaint.update(true, 44, 55, "my descr", BigDecimal.valueOf(66));

        assertThat(complaint.getImmediateCompliance()).isTrue();
        assertThat(complaint.getContestedBatchCount()).isEqualTo(44);
        assertThat(complaint.getContestedPieceCount()).isEqualTo(55);
        assertThat(complaint.getDescription()).isEqualTo("my descr");
    }

    @ParameterizedTest(name = "Should round {0} to {1}")
    @CsvSource({
            "1.0, 1.00",
            "1.01, 1.25",
            "1.24, 1.25",
            "1.25, 1.25",
            "1.26, 1.50",
            "1.49, 1.50",
            "1.5, 1.50",
            "1.51, 1.75",
            "1.74, 1.75",
            "1.75, 1.75",
            "1.76, 2.00",
            "1.99, 2.00",
    })
    void update_whenComplaintControlFeeHoursPassed_thenRoundToQuarter(final BigDecimal inputValue, final BigDecimal expectedUpdatedValue) {
        final var complaint = complaintGenerator.generate();

        complaint.update(true, 0, 0, null, inputValue);

        assertThat(complaint.getComplaintControlFeeHours()).isEqualTo(expectedUpdatedValue);
    }

    @Test
    void updateAuditMetadata_whenCalled_thenUpdateAuditMetadata() {
        final var complaint = complaintGenerator.generate(c -> c.auditMetadata(null));
        final var auditMetadata = auditMetadataGenerator.generate();

        complaint.updateAuditMetadata(auditMetadata);

        assertThat(complaint.getAuditMetadata()).isEqualTo(auditMetadata);
    }

    @Test
    void updatePositionContext_whenCalled_thenUpdateAuditMetadata() {
        final var complaint = complaintGenerator.generate(c -> c.positionContext(null));
        final var positionContext = positionContextGenerator.generate();

        complaint.updatePositionContext(positionContext);

        assertThat(complaint.getPositionContext()).isEqualTo(positionContext);
    }

}