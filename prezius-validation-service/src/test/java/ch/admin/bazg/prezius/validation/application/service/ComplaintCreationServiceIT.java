package ch.admin.bazg.prezius.validation.application.service;

import ch.admin.bazg.prezius.validation.application.ports.out.messaging.PublishTransactionalEventsPort;
import ch.admin.bazg.prezius.validation.common.ITBase;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@RequiredArgsConstructor(onConstructor = @__(@Autowired))
class ComplaintCreationServiceIT extends ITBase {

    private final ComplaintCreationService serviceUnderTest;

    @MockitoBean
    private PublishTransactionalEventsPort publishTransactionalEventsPort;

    @Test
    void createComplaintForPosition_whenPositionContextExists_thenCreateComplaintWithPositionContext() {
        final var existingPositionContext = storageHelper.store(positionContextGenerator.generate(c -> c.complaint(null)));

        serviceUnderTest.createComplaintForPosition(existingPositionContext);

        final var foundComplaint = complaintRepository.findAll();
        assertThat(foundComplaint).hasSize(1);
        assertThat(foundComplaint.getFirst().getPositionContext().getPositionId()).isEqualTo(existingPositionContext.getPositionId());

        final var foundPositionContext = positionContextRepository.findById(existingPositionContext.getPositionId()).orElseThrow();
        assertThat(foundPositionContext.getComplaint().getId()).isEqualTo(foundComplaint.getFirst().getId());
        verify(publishTransactionalEventsPort).publishComplaintUpdatedEvent(any());
    }

    @Test
    void createComplaintForPosition_whenComplaintAlreadyExists_thenDoNothing() {
        final var positionId = UUID.randomUUID();
        final var positionContext = storageHelper.store(positionContextGenerator.generate(pc -> pc.positionId(positionId)));
        storageHelper.store(complaintGenerator.generate(c -> c
                .positionContext(positionContext)
        ));

        serviceUnderTest.createComplaintForPosition(positionContext);

        verify(publishTransactionalEventsPort, never()).publishComplaintUpdatedEvent(any());
    }
}