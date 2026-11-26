package ch.admin.bazg.prezius.validation.adapter.in.rest.publicapi.audit;

import ch.admin.bazg.prezius.common.audit.AuditPublicDto;
import ch.admin.bazg.prezius.validation.application.ports.in.query.GetLastEditedEntitiesQuery;
import ch.admin.bazg.prezius.validation.domain.AuditedObject;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
interface ValidationAuditPublicRestDtoMapper {

    @Mapping(target = "fullName", source = "auditMetadata.modifiedBy.fullName")
    @Mapping(target = "preferredUsername", source = "auditMetadata.modifiedBy.preferredUsername")
    @Mapping(target = "system", source = "auditMetadata.modifiedBy.system")
    @Mapping(target = "modifiedDate", source = "auditMetadata.modifiedDate")
    AuditPublicDto toAuditPublicDto(AuditedObject auditedObject);

    @Mapping(target = "lastValidationAudit", source = "lastEditedValidation")
    @Mapping(target = "lastFormalExamAudit", source = "lastEditedFormalExam")
    @Mapping(target = "lastMaterialExamAudit", source = "lastEditedMaterialExam")
    @Mapping(target = "lastComplaintAudit", source = "lastEditedComplaint")
    ValidationAuditPublicRestDto toRestDto(GetLastEditedEntitiesQuery.LastModifiedEntitiesOutput getLastEditedValidationQueryOutput);
}
