package ch.admin.bazg.prezius.validation.adapter.in.rest.ui.materialexam;

import ch.admin.bazg.prezius.validation.domain.valueobject.MaterialExamDetails;
import ch.admin.bazg.prezius.validation.domain.valueobject.Position;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.List;

@Mapper(componentModel = "spring")
interface GetMaterialExamsResponseMapper {

    @Mapping(target = "id", source = "materialExam.id")
    @Mapping(target = "orderBusinessId", source = "materialExam.positionContext.orderBusinessId")
    @Mapping(target = "orderId", source = "materialExam.positionContext.orderId")
    @Mapping(target = "positionId", source = "materialExam.positionContext.positionId")
    @Mapping(target = "status", source = "materialExam.status")
    @Mapping(target = "screeningTestCount", source = "materialExam.screeningTestCount")
    @Mapping(target = "destructiveAnalysisRequired", source = "materialExam.destructiveAnalysisRequired")
    @Mapping(target = "certificateRequiredByEmployee", source = "materialExam.certificateRequiredByEmployee")
    @Mapping(target = "certificateRequiredBySystem", source = "materialExam.certificateRequiredBySystem")
    @Mapping(target = "comments", source = "materialExam.comments")
    @Mapping(target = "creationDate", source = "materialExam.creationDate")
    @Mapping(target = "hasReferencedAnalysisOrder", source = "analysisOrderReference", qualifiedByName = "hasReferencedAnalysisOrder")
    GetMaterialExamResponseDto toResponseDto(MaterialExamDetails materialExamDetails);

    @Named("hasReferencedAnalysisOrder")
    default boolean hasReferencedAnalysisOrder(final Position.AnalysisOrderReference reference) {
        return reference != null;
    }

    List<GetMaterialExamResponseDto> toResponseDtoList(List<MaterialExamDetails> materialExamDetailsList);

}
