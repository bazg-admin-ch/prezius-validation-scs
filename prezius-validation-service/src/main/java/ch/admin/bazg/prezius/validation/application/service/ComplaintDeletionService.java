package ch.admin.bazg.prezius.validation.application.service;

import ch.admin.bazg.prezius.validation.application.ports.out.persistence.DeleteComplaintPort;
import ch.admin.bazg.prezius.validation.application.ports.out.persistence.GetComplaintPort;
import ch.admin.bazg.prezius.validation.application.ports.out.messaging.PublishTransactionalEventsPort;
import ch.admin.bazg.prezius.validation.domain.Complaint;
import ch.admin.bazg.prezius.validation.domain.ExamStatus;
import ch.admin.bazg.prezius.validation.domain.PositionContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;
import java.util.stream.Stream;

@Component
@RequiredArgsConstructor
@Transactional
public class ComplaintDeletionService {

    private final GetComplaintPort getComplaintPort;
    private final DeleteComplaintPort deleteComplaintPort;
    private final PublishTransactionalEventsPort publishTransactionalEventsPort;

    public void deleteIfExamsAreConformAndPublishUpdatedEvent(final PositionContext positionContext) {
        if (noExamStatusIsNotConform(positionContext)) {
            final var complaintToDelete = positionContext.getComplaint();
            if (complaintToDelete != null) {
                positionContext.updateComplaint(null);
                this.deleteAndPublishEvent(complaintToDelete);
            }
        }
    }

    private boolean noExamStatusIsNotConform(final PositionContext positionContext) {
        return Stream.of(
                        positionContext.getFormalExam().getStatus(),
                        positionContext.getMaterialExam().getStatus(),
                        positionContext.getValidation().getStatus())
                .noneMatch(status -> status.equals(ExamStatus.NOT_CONFORM));
    }

    public void deleteAndPublishUpdatedEvent(final UUID positionId) {
        getComplaintPort.findByPositionId(positionId).ifPresent(this::deleteAndPublishEvent);
    }

    private void deleteAndPublishEvent(final Complaint complaint) {
        deleteComplaintPort.deleteById(complaint.getId());
        publishTransactionalEventsPort.publishComplaintUpdatedEvent(complaint);
    }
}
