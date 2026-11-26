package ch.admin.bazg.prezius.validation.application.implementation.getvalidations;

import ch.admin.bazg.prezius.common.audit.AuditMetadata;
import ch.admin.bazg.prezius.validation.common.ITBase;
import ch.admin.bazg.prezius.validation.domain.Complaint;
import ch.admin.bazg.prezius.validation.domain.ComplaintGenerator;
import ch.admin.bazg.prezius.validation.domain.FormalExam;
import ch.admin.bazg.prezius.validation.domain.FormalExamGenerator;
import ch.admin.bazg.prezius.validation.domain.MaterialExam;
import ch.admin.bazg.prezius.validation.domain.MaterialExamGenerator;
import ch.admin.bazg.prezius.validation.domain.PositionContext;
import ch.admin.bazg.prezius.validation.domain.Validation;
import ch.admin.bazg.prezius.validation.domain.ValidationGenerator;
import ch.admin.bazg.prezius.validation.generators.model.AuditMetadataGenerator;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@RequiredArgsConstructor(onConstructor = @__(@Autowired))
@Transactional
class GetLastEditedValidationHandlerIT extends ITBase {

    private final FormalExamGenerator formalExamGenerator = new FormalExamGenerator();
    private final MaterialExamGenerator materialExamGenerator = new MaterialExamGenerator();
    private final ValidationGenerator validationGenerator = new ValidationGenerator();
    private final ComplaintGenerator complaintGenerator = new ComplaintGenerator();
    private final AuditMetadataGenerator auditMetadataGenerator = new AuditMetadataGenerator();

    private final GetLastEditedEntitiesHandler handlerUnderTest;

    @Test
    void get_whenValidationEntitiesExistForGivenOrderBusinessId_thenReturnOutput() {
        final var orderId = UUID.randomUUID();
        final var positionContext = storageHelper.store(positionContextGenerator.generate(pc -> pc
                .orderId(orderId)
                .complaint(null)
                .validation(null)
                .formalExam(null)
                .materialExam(null)
        ));
        final MaterialExam lastModifiedMaterialExam = createMaterialExamWithAuditData(positionContext);
        final FormalExam lastModifiedFormalExam = createFormalExamWithAuditData(positionContext);
        final Validation lastModifiedValidation = createValidationWithAuditData(positionContext);
        final Complaint lastModifiedComplaint = createComplaintWithAuditData(positionContext);

        final var result = this.handlerUnderTest.get(orderId);

        assertThat(result.lastEditedFormalExam()).isEqualTo(lastModifiedFormalExam);
        assertThat(result.lastEditedMaterialExam()).isEqualTo(lastModifiedMaterialExam);
        assertThat(result.lastEditedValidation()).isEqualTo(lastModifiedValidation);
        assertThat(result.lastEditedComplaint()).isEqualTo(lastModifiedComplaint);
    }

    @Test
    void get_whenEntitiesDontExistForGivenOrderBusinessId_thenReturnEmptyOutput() {
        final var result = this.handlerUnderTest.get(UUID.randomUUID());

        assertThat(result.lastEditedFormalExam()).isNull();
        assertThat(result.lastEditedMaterialExam()).isNull();
        assertThat(result.lastEditedValidation()).isNull();
        assertThat(result.lastEditedComplaint()).isNull();
    }

    @Test
    void getByOrderBusinessId_whenValidationEntitiesExistForGivenOrderBusinessId_thenReturnOutput() {
        final var orderBusinessId = "ORDER_A";
        final var positionContext = storageHelper.store(positionContextGenerator.generate(pc -> pc
                .orderBusinessId(orderBusinessId)
                .complaint(null)
                .validation(null)
                .formalExam(null)
                .materialExam(null)
        ));
        final MaterialExam lastModifiedMaterialExam = createMaterialExamWithAuditData(positionContext);
        final FormalExam lastModifiedFormalExam = createFormalExamWithAuditData(positionContext);
        final Validation lastModifiedValidation = createValidationWithAuditData(positionContext);
        final Complaint lastModifiedComplaint = createComplaintWithAuditData(positionContext);

        final var result = this.handlerUnderTest.get(orderBusinessId);

        assertThat(result.lastEditedFormalExam()).isEqualTo(lastModifiedFormalExam);
        assertThat(result.lastEditedMaterialExam()).isEqualTo(lastModifiedMaterialExam);
        assertThat(result.lastEditedValidation()).isEqualTo(lastModifiedValidation);
        assertThat(result.lastEditedComplaint()).isEqualTo(lastModifiedComplaint);
    }

