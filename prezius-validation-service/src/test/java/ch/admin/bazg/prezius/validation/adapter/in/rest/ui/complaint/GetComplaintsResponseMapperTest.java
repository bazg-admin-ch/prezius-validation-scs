package ch.admin.bazg.prezius.validation.adapter.in.rest.ui.complaint;

import ch.admin.bazg.prezius.validation.domain.ComplaintGenerator;
import ch.admin.bazg.prezius.validation.domain.ExamStatus;
import ch.admin.bazg.prezius.validation.domain.valueobject.ComplaintDetails;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
@SpringBootTest(classes = {GetComplaintsResponseMapperImpl.class})
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
class GetComplaintsResponseMapperTest {

    private final GetComplaintsResponseMapper mapperUnderTest;

    private final ComplaintGenerator complaintGenerator = new ComplaintGenerator();

    @Test
    void toResponseDtoList_whenCalled_thenReturnMapped() {
        final var complaint = complaintGenerator.generate();
        final var complaintDetails = new ComplaintDetails(
                complaint,
                1,
                ExamStatus.CONFORM,
                ExamStatus.NOT_CONFORM,
                ExamStatus.ONGOING,
                2,
                3,
                4
        );

        final var mappedList = mapperUnderTest.toResponseDtoList(List.of(complaintDetails));

        assertThat(mappedList).hasSize(1);
        assertThat(mappedList.getFirst().complaintId()).isEqualTo(complaint.getId());
        assertThat(mappedList.getFirst().positionId()).isEqualTo(complaint.getPositionContext().getPositionId());
        assertThat(mappedList.getFirst().positionNumber()).isEqualTo(complaintDetails.positionNumber());
        assertThat(mappedList.getFirst().formalExamStatus()).isEqualTo(complaintDetails.formalExamStatus());
        assertThat(mappedList.getFirst().materialExamStatus()).isEqualTo(complaintDetails.materialExamStatus());
        assertThat(mappedList.getFirst().validationStatus()).isEqualTo(complaintDetails.validationStatus());
        assertThat(mappedList.getFirst().immediateCompliance()).isEqualTo(complaint.getImmediateCompliance());
        assertThat(mappedList.getFirst().positionBatchCount()).isEqualTo(complaintDetails.positionBatchCount());
        assertThat(mappedList.getFirst().positionPieceCount()).isEqualTo(complaintDetails.positionPieceCount());
        assertThat(mappedList.getFirst().contestedBatchCount()).isEqualTo(complaint.getContestedBatchCount());
        assertThat(mappedList.getFirst().contestedPieceCount()).isEqualTo(complaint.getContestedPieceCount());
        assertThat(mappedList.getFirst().description()).isEqualTo(complaint.getDescription());
        assertThat(mappedList.getFirst().documentCount()).isEqualTo(complaintDetails.documentCount());
        assertThat(mappedList.getFirst().complaintControlFeeHours()).isEqualTo(complaint.getComplaintControlFeeHours());
    }

}