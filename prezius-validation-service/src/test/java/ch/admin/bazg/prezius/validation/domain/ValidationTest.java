package ch.admin.bazg.prezius.validation.domain;

import ch.admin.bazg.prezius.validation.generators.PositionContextGenerator;
import ch.admin.bazg.prezius.validation.generators.model.AuditMetadataGenerator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class ValidationTest {

    private final ValidationGenerator validationGenerator = new ValidationGenerator();
    private final PositionContextGenerator positionContextGenerator = new PositionContextGenerator();
    private final AuditMetadataGenerator auditMetadataGenerator = new AuditMetadataGenerator();

    @Test
    void createNew_whenInputValid_thenCreateNewFormalExam() {
        final Validation validation = Validation.createNew(false, false);

        assertThat(validation.getId()).isNotNull();
        assertThat(validation.getControlSampleCount()).isZero();
        assertThat(validation.getComments()).isNull();
        assertThat(validation.getStatus()).isEqualTo(ExamStatus.ONGOING);
        assertThat(validation.getAuditMetadata()).isNotNull();
        assertThat(validation.getDeletionDate()).isNull();
        assertThat(validation.getPositionContext()).isNull();
        assertThat(validation.getCreationDate())
                .isBefore(LocalDateTime.now().plusMinutes(1))
                .isAfter(LocalDateTime.now().minusSeconds(1));
    }

    @Test
    void update_whenCalled_thenUpdateFields() {
        final var validation = validationGenerator.generate();

        validation.update(53, ExamStatus.CONFORM, "my comment");

        assertThat(validation.getControlSampleCount()).isEqualTo(53);
        assertThat(validation.getStatus()).isEqualTo(ExamStatus.CONFORM);
        assertThat(validation.getComments()).isEqualTo("my comment");
    }

    @ParameterizedTest(name = "When examStatus {0}, certificateRequired {1}, certificateUploaded {2} then return certificateCheckStatus {3}")
    @CsvSource({
            "CONFORM, true, true, CERTIFICATE_CHECKED",
            "CONFORM, false, false, CHECK_NOT_REQUIRED",
            "CONFORM, false, true, CERTIFICATE_CHECKED",
            "ONGOING, true, true, CERTIFICATE_UPLOADED",
            "ONGOING, true, false, CHECK_REQUIRED",
            "ONGOING, false, false, CHECK_NOT_REQUIRED",
            "ONGOING, false, true, CERTIFICATE_UPLOADED",
    })
    void getCertificateCheckStatus_whenCalled_getRightCertificateStatus(final ExamStatus examStatus, final boolean certificateRequired, final boolean certificateUploaded,
                                                                        final Validation.CertificateCheckStatus expectedCertificateCheckStatus) {
        final var validation = validationGenerator.generate(validationBuilder -> {
            validationBuilder.status(examStatus);
            validationBuilder.certificateUploaded(certificateUploaded);
            validationBuilder.certificateRequired(certificateRequired);
            return validationBuilder;
        });

        assertThat(validation.getCertificateCheckStatus()).isEqualTo(expectedCertificateCheckStatus);
    }

    @ParameterizedTest(name = "When target status is {0}, certificateRequired {1}, analysisCount {2} and origin validationStatus {3} then result status is {4}")
    @CsvSource({
            "CONFORM, false, false, ONGOING, CONFORM",
            "CONFORM, false, false, CONFORM, CONFORM",
            "CONFORM, false, false, NOT_CONFORM, CONFORM",
            "NOT_CONFORM, false, false, ONGOING, ONGOING",
            "NOT_CONFORM, false, false, CONFORM, ONGOING",
            "NOT_CONFORM, false, false, NOT_CONFORM, ONGOING",
            "ONGOING, false, false, ONGOING, ONGOING",
            "ONGOING, false, false, CONFORM, ONGOING",
            "ONGOING, false, false, NOT_CONFORM, ONGOING",

            "CONFORM, false, true, ONGOING, ONGOING",
            "CONFORM, false, true, CONFORM, ONGOING",
            "CONFORM, false, true, NOT_CONFORM, ONGOING",
            "NOT_CONFORM, false, true, ONGOING, ONGOING",
            "NOT_CONFORM, false, true, CONFORM, ONGOING",
            "NOT_CONFORM, false, true, NOT_CONFORM, ONGOING",
            "ONGOING, false, true, ONGOING, ONGOING",
            "ONGOING, false, true, CONFORM, ONGOING",
            "ONGOING, false, true, NOT_CONFORM, ONGOING",

            "CONFORM, true, false, ONGOING, ONGOING",
            "CONFORM, true, false, CONFORM, ONGOING",
            "CONFORM, true, false, NOT_CONFORM, ONGOING",
            "NOT_CONFORM, true, false, ONGOING, ONGOING",
            "NOT_CONFORM, true, false, CONFORM, ONGOING",
            "NOT_CONFORM, true, false, NOT_CONFORM, ONGOING",
            "ONGOING, true, false, ONGOING, ONGOING",
            "ONGOING, true, false, CONFORM, ONGOING",
            "ONGOING, true, false, NOT_CONFORM, ONGOING",
    })
    void updateCertificateRequiredAndStatus(final ExamStatus examStatus, final boolean certificateRequired, final boolean destructiveAnalysisRequired,
                                            final ExamStatus originValidationExamStatus,
                                            final ExamStatus expectedStatus) {
        final var validation = validationGenerator.generate(v -> v.status(originValidationExamStatus));

        validation.updateCertificateRequiredAndStatus(certificateRequired, destructiveAnalysisRequired, examStatus);

        assertThat(validation.getStatus()).isEqualTo(expectedStatus);
        assertThat(validation.isCertificateRequired()).isEqualTo(certificateRequired);
    }

    @Test
    void updateAuditMetadata_whenCalled_thenUpdateAuditMetadata() {
        final var validation = validationGenerator.generate(c -> c.auditMetadata(null));
        final var auditMetadata = auditMetadataGenerator.generate();

        validation.updateAuditMetadata(auditMetadata);

        assertThat(validation.getAuditMetadata()).isEqualTo(auditMetadata);
    }

    @Test
    void updatePositionContext_whenCalled_thenUpdateAuditMetadata() {
        final var validation = validationGenerator.generate(c -> c.positionContext(null));
        final var positionContext = positionContextGenerator.generate();

        validation.updatePositionContext(positionContext);

        assertThat(validation.getPositionContext()).isEqualTo(positionContext);
    }

    @Test
    void updateCertificateUploaded_whenCalled_thenUpdateCertificateUploaded() {
        final var validation = validationGenerator.generate(c -> c.certificateUploaded(false));

        validation.updateCertificateUploaded(true);

        assertThat(validation.isCertificateUploaded()).isTrue();
    }

}
