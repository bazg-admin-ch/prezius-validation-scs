package ch.admin.bazg.prezius.validation.application.ports.out.messaging;

import ch.admin.bazg.prezius.validation.domain.Complaint;
import ch.admin.bazg.prezius.validation.domain.FormalExam;
import ch.admin.bazg.prezius.validation.domain.MaterialExam;
import ch.admin.bazg.prezius.validation.domain.Validation;

public interface PublishTransactionalEventsPort {

    void publishComplaintUpdatedEvent(Complaint complaint);
    void publishFormalExamUpdatedEvent(FormalExam formalExam);
    void publishMaterialExamUpdatedEvent(MaterialExam materialExam);
    void publishValidationUpdatedEvent(Validation validation);

}