    @Test
    void getByOrderBusinessId_whenEntitiesDontExistForGivenOrderBusinessId_thenReturnEmptyOutput() {
        final var result = this.handlerUnderTest.get("ORDER_B");

        assertThat(result.lastEditedFormalExam()).isNull();
        assertThat(result.lastEditedMaterialExam()).isNull();
        assertThat(result.lastEditedValidation()).isNull();
        assertThat(result.lastEditedComplaint()).isNull();
    }

    private FormalExam createFormalExamWithAuditData(final PositionContext positionContext) {
        this.storageHelper.store(
                this.formalExamGenerator.generate(fe -> fe
                                .positionContext(positionContext)
                                .auditMetadata(new AuditMetadata())
                        ));
        this.storageHelper.store(
                this.formalExamGenerator.generate(fe -> fe
                                .positionContext(positionContext)
                                .auditMetadata(this.auditMetadataGenerator
                                        .generate(auditData -> auditData.setModifiedDate(LocalDateTime.now().minusSeconds(100))))
                        ));
        return this.storageHelper.store(
                this.formalExamGenerator.generate(fe -> fe
                                .positionContext(positionContext)
                                .auditMetadata(this.auditMetadataGenerator
                                    .generate(auditData -> auditData.setModifiedDate(LocalDateTime.now())))
                        ));
    }

    private MaterialExam createMaterialExamWithAuditData(final PositionContext positionContext) {
        this.storageHelper.store(
                this.materialExamGenerator.generate(me -> me
                                .positionContext(positionContext)
                                .auditMetadata(new AuditMetadata())
                        ));
        this.storageHelper.store(
                this.materialExamGenerator.generate(me -> me
                        .positionContext(positionContext)
                        .auditMetadata(this.auditMetadataGenerator
                                .generate(auditData -> auditData.setModifiedDate(LocalDateTime.now().minusSeconds(100))))
                ));
        return this.storageHelper.store(
                this.materialExamGenerator.generate(me -> me
                        .positionContext(positionContext)
                        .auditMetadata(this.auditMetadataGenerator
                                .generate(auditData -> auditData.setModifiedDate(LocalDateTime.now())))
                ));
    }

    private Validation createValidationWithAuditData(final PositionContext positionContext) {
        this.storageHelper.store(
                this.validationGenerator.generate(v -> v
                        .positionContext(positionContext)
                        .auditMetadata(new AuditMetadata())
                ));
        this.storageHelper.store(
                this.validationGenerator.generate(v -> v
                        .positionContext(positionContext)
                        .auditMetadata(this.auditMetadataGenerator
                                .generate(auditData -> auditData.setModifiedDate(LocalDateTime.now().minusSeconds(100))))
                ));
        return this.storageHelper.store(
                this.validationGenerator.generate(v -> v
                        .positionContext(positionContext)
                        .auditMetadata(this.auditMetadataGenerator.generate(auditData -> auditData.setModifiedDate(LocalDateTime.now())))
                ));
    }

    private Complaint createComplaintWithAuditData(final PositionContext positionContext) {
        this.storageHelper.store(
                this.complaintGenerator.generate(c -> c
                        .positionContext(positionContext)
                        .auditMetadata(new AuditMetadata())
                ));
        this.storageHelper.store(
                this.complaintGenerator.generate(c -> c
                        .positionContext(positionContext)
                        .auditMetadata(this.auditMetadataGenerator.generate(auditData -> auditData.setModifiedDate(LocalDateTime.now().minusSeconds(100))))
                ));
        return this.storageHelper.store(
                this.complaintGenerator.generate(c -> c
                        .positionContext(positionContext)
                        .auditMetadata(this.auditMetadataGenerator.generate(auditData -> auditData.setModifiedDate(LocalDateTime.now())))
                ));
    }
}
