package ch.admin.bazg.prezius.validation.domain;

import ch.admin.bazg.prezius.validation.generators.PositionContextGenerator;
import ch.admin.bazg.prezius.validation.generators.model.AuditMetadataGenerator;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class FormalExamTest {

    private final FormalExamGenerator formalExamGenerator = new FormalExamGenerator();
    private final AuditMetadataGenerator auditMetadataGenerator = new AuditMetadataGenerator();
    private final PositionContextGenerator positionContextGenerator = new PositionContextGenerator();

    @Test
    void createNew_whenInputValid_thenCreateNewFormalExam() {
        final FormalExam formalExam = FormalExam.createNew();

        assertThat(formalExam.getId()).isNotNull();
        assertThat(formalExam.getExamCount()).isZero();
        assertThat(formalExam.getComments()).isNull();
        assertThat(formalExam.getStatus()).isEqualTo(ExamStatus.ONGOING);
        assertThat(formalExam.getAuditMetadata()).isNotNull();
        assertThat(formalExam.getCreationDate())
                .isBefore(LocalDateTime.now().plusMinutes(1))
                .isAfter(LocalDateTime.now().minusSeconds(1));
        assertThat(formalExam.getDeletionDate()).isNull();
        assertThat(formalExam.getPositionContext()).isNull();
    }

    @Test
    void update_whenCalled_thenUpdateFields() {
        final var formalExam = formalExamGenerator.generate();

        formalExam.update(78, ExamStatus.CONFORM, "my comment");

        assertThat(formalExam.getExamCount()).isEqualTo(78);
        assertThat(formalExam.getStatus()).isEqualTo(ExamStatus.CONFORM);
        assertThat(formalExam.getComments()).isEqualTo("my comment");
    }

    @Test
    void updateAuditMetadata_whenCalled_thenUpdateAuditMetadata() {
        final var formalExam = formalExamGenerator.generate(c -> c.auditMetadata(null));
        final var auditMetadata = auditMetadataGenerator.generate();

        formalExam.updateAuditMetadata(auditMetadata);

        assertThat(formalExam.getAuditMetadata()).isEqualTo(auditMetadata);
    }

    @Test
    void updatePositionContext_whenCalled_thenUpdateAuditMetadata() {
        final var formalExam = formalExamGenerator.generate(c -> c.positionContext(null));
        final var positionContext = positionContextGenerator.generate();

        formalExam.updatePositionContext(positionContext);

        assertThat(formalExam.getPositionContext()).isEqualTo(positionContext);
    }

}