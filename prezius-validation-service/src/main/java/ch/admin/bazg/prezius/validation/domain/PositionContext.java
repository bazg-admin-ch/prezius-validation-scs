package ch.admin.bazg.prezius.validation.domain;

import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "position_context")
@Builder(toBuilder = true)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class PositionContext {

    @Id
    private UUID positionId;

    private UUID orderId;
    private String orderBusinessId;
    @Enumerated(EnumType.STRING)
    private ControlOffice controlOffice;
    private LocalDateTime creationDate = LocalDateTime.now();

    @OneToOne(mappedBy = "positionContext", cascade = CascadeType.ALL)
    private FormalExam formalExam;

    @OneToOne(mappedBy = "positionContext", cascade = CascadeType.ALL)
    private MaterialExam materialExam ;

    @OneToOne(mappedBy = "positionContext", cascade = CascadeType.ALL)
    private Validation validation;

    @OneToOne(mappedBy = "positionContext", cascade = CascadeType.ALL)
    private Complaint complaint;

    public static PositionContext createNew(
            final UUID positionId,
            final UUID orderId,
            final String orderBusinessId,
            final ControlOffice controlOffice,
            final FormalExam formalExam,
            final MaterialExam materialExam,
            final Validation validation
    ) {
        return new PositionContext(
                positionId, orderId,
                orderBusinessId, controlOffice,
                LocalDateTime.now(),
                formalExam, materialExam,
                validation, null
        );
    }

    public void updateComplaint(final Complaint complaint) {
        this.complaint = complaint;
    }

    public void updateFormalExam(final FormalExam formalExam) {
        this.formalExam = formalExam;
    }

    public void updateMaterialExam(final MaterialExam materialExam) {
        this.materialExam = materialExam;
    }

    public void updateValidation(final Validation validation) {
        this.validation = validation;
    }
}