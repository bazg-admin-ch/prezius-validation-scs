package ch.admin.bazg.prezius.validation.adapter.in.rest.publicapi.materialexam;

import ch.admin.bazg.prezius.validation.domain.MaterialExam;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
interface GetMaterialExamsResponsePublicDtoMapper {

    @Mapping(target = "positionId", source = "materialExam.positionContext.positionId")
    GetMaterialExamResponsePublicDto toResponseDto(MaterialExam materialExam);

    List<GetMaterialExamResponsePublicDto> toResponseDtoList(List<MaterialExam> materialExams);

}
