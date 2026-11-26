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
@Table(name = "formal_exam")
@SQLDelete(sql =
        "UPDATE formal_exam SET deletion_date = now() WHERE id = ?")
@SQLSelect(sql = "SELECT * FROM formal_exam fe WHERE fe.id = ?1 AND fe.deletion_date is null")

@SQLRestriction("deletion_date is null")
@Getter
@EntityListeners(AuditingEntityListener.class)
@EqualsAndHashCode
@NoArgsConstructor(access = AccessLevel.PROTECTED) // For JPA
@AllArgsConstructor(access = AccessLevel.PACKAGE)
@Builder(toBuilder = true)
public class FormalExam implements AuditedObject {

    @Id
    @Setter(AccessLevel.NONE)
    private final UUID id = UUID.randomUUID();

    @Enumerated(EnumType.STRING)
    private ExamStatus status;

    private int examCount;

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

    public static FormalExam createNew() {
        return new FormalExam(
                ExamStatus.ONGOING,
                0, null,
                LocalDateTime.now(), null,
                new AuditMetadata(), null
        );
    }

    public void update(final Integer examCount, final ExamStatus status, final String comments) {
        this.examCount = examCount;
        this.status = status;
        this.comments = comments;
    }

    @Override
    public void updateAuditMetadata(final AuditMetadata auditMetadata) {
        this.auditMetadata = auditMetadata;
    }

    public void updatePositionContext(final PositionContext positionContext) {
        this.positionContext = positionContext;
    }
}
