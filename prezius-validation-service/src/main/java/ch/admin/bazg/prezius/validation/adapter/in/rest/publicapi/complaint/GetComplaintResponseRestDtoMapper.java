package ch.admin.bazg.prezius.validation.adapter.in.rest.publicapi.complaint;

import ch.admin.bazg.prezius.validation.application.ports.in.query.GetPositionIdComplaintsMapQuery;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.Map;
import java.util.UUID;

@Mapper(componentModel = "spring")
interface GetComplaintResponseRestDtoMapper {

    Map<UUID, GetPositionIdComplaintsMapPublicRestController.GetComplaintResponseRestDto> toResponseMapDto(
            Map<UUID, GetPositionIdComplaintsMapQuery.ComplaintOutputItem> map);

    @Mapping(source = "complaint.id", target = "complaintId")
    @Mapping(source = "complaint.positionContext.orderId", target = "orderId")
    @Mapping(source = "complaint.positionContext.orderBusinessId", target = "orderBusinessId")
    @Mapping(source = "complaint.positionContext.positionId", target = "positionId")
    @Mapping(source = "complaint.immediateCompliance", target = "immediateCompliance")
    @Mapping(source = "complaint.contestedBatchCount", target = "contestedBatchCount")
    @Mapping(source = "complaint.contestedPieceCount", target = "contestedPieceCount")
    @Mapping(source = "complaint.description", target = "description")
    @Mapping(source = "complaint.complaintControlFeeHours", target = "complaintControlFeeHours")
    GetPositionIdComplaintsMapPublicRestController.GetComplaintResponseRestDto toResponseItemDto(
            GetPositionIdComplaintsMapQuery.ComplaintOutputItem item);
}
