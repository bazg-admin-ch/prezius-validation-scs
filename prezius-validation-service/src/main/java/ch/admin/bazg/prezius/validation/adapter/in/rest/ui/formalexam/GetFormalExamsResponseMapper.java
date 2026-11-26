package ch.admin.bazg.prezius.validation.adapter.in.rest.ui.formalexam;

import ch.admin.bazg.prezius.validation.domain.valueobject.FormalExamDetails;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
interface GetFormalExamsResponseMapper {

    @Mapping(target = "id", source = "formalExam.id")
    @Mapping(target = "orderBusinessId", source = "formalExam.positionContext.orderBusinessId")
    @Mapping(target = "orderId", source = "formalExam.positionContext.orderId")
    @Mapping(target = "positionId", source = "formalExam.positionContext.positionId")
    @Mapping(target = "status", source = "formalExam.status")
    @Mapping(target = "examCount", source = "formalExam.examCount")
    @Mapping(target = "comments", source = "formalExam.comments")
    @Mapping(target = "creationDate", source = "formalExam.creationDate")
    GetFormalExamResponseDto toResponseDto(FormalExamDetails formalExamDetails);

    List<GetFormalExamResponseDto> toResponseDtoList(List<FormalExamDetails> formalExamDetailsList);
}
