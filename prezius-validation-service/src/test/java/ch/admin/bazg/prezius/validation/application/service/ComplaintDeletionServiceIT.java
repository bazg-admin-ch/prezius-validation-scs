package ch.admin.bazg.prezius.validation.application.service;

import ch.admin.bazg.prezius.validation.adapter.out.jpa.ComplaintRepository;
import ch.admin.bazg.prezius.validation.application.ports.out.messaging.PublishTransactionalEventsPort;
import ch.admin.bazg.prezius.validation.common.ITPersistenceBase;
import ch.admin.bazg.prezius.validation.domain.ComplaintGenerator;
import ch.admin.bazg.prezius.validation.domain.ExamStatus;
import ch.admin.bazg.prezius.validation.domain.FormalExamGenerator;
import ch.admin.bazg.prezius.validation.domain.MaterialExamGenerator;
import ch.admin.bazg.prezius.validation.domain.ValidationGenerator;
import ch.admin.bazg.prezius.validation.generators.PositionContextGenerator;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@RequiredArgsConstructor(onConstructor = @__(@Autowired))
@Transactional
@Import(ComplaintDeletionService.class)
class ComplaintDeletionServiceIT extends ITPersistenceBase {

    private final ComplaintDeletionService serviceUnderTest;
    private final ComplaintRepository complaintRepository;
    private final ComplaintGenerator complaintGenerator = new ComplaintGenerator();
    private final FormalExamGenerator formalExamGenerator = new FormalExamGenerator();
    private final MaterialExamGenerator materialExamGenerator = new MaterialExamGenerator();
    private final ValidationGenerator validationGenerator = new ValidationGenerator();
    private final PositionContextGenerator positionContextGenerator = new PositionContextGenerator();

    @MockitoBean
    private PublishTransactionalEventsPort publishTransactionalEventsPort;

    @Test
    void deleteIfExamsAreConformAndPublishUpdatedEvent_whenExamsAreConform_thenDeleteAndPublishEvent() {
        final var storedPositionContext = storageHelper.store(positionContextGenerator.generate(pc -> pc
                .complaint(complaintGenerator.generate())
                .formalExam(formalExamGenerator.generate(e -> e.status(ExamStatus.CONFORM)))
                .materialExam(materialExamGenerator.generate(e -> e.status(ExamStatus.CONFORM)))
                .validation(validationGenerator.generate(e -> e.status(ExamStatus.CONFORM)))
        ));

        serviceUnderTest.deleteIfExamsAreConformAndPublishUpdatedEvent(storedPositionContext);

        verify(publishTransactionalEventsPort).publishComplaintUpdatedEvent(any());
        assertThat(complaintRepository.count()).isZero();
    }

    @Test
    void deleteIfExamsAreConformAndPublishUpdatedEvent_whenExamsAreConformAndNoComplaintExists_thenDoNothing() {
        final var storedPositionContext = storageHelper.store(positionContextGenerator.generate(pc -> pc
                                                                                                        .complaint(null)
                                                                                                        .formalExam(formalExamGenerator.generate(e -> e.status(ExamStatus.CONFORM)))
                                                                                                        .materialExam(materialExamGenerator.generate(e -> e.status(ExamStatus.CONFORM)))
                                                                                                        .validation(validationGenerator.generate(e -> e.status(ExamStatus.CONFORM)))
                                                                                               ));

        serviceUnderTest.deleteIfExamsAreConformAndPublishUpdatedEvent(storedPositionContext);

        verify(publishTransactionalEventsPort, never()).publishComplaintUpdatedEvent(any());
    }

    @Test
    void deleteIfExamsAreConformAndPublishUpdatedEvent_whenFormalExamsIsNotConform_thenDoNotDelete() {
        final var storedPositionContext = storageHelper.store(positionContextGenerator.generate(pc -> pc
                .complaint(complaintGenerator.generate())
                .formalExam(formalExamGenerator.generate(e -> e.status(ExamStatus.CONFORM)))
                .materialExam(materialExamGenerator.generate(e -> e.status(ExamStatus.NOT_CONFORM)))
                .validation(validationGenerator.generate(e -> e.status(ExamStatus.CONFORM)))
        ));

        serviceUnderTest.deleteIfExamsAreConformAndPublishUpdatedEvent(storedPositionContext);

        verify(publishTransactionalEventsPort, never()).publishComplaintUpdatedEvent(any());
        assertThat(complaintRepository.count()).isNotZero();
    }

    @Test
    void deleteIfExamsAreConformAndPublishUpdatedEvent_whenMaterialExamsIsNotConform_thenDoNotDelete() {
        final var storedPositionContext = storageHelper.store(positionContextGenerator.generate(pc -> pc
                .complaint(complaintGenerator.generate())
                .formalExam(formalExamGenerator.generate(e -> e.status(ExamStatus.CONFORM)))
                .materialExam(materialExamGenerator.generate(e -> e.status(ExamStatus.NOT_CONFORM)))
                .validation(validationGenerator.generate(e -> e.status(ExamStatus.CONFORM)))
        ));

        serviceUnderTest.deleteIfExamsAreConformAndPublishUpdatedEvent(storedPositionContext);

        verify(publishTransactionalEventsPort, never()).publishComplaintUpdatedEvent(any());
        assertThat(complaintRepository.count()).isNotZero();
    }

    @Test
    void deleteIfExamsAreConformAndPublishUpdatedEvent_whenValidationIsNotConform_thenDoNotDelete() {
        final var storedPositionContext = storageHelper.store(positionContextGenerator.generate(pc -> pc
                .complaint(complaintGenerator.generate())
                .formalExam(formalExamGenerator.generate(e -> e.status(ExamStatus.CONFORM)))
                .materialExam(materialExamGenerator.generate(e -> e.status(ExamStatus.CONFORM)))
                .validation(validationGenerator.generate(e -> e.status(ExamStatus.NOT_CONFORM)))
        ));

        serviceUnderTest.deleteIfExamsAreConformAndPublishUpdatedEvent(storedPositionContext);

        verify(publishTransactionalEventsPort, never()).publishComplaintUpdatedEvent(any());
        assertThat(complaintRepository.count()).isNotZero();
    }

    @Test
    void deleteByPositionIdAndPublishUpdatedEvent_whenComplaintExists_thenDeleteAndPublishEvent() {
        final var positionId = UUID.randomUUID();
        final var positionContext = storageHelper.store(positionContextGenerator.generate(pc -> pc.positionId(positionId)));
        final var complaint = storageHelper.store(complaintGenerator.generate(c -> c
                .positionContext(positionContext)
        ));

        serviceUnderTest.deleteAndPublishUpdatedEvent(positionId);

        verify(publishTransactionalEventsPort).publishComplaintUpdatedEvent(complaint);
        assertThat(complaintRepository.count()).isZero();
    }

    @Test
    void deleteAndPublishUpdatedEvent_whenNoComplaintExists_thenDoNothing() {
        final var positionId = UUID.randomUUID();

        serviceUnderTest.deleteAndPublishUpdatedEvent(positionId);

        verify(publishTransactionalEventsPort, never()).publishComplaintUpdatedEvent(any());
        assertThat(complaintRepository.count()).isZero();
    }


}
