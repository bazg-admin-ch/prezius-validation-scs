package ch.admin.bazg.prezius.validation.application.implementation.deletepositioncontext;

import ch.admin.bazg.prezius.validation.application.ports.out.messaging.PublishTransactionalEventsPort;
import ch.admin.bazg.prezius.validation.common.ITBase;
import ch.admin.bazg.prezius.validation.domain.Complaint;
import ch.admin.bazg.prezius.validation.domain.FormalExam;
import ch.admin.bazg.prezius.validation.domain.MaterialExam;
import ch.admin.bazg.prezius.validation.domain.PositionContext;
import ch.admin.bazg.prezius.validation.domain.Validation;
import ch.admin.bazg.prezius.validation.domain.domainservice.OrderTypeService;
import jakarta.validation.ConstraintViolationException;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.Assert.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@RequiredArgsConstructor(onConstructor = @__(@Autowired))
class DeletePositionContextWithEntitiesHandlerIT extends ITBase {

    private final DeletePositionContextWithEntitiesHandler handlerUnderTest;

    @MockitoBean
    private PublishTransactionalEventsPort publishTransactionalEventsPort;

    @Test
    void whenPositionContextHasNoSubentities_thenDeleteOnlyPositionContext() {
        final var positionIdToDelete = UUID.randomUUID();
        final PositionContext positionContextToDelete = this.storageHelper.store(this.positionContextGenerator.generate(pc -> pc
                .positionId(positionIdToDelete)
                .formalExam(null)
                .materialExam(null)
                .validation(null)
                .complaint(null)
        ));
        final var positionIdShouldNotBeDeleted = UUID.randomUUID();
        final PositionContext positionContextShouldNotBeDeleted = this.storageHelper.store(this.positionContextGenerator.generate(pc -> pc
                .positionId(positionIdShouldNotBeDeleted)
                .formalExam(null)
                .materialExam(null)
                .validation(null)
                .complaint(null)
        ));

        handlerUnderTest.process(positionContextToDelete.getPositionId(), OrderTypeService.SUPPORTED_ORDER_TYPE);

        final var foundPositionContexts = positionContextRepository.findAll();
        final var foundFormalExams = formalExamRepository.findAll();
        final var foundMaterialExams = materialExamRepository.findAll();
        final var foundValidations = validationRepository.findAll();
        final var foundComplaints = complaintRepository.findAll();
        assertThat(foundPositionContexts)
                .hasSize(1)
                .map(PositionContext::getPositionId)
                .contains(positionContextShouldNotBeDeleted.getPositionId())
                .doesNotContain(positionContextToDelete.getPositionId())
        ;
        assertThat(foundFormalExams).isEmpty();
        assertThat(foundMaterialExams).isEmpty();
        assertThat(foundValidations).isEmpty();
        assertThat(foundComplaints).isEmpty();
        verify(publishTransactionalEventsPort, never()).publishComplaintUpdatedEvent(any());
    }

    @Test
    void whenSubEntitiesAreLinkedToPositionContext_thenDeletePositionContextWithSubEntities() {
        final var positionIdToDelete = UUID.randomUUID();
        final FormalExam formalExamToDelete = formalExamGenerator.generate();
        final MaterialExam materialExamToDelete = materialExamGenerator.generate();
        final Validation validationToDelete = validationGenerator.generate();
        final Complaint complaintToDelete = complaintGenerator.generate();

        final PositionContext positionContextToDelete = this.storageHelper.store(this.positionContextGenerator.generate(pc -> pc
                .positionId(positionIdToDelete)
                .formalExam(formalExamToDelete)
                .materialExam(materialExamToDelete)
                .validation(validationToDelete)
                .complaint(complaintToDelete)
        ));
        final var positionIdShouldNotBeDeleted = UUID.randomUUID();
        final FormalExam formalExamShouldNotBeDeleted = formalExamGenerator.generate();
        final MaterialExam materialExamShouldNotBeDeleted = materialExamGenerator.generate();
        final Validation validationShouldNotBeDeleted = validationGenerator.generate();
        final Complaint complaintShouldNotBeDeleted = complaintGenerator.generate();
        final PositionContext positionContextShouldNotBeDeleted = this.storageHelper.store(this.positionContextGenerator.generate(pc -> pc
                .positionId(positionIdShouldNotBeDeleted)
                .formalExam(formalExamShouldNotBeDeleted)
                .materialExam(materialExamShouldNotBeDeleted)
                .validation(validationShouldNotBeDeleted)
                .complaint(complaintShouldNotBeDeleted)
        ));

        handlerUnderTest.process(positionContextToDelete.getPositionId(), OrderTypeService.SUPPORTED_ORDER_TYPE);

        final var foundPositionContexts = positionContextRepository.findAll();
        final var foundFormalExams = formalExamRepository.findAll();
        final var foundMaterialExams = materialExamRepository.findAll();
        final var foundValidations = validationRepository.findAll();
        final var foundComplaints = complaintRepository.findAll();
        assertThat(foundPositionContexts)
                .hasSize(1)
                .map(PositionContext::getPositionId)
                .contains(positionContextShouldNotBeDeleted.getPositionId())
                .doesNotContain(positionContextToDelete.getPositionId())
        ;
        assertThat(foundFormalExams)
                .hasSize(1)
                .map(FormalExam::getId)
                .contains(formalExamShouldNotBeDeleted.getId())
                .doesNotContain(formalExamToDelete.getId());
        assertThat(foundMaterialExams)
                .hasSize(1)
                .map(MaterialExam::getId)
                .contains(materialExamShouldNotBeDeleted.getId())
                .doesNotContain(materialExamToDelete.getId());
        assertThat(foundValidations)
                .hasSize(1)
                .map(Validation::getId)
                .contains(validationShouldNotBeDeleted.getId())
                .doesNotContain(validationToDelete.getId());
        assertThat(foundComplaints)
                .hasSize(1)
                .map(Complaint::getId)
                .contains(complaintShouldNotBeDeleted.getId())
                .doesNotContain(complaintToDelete.getId());
        verify(publishTransactionalEventsPort).publishComplaintUpdatedEvent(any());
    }

    @Test
    void whenOrderTypeIsNotHallmarking_thenDoNothing() {
        final var positionIdToDelete = UUID.randomUUID();
        final PositionContext positionContext = this.storageHelper.store(this.positionContextGenerator.generate(pc -> pc
                .positionId(positionIdToDelete)
                .formalExam(null)
                .materialExam(null)
                .validation(null)
                .complaint(null)
        ));

        handlerUnderTest.process(positionContext.getPositionId(), "other");

        assertThat(positionContextRepository.count()).isEqualTo(1);
        verify(publishTransactionalEventsPort, never()).publishComplaintUpdatedEvent(any());
    }

    @Test
    void whenPositionIdIsNull_thenThrowException() {
        assertThrows(ConstraintViolationException.class, () -> handlerUnderTest.process(null, OrderTypeService.SUPPORTED_ORDER_TYPE));
    }

}