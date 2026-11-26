package ch.admin.bazg.prezius.validation.domain;

import ch.admin.bazg.prezius.common.audit.AuditMetadata;
import ch.admin.bazg.prezius.validation.domain.service.BigDecimalService;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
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
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "complaint")
@EqualsAndHashCode
@EntityListeners(AuditingEntityListener.class)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED) // For JPA
@AllArgsConstructor(access = AccessLevel.PACKAGE)
@Builder(toBuilder = true)
public class Complaint implements AuditedObject {

    @Id
    private final UUID id = UUID.randomUUID();

    private Boolean immediateCompliance;

    private Integer contestedBatchCount;

    private Integer contestedPieceCount;

    private String description;

    private BigDecimal complaintControlFeeHours = BigDecimal.ZERO;

    @Embedded
    private AuditMetadata auditMetadata;

    @OneToOne
    @JoinColumn(name = "position_context_id")
    private PositionContext positionContext;

    public static Complaint createNew(final PositionContext positionContext) {
        return new Complaint(
                null, null, null,
                null, BigDecimal.ZERO, new AuditMetadata(),
                positionContext);
    }

    public void update(
            final boolean immediateCompliance,
            final int contestedBatchCount,
            final int contestedPieceCount,
            final String description,
            final BigDecimal complaintControlFeeHours
    ) {
        this.immediateCompliance = immediateCompliance;
        this.contestedBatchCount = contestedBatchCount;
        this.contestedPieceCount = contestedPieceCount;
        this.description = description;
        this.complaintControlFeeHours = BigDecimalService.roundQuarterUp(complaintControlFeeHours);
    }

    public void updatePositionContext(final PositionContext positionContext) {
        this.positionContext = positionContext;
    }

    @Override
    public void updateAuditMetadata(final AuditMetadata auditMetadata) {
        this.auditMetadata = auditMetadata;
    }
}
