package ch.admin.bazg.prezius.validation.adapter.in.rest.ui.complaint;

import ch.admin.bazg.prezius.validation.domain.valueobject.ComplaintDetails;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
interface GetComplaintsResponseMapper {

    List<GetComplaintUiResponseDto> toResponseDtoList(List<ComplaintDetails> complaintDetailsList);

    @Mapping(source = "complaint.id", target = "complaintId")
    @Mapping(source = "complaint.positionContext.positionId", target = "positionId")
    @Mapping(source = "complaint.immediateCompliance", target = "immediateCompliance")
    @Mapping(source = "complaint.contestedBatchCount", target = "contestedBatchCount")
    @Mapping(source = "complaint.contestedPieceCount", target = "contestedPieceCount")
    @Mapping(source = "complaint.description", target = "description")
    @Mapping(source = "complaint.complaintControlFeeHours", target = "complaintControlFeeHours")
    GetComplaintUiResponseDto toResponseDto(ComplaintDetails complaintDetails);
}
