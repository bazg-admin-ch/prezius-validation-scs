package ch.admin.bazg.prezius.validation.adapter.out.kafka;

import ch.admin.bazg.prezius.validation.common.ITBase;
import ch.admin.bazg.prezius.validation.domain.Validation;
import ch.admin.bazg.prezius.validation.domain.Complaint;
import ch.admin.bazg.prezius.validation.domain.FormalExam;
import ch.admin.bazg.prezius.validation.domain.MaterialExam;
import ch.admin.bazg.prezius.validation.generators.PositionContextGenerator;
import ch.admin.bit.jeap.messaging.transactionaloutbox.outbox.TransactionalOutbox;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

class KafkaMessageAdapterIT extends ITBase {

    private final PositionContextGenerator positionContextGenerator = new PositionContextGenerator();
    private KafkaMessageAdapter serviceUnderTest;

    @MockitoBean
    private TransactionalOutbox transactionalOutbox;

    @BeforeEach
    void setUp() {
        this.serviceUnderTest = new KafkaMessageAdapter(transactionalOutbox);
    }

    @Test
    void publishComplaintUpdatedEvent_whenSendComplaintUpdatedEventIsExecuted_thenCallTheTransactionalOutboxSendMessageOnce() {
        final Complaint complaint = this.complaintGenerator.generate(pc -> pc.positionContext(positionContextGenerator.generate()));
        this.serviceUnderTest.publishComplaintUpdatedEvent(complaint);
        verify(this.transactionalOutbox, times(1)).sendMessage(any(), any());
    }

    @Test
    void testSendFormalExamUpdatedEvent_whenSendFormalExamUpdatedEventIsExecuted_thenCallTheTransactionalOutboxSendMessageOnce() {
        final FormalExam formalExam = this.formalExamGenerator.generate(fe -> fe.positionContext(positionContextGenerator.generate()));
        this.serviceUnderTest.publishFormalExamUpdatedEvent(formalExam);
        verify(this.transactionalOutbox, times(1)).sendMessage(any(), any());
    }

    @Test
    void testSendMaterialExamUpdatedEvent_whenSendMaterialExamUpdatedEventIsExecuted_thenCallTheTransactionalOutboxSendMessageOnce() {
        final MaterialExam materialExam = this.materialExamGenerator.generate(me -> me.positionContext(positionContextGenerator.generate()));
        this.serviceUnderTest.publishMaterialExamUpdatedEvent(materialExam);
        verify(this.transactionalOutbox, times(1)).sendMessage(any(), any());
    }

    @Test
    void testSendValidationUpdatedEvent_whenSendValidationUpdatedEventIsExecuted_thenCallTheTransactionalOutboxSendMessageOnce() {
        final Validation validation = this.validationGenerator.generate(v -> v.positionContext(positionContextGenerator.generate()));
        this.serviceUnderTest.publishValidationUpdatedEvent(validation);
        verify(this.transactionalOutbox, times(1)).sendMessage(any(), any());
    }
}
