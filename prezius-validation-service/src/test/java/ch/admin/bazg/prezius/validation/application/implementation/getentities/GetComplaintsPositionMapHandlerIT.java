package ch.admin.bazg.prezius.validation.application.implementation.getentities;

import ch.admin.bazg.prezius.validation.common.ITBase;
import ch.admin.bazg.prezius.validation.domain.Complaint;
import ch.admin.bazg.prezius.validation.domain.ExamStatus;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@RequiredArgsConstructor(onConstructor = @__(@Autowired))
class GetComplaintsPositionMapHandlerIT extends ITBase {

    private final GetPositionIdComplaintsMapHandler handlerUnderTest;

    @Test
    void whenComplaintIsExisting_thenReturnTheComplaintsWithTheirPositionUIID() {
        final UUID positionId = UUID.randomUUID();
        final UUID orderId = UUID.randomUUID();
        final Complaint complaint = complaintGenerator.generate();
        final var storedPositionContext = storageHelper.store(positionContextGenerator.generate(pc -> pc
                .orderId(orderId)
                .positionId(positionId)
                .complaint(complaint)
                .formalExam(formalExamGenerator.generate(fe -> fe.status(ExamStatus.CONFORM)))
                .materialExam(materialExamGenerator.generate(me -> me.status(ExamStatus.NOT_CONFORM)))
                .validation(validationGenerator.generate(v -> v.status(ExamStatus.ONGOING))
        )));

        final var resultMap = handlerUnderTest.getComplaintsWithPositionId(orderId);

        final var firstResultItem = resultMap.get(positionId);
        assertThat(firstResultItem).isNotNull();
        assertThat(firstResultItem.complaint().getId()).isEqualTo(storedPositionContext.getComplaint().getId());
        assertThat(firstResultItem.formalExamStatus()).isEqualTo(ExamStatus.CONFORM);
        assertThat(firstResultItem.materialExamStatus()).isEqualTo(ExamStatus.NOT_CONFORM);
        assertThat(firstResultItem.validationStatus()).isEqualTo(ExamStatus.ONGOING);
    }

    @Test
    void whenProcessComplaintExistsWithoutComplaint_thenReturnOnlyExistingComplaints() {
        final UUID positionId = UUID.randomUUID();
        final UUID orderId = UUID.randomUUID();
        final Complaint complaint = complaintGenerator.generate();
        storageHelper.store(positionContextGenerator.generate(pc -> pc
                .orderId(orderId)
                .positionId(UUID.randomUUID())
                .complaint(null)
                .formalExam(formalExamGenerator.generate())
                .materialExam(materialExamGenerator.generate())
                .validation(validationGenerator.generate()
                )));
        final var storedPositionContext = storageHelper.store(positionContextGenerator.generate(pc -> pc
                .orderId(orderId)
                .positionId(positionId)
                .complaint(complaint)
                .formalExam(formalExamGenerator.generate(fe -> fe.status(ExamStatus.CONFORM)))
                .materialExam(materialExamGenerator.generate(me -> me.status(ExamStatus.NOT_CONFORM)))
                .validation(validationGenerator.generate(v -> v.status(ExamStatus.ONGOING))
                )));

        final var resultMap = handlerUnderTest.getComplaintsWithPositionId(orderId);

        final var firstResultItem = resultMap.get(positionId);
        assertThat(firstResultItem).isNotNull();
        assertThat(firstResultItem.complaint().getId()).isEqualTo(storedPositionContext.getComplaint().getId());
        assertThat(firstResultItem.formalExamStatus()).isEqualTo(ExamStatus.CONFORM);
        assertThat(firstResultItem.materialExamStatus()).isEqualTo(ExamStatus.NOT_CONFORM);
        assertThat(firstResultItem.validationStatus()).isEqualTo(ExamStatus.ONGOING);
    }

    @Test
    void whenProcessComplaintExistsOnlyWithoutComplaint_thenReturnEmptyList() {
        final UUID positionId = UUID.randomUUID();
        final UUID orderId = UUID.randomUUID();
        storageHelper.store(positionContextGenerator.generate(pc -> pc
                .orderId(orderId)
                .positionId(positionId)
                .complaint(null)
                .formalExam(formalExamGenerator.generate())
                .materialExam(materialExamGenerator.generate())
                .validation(validationGenerator.generate()
                )));


        final var resultMap = handlerUnderTest.getComplaintsWithPositionId(orderId);

        assertThat(resultMap).isEmpty();
    }

    @Test
    void whenNoComplaintExists_thenReturnEmpty() {
        final var resultMap = handlerUnderTest.getComplaintsWithPositionId(UUID.randomUUID());

        assertThat(resultMap).isEmpty();
    }

}