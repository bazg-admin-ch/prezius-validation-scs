package ch.admin.bazg.prezius.validation.application.ports.in.query;

import ch.admin.bazg.prezius.validation.domain.Complaint;
import ch.admin.bazg.prezius.validation.domain.FormalExam;
import ch.admin.bazg.prezius.validation.domain.MaterialExam;
import ch.admin.bazg.prezius.validation.domain.Validation;

import java.util.UUID;

public interface GetLastEditedEntitiesQuery {

    LastModifiedEntitiesOutput get(UUID orderId);
    LastModifiedEntitiesOutput get(String orderBusinessId);

    record LastModifiedEntitiesOutput(FormalExam lastEditedFormalExam,
                                      MaterialExam lastEditedMaterialExam,
                                      Validation lastEditedValidation,
                                      Complaint lastEditedComplaint) {

    }
}
