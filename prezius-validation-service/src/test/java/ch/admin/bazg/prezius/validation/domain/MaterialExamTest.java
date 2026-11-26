package ch.admin.bazg.prezius.validation.domain;

import ch.admin.bazg.prezius.validation.generators.PositionContextGenerator;
import ch.admin.bazg.prezius.validation.generators.model.AuditMetadataGenerator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class MaterialExamTest {

    private final MaterialExamGenerator materialExamGenerator = new MaterialExamGenerator();
    private final AuditMetadataGenerator auditMetadataGenerator = new AuditMetadataGenerator();
    private final PositionContextGenerator positionContextGenerator = new PositionContextGenerator();

    @Test
    void createNew_whenInputValid_thenCreateNewFormalExam() {
        final MaterialExam materialExam = MaterialExam.createNew(false);

        assertThat(materialExam.getId()).isNotNull();
        assertThat(materialExam.isDestructiveAnalysisRequired()).isFalse();
        assertThat(materialExam.getScreeningTestCount()).isZero();
        assertThat(materialExam.isCertificateRequiredByEmployee()).isFalse();
        assertThat(materialExam.getComments()).isNull();
        assertThat(materialExam.getStatus()).isEqualTo(ExamStatus.ONGOING);
        assertThat(materialExam.getAuditMetadata()).isNotNull();
        assertThat(materialExam.getDeletionDate()).isNull();
        assertThat(materialExam.getPositionContext()).isNull();
        assertThat(materialExam.getCreationDate())
                .isBefore(LocalDateTime.now().plusMinutes(1))
                .isAfter(LocalDateTime.now().minusSeconds(1));
    }

    @Test
    void update_whenCalled_thenUpdateFields() {
        final var materialExam = materialExamGenerator.generate(me -> me.destructiveAnalysisRequired(false));

        materialExam.update(true, ExamStatus.CONFORM, true, 67, "my comment");

        assertThat(materialExam.isDestructiveAnalysisRequired()).isTrue();
        assertThat(materialExam.isCertificateRequiredByEmployee()).isTrue();
        assertThat(materialExam.getScreeningTestCount()).isEqualTo(67);
        assertThat(materialExam.getStatus()).isEqualTo(ExamStatus.CONFORM);
        assertThat(materialExam.getComments()).isEqualTo("my comment");
    }

    @ParameterizedTest(name = "When bySystem {0} and byEmployee {1}, then return {2}")
    @CsvSource({
            "true, true, true",
            "true, false, true",
            "false, true, true",
            "false, false, false",
    })
    void isCertificateRequired(final boolean certificateRequiredBySystem, final boolean certificateRequiredByEmployee,
                                            final boolean expectedCertificateRequired) {
        final var materialExam = materialExamGenerator.generate(v -> v
                .certificateRequiredBySystem(certificateRequiredBySystem)
                .certificateRequiredByEmployee(certificateRequiredByEmployee)
        );

        assertThat(materialExam.isCertificateRequired()).isEqualTo(expectedCertificateRequired);
    }

    @Test
    void updateAuditMetadata_whenCalled_thenUpdateAuditMetadata() {
        final var materialExam = materialExamGenerator.generate(c -> c.auditMetadata(null));
        final var auditMetadata = auditMetadataGenerator.generate();

        materialExam.updateAuditMetadata(auditMetadata);

        assertThat(materialExam.getAuditMetadata()).isEqualTo(auditMetadata);
    }

    @Test
    void updatePositionContext_whenCalled_thenUpdateAuditMetadata() {
        final var materialExam = materialExamGenerator.generate(c -> c.positionContext(null));
        final var positionContext = positionContextGenerator.generate();

        materialExam.updatePositionContext(positionContext);

        assertThat(materialExam.getPositionContext()).isEqualTo(positionContext);
    }

}
