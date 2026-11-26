package ch.admin.bazg.prezius.validation.adapter.in.rest.publicapi.audit;

import ch.admin.bazg.prezius.common.audit.AuditMetadata;
import ch.admin.bazg.prezius.common.audit.AuditPublicDto;
import ch.admin.bazg.prezius.common.audit.UserAuditMetadata;
import ch.admin.bazg.prezius.validation.application.ports.in.query.GetLastEditedEntitiesQuery;
import ch.admin.bazg.prezius.validation.domain.AuditedObject;
import ch.admin.bazg.prezius.validation.domain.Complaint;
import ch.admin.bazg.prezius.validation.domain.FormalExam;
import ch.admin.bazg.prezius.validation.domain.MaterialExam;
import ch.admin.bazg.prezius.validation.domain.Validation;
import ch.admin.bazg.prezius.validation.domain.ComplaintGenerator;
import ch.admin.bazg.prezius.validation.domain.FormalExamGenerator;
import ch.admin.bazg.prezius.validation.domain.MaterialExamGenerator;
import ch.admin.bazg.prezius.validation.domain.ValidationGenerator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
@SpringBootTest(classes = {ValidationAuditPublicRestDtoMapperImpl.class})
class ValidationAuditPublicRestDtoMapperTest {

    final static private ComplaintGenerator complaintGenerator = new ComplaintGenerator();
    final static private ValidationGenerator validationGenerator = new ValidationGenerator();
    final static private FormalExamGenerator formalExamGenerator = new FormalExamGenerator();
    final static private MaterialExamGenerator materialExamGenerator = new MaterialExamGenerator();

    @Autowired
    private ValidationAuditPublicRestDtoMapper mapper;

    @ParameterizedTest(name = "Should map audited object {0} to dto")
    @MethodSource("provideAuditedObject")
    void auditedObjectToAuditRestDto(final AuditedObject auditedObject) {
        final AuditPublicDto mapped = mapper.toAuditPublicDto(auditedObject);

        assertThat(mapped).isNotNull();
        assertThat(mapped.fullName()).isEqualTo(auditedObject.getAuditMetadata().getModifiedBy().getFullName());
        assertThat(mapped.system()).isEqualTo(auditedObject.getAuditMetadata().getModifiedBy().isSystem());
        assertThat(mapped.preferredUsername()).isEqualTo(auditedObject.getAuditMetadata().getModifiedBy().getPreferredUsername());
        assertThat(mapped.modifiedDate()).isEqualTo(auditedObject.getAuditMetadata().getModifiedDate());
    }

    @Test
    void auditedObjectsToAuditValidationPublicRestDto() {
        final Validation validation = validationGenerator.generate();
        final FormalExam formalExam = formalExamGenerator.generate();
        final MaterialExam materialExam = materialExamGenerator.generate();
        final Complaint complaint = complaintGenerator.generate();

        final ValidationAuditPublicRestDto mapped = mapper.toRestDto(new GetLastEditedEntitiesQuery.LastModifiedEntitiesOutput(
                formalExam, materialExam, validation, complaint));
        assertThat(mapped).isNotNull();
        assertThat(mapped.lastValidationAudit()).isNotNull();
        assertThat(mapped.lastFormalExamAudit()).isNotNull();
        assertThat(mapped.lastMaterialExamAudit()).isNotNull();
        assertThat(mapped.lastComplaintAudit()).isNotNull();
    }

    @Test
    void auditedObjectsToAuditValidationPublicRestDto_withNull() {
        final ValidationAuditPublicRestDto mapped = mapper.toRestDto(new GetLastEditedEntitiesQuery.LastModifiedEntitiesOutput(
                null, null, null, null));
        assertThat(mapped.lastValidationAudit()).isNull();
        assertThat(mapped.lastFormalExamAudit()).isNull();
        assertThat(mapped.lastMaterialExamAudit()).isNull();
        assertThat(mapped.lastComplaintAudit()).isNull();
    }

    private static Stream<Arguments> provideAuditedObject() {
        final AuditMetadata auditMetadata = new AuditMetadata(
                new UserAuditMetadata("Name", "nickname", false),
                LocalDateTime.now()
        );
        return Stream.of(
                Arguments.of(validationGenerator.generate(v -> v.auditMetadata(auditMetadata))),
                Arguments.of(formalExamGenerator.generate(fe -> fe.auditMetadata(auditMetadata))),
                Arguments.of(materialExamGenerator.generate(me -> me.auditMetadata(auditMetadata))),
                Arguments.of(complaintGenerator.generate(c -> c.auditMetadata(auditMetadata)))
        );
    }
}