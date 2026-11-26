package ch.admin.bazg.prezius.validation.domain;

import ch.admin.bazg.prezius.common.audit.AuditMetadata;
import jakarta.persistence.Column;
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

@Getter
@Entity
@Table(name = "material_exam")
@SQLDelete(sql =
        "UPDATE material_exam SET deletion_date = now() WHERE id = ?")
@SQLSelect(sql = "SELECT * FROM material_exam me WHERE me.id = ?1 AND me.deletion_date is null")

@SQLRestriction("deletion_date is null")
@EqualsAndHashCode
@EntityListeners(AuditingEntityListener.class)
@NoArgsConstructor(access = AccessLevel.PROTECTED) // For JPA
@AllArgsConstructor(access = AccessLevel.PACKAGE)
@Builder(toBuilder = true)
public class MaterialExam implements AuditedObject {

    @Id
    @Setter(AccessLevel.NONE)
    private final UUID id = UUID.randomUUID();

    @Enumerated(EnumType.STRING)
    private ExamStatus status;

    private int screeningTestCount;

    private boolean destructiveAnalysisRequired;

    @Column(name = "certificate_required")
    private boolean certificateRequiredByEmployee;

    private boolean certificateRequiredBySystem;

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

    public static MaterialExam createNew(final boolean certificateRequiredBySystem) {
        return new MaterialExam(
                ExamStatus.ONGOING,
                0, false, false, certificateRequiredBySystem, null,
                LocalDateTime.now(), null,
                new AuditMetadata(), null
        );
    }

    public void update(
            final boolean destructiveAnalysisRequired,
            final ExamStatus status,
            final boolean certificateRequiredByEmployee,
            final int screeningTestCount,
            final String comments) {
        this.screeningTestCount = screeningTestCount;
        this.certificateRequiredByEmployee = certificateRequiredByEmployee;
        this.status = status;
        this.comments = comments;
        this.destructiveAnalysisRequired = destructiveAnalysisRequired;
    }

    public boolean isCertificateRequired() {
        return isCertificateRequiredByEmployee() || isCertificateRequiredBySystem();
    }

    @Override
    public void updateAuditMetadata(final AuditMetadata auditMetadata) {
        this.auditMetadata = auditMetadata;
    }

    public void updatePositionContext(final PositionContext positionContext) {
        this.positionContext = positionContext;
    }

}
