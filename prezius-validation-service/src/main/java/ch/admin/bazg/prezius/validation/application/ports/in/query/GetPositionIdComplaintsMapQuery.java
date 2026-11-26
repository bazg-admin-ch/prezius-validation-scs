package ch.admin.bazg.prezius.validation.application.ports.in.query;

import ch.admin.bazg.prezius.validation.domain.Complaint;
import ch.admin.bazg.prezius.validation.domain.ExamStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import org.springframework.validation.annotation.Validated;

import java.util.Map;
import java.util.UUID;

/* this query does not call any external service, just our persistence layer */
@Validated
public interface GetPositionIdComplaintsMapQuery {

    Map<UUID, ComplaintOutputItem> getComplaintsWithPositionId(@NotNull UUID orderId);

    @Builder
    record ComplaintOutputItem(
            Complaint complaint,
            ExamStatus formalExamStatus,
            ExamStatus materialExamStatus,
            ExamStatus validationStatus
    ) {}
}
