package ch.admin.bazg.prezius.validation.adapter.in.rest.ui.validation;

import ch.admin.bazg.prezius.validation.domain.Validation;
import ch.admin.bazg.prezius.validation.domain.valueobject.Position;
import ch.admin.bazg.prezius.validation.domain.valueobject.ValidationDetails;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.List;

@Mapper(componentModel = "spring")
interface GetValidationsResponseMapper {

    @Mapping(target = "id", source = "validation.id")
    @Mapping(target = "orderBusinessId", source = "validation.positionContext.orderBusinessId")
    @Mapping(target = "orderId", source = "validation.positionContext.orderId")
    @Mapping(target = "positionId", source = "validation.positionContext.positionId")
    @Mapping(target = "positionNumber", source = "positionNumber")
    @Mapping(target = "status", source = "validation.status")
    @Mapping(target = "controlSampleCount", source = "validation.controlSampleCount")
    @Mapping(target = "orderRiskProfile", source = "riskProfile")
    @Mapping(target = "comments", source = "validation.comments")
    @Mapping(target = "creationDate", source = "validation.creationDate")
    @Mapping(target = "certificateRequired", source = "validation.certificateRequired")
    @Mapping(target = "certificateUploaded", source = "validation.certificateUploaded")
    @Mapping(target = "certificateCheckStatus", source = "validation", qualifiedByName = "toCertificateCheckStatus")
    GetValidationResponseDto toResponseDto(ValidationDetails validationDetails);

    List<GetValidationResponseDto> toResponseDtoList(List<ValidationDetails> validationDetailsList);

    @Named("toCertificateCheckStatus")
    default Validation.CertificateCheckStatus toCertificateCheckStatus(Validation validation) {
       return validation != null ? validation.getCertificateCheckStatus() : null;
    }

    GetValidationResponseDto.AnalysisOrderReferenceDto toAnalysisOrderReferenceDto(Position.AnalysisOrderReference analysisOrderReference);
}
