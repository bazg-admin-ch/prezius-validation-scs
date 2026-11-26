package ch.admin.bazg.prezius.validation.application.service;

import ch.admin.bazg.prezius.validation.application.ports.out.persistence.GetComplaintPort;
import ch.admin.bazg.prezius.validation.application.ports.out.persistence.StorePositionContextPort;
import ch.admin.bazg.prezius.validation.application.ports.out.messaging.PublishTransactionalEventsPort;
import ch.admin.bazg.prezius.validation.domain.Complaint;
import ch.admin.bazg.prezius.validation.domain.PositionContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class ComplaintCreationService {

    private final GetComplaintPort getComplaintPort;
    private final StorePositionContextPort storePositionContextPort;
    private final PublishTransactionalEventsPort publishTransactionalEventsPort;

    @Transactional
    public void createComplaintForPosition(final PositionContext positionContext) {
        if (getComplaintPort.findByPositionId(positionContext.getPositionId()).isPresent()) {
            return;
        }
        final Complaint complaint = Complaint.createNew(positionContext);
        positionContext.updateComplaint(complaint);
        storePositionContextPort.store(positionContext);
        publishTransactionalEventsPort.publishComplaintUpdatedEvent(complaint);
    }
}
