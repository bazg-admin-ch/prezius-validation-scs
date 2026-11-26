package ch.admin.bazg.prezius.validation.domain;

import ch.admin.bazg.prezius.common.audit.AuditMetadata;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import org.hibernate.annotations.SQLSelect;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "validation")
@SQLDelete(sql =
        "UPDATE validation SET deletion_date = now() WHERE id = ?")
@SQLSelect(sql = "SELECT * FROM validation v WHERE v.id = ?1 AND v.deletion_date is null")

@SQLRestriction("deletion_date is null")
@EntityListeners(AuditingEntityListener.class)
@EqualsAndHashCode
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED) // For JPA
@AllArgsConstructor(access = AccessLevel.PACKAGE)
@Builder(toBuilder = true)
public class Validation implements AuditedObject {

    @Id
    @Setter(AccessLevel.NONE)
    private final UUID id = UUID.randomUUID();

    @Enumerated(EnumType.STRING)
    private ExamStatus status;

    private int controlSampleCount;

    private String comments;

    @Setter(AccessLevel.NONE)
    @CreationTimestamp
    private LocalDateTime creationDate;

    @Setter(AccessLevel.NONE)
    private LocalDateTime deletionDate;

    @Embedded
    private AuditMetadata auditMetadata;

    @OneToOne
    @JoinColumn(name = "position_context_id")
    private PositionContext positionContext;

    private boolean certificateRequired;

    private boolean certificateUploaded;

    public static Validation createNew(final boolean certificateRequired, final boolean certificateUploaded) {
        return new Validation(
                ExamStatus.ONGOING,
                0, null,
                LocalDateTime.now(), null,
                new AuditMetadata(), null,
                certificateRequired, certificateUploaded
        );
    }

    public void update(final int controlSampleCount, final ExamStatus status,
                       final String comments) {
        this.controlSampleCount = controlSampleCount;
        this.status = status;
        this.comments = comments;
    }

    public void updateCertificateRequiredAndStatus(final boolean certificateRequired, final boolean destructiveAnalysisRequired, final ExamStatus targetStatus) {
        this.certificateRequired = certificateRequired;
        if (!certificateRequired && !destructiveAnalysisRequired) {
            this.status = targetStatus == ExamStatus.CONFORM ? ExamStatus.CONFORM : ExamStatus.ONGOING;
        } else {
            this.status = ExamStatus.ONGOING;
        }
    }

    public CertificateCheckStatus getCertificateCheckStatus() {
        if (this.status == ExamStatus.CONFORM && certificateUploaded) {
            return CertificateCheckStatus.CERTIFICATE_CHECKED;
        } else if (this.certificateUploaded) {
            return CertificateCheckStatus.CERTIFICATE_UPLOADED;
        } else if (this.certificateRequired) {
            return CertificateCheckStatus.CHECK_REQUIRED;
        }
        return CertificateCheckStatus.CHECK_NOT_REQUIRED;
    }

    public void updateCertificateUploaded(final boolean certificateUploaded) {
        this.certificateUploaded = certificateUploaded;
    }

    public enum CertificateCheckStatus {CHECK_NOT_REQUIRED, CHECK_REQUIRED, CERTIFICATE_UPLOADED, CERTIFICATE_CHECKED}

    @Override
    public void updateAuditMetadata(final AuditMetadata auditMetadata) {
        this.auditMetadata = auditMetadata;
    }

    public void updatePositionContext(final PositionContext positionContext) {
        this.positionContext = positionContext;
    }
}
