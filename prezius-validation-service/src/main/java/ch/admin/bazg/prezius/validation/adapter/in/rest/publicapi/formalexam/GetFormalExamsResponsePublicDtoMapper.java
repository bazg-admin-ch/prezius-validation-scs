package ch.admin.bazg.prezius.validation.adapter.in.rest.publicapi.formalexam;

import ch.admin.bazg.prezius.validation.domain.FormalExam;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
interface GetFormalExamsResponsePublicDtoMapper {

    @Mapping(target = "positionId", source = "positionContext.positionId")
    GetFormalExamResponsePublicDto toResponseDto(FormalExam formalExam);

    List<GetFormalExamResponsePublicDto> toResponseDtoList(List<FormalExam> formalExams);
}
