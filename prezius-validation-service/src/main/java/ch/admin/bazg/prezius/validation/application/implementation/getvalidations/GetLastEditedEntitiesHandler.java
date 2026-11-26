package ch.admin.bazg.prezius.validation.application.implementation.getvalidations;

import ch.admin.bazg.prezius.validation.application.ports.in.query.GetLastEditedEntitiesQuery;
import ch.admin.bazg.prezius.validation.application.ports.out.persistence.GetComplaintPort;
import ch.admin.bazg.prezius.validation.application.ports.out.persistence.GetFormalExamPort;
import ch.admin.bazg.prezius.validation.application.ports.out.persistence.GetMaterialExamPort;
import ch.admin.bazg.prezius.validation.application.ports.out.persistence.GetValidationPort;
import ch.admin.bazg.prezius.validation.domain.Complaint;
import ch.admin.bazg.prezius.validation.domain.FormalExam;
import ch.admin.bazg.prezius.validation.domain.MaterialExam;
import ch.admin.bazg.prezius.validation.domain.Validation;
import ch.admin.bit.jeap.db.tx.TransactionalReadReplica;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@TransactionalReadReplica
class GetLastEditedEntitiesHandler implements GetLastEditedEntitiesQuery {

    private final GetFormalExamPort getFormalExamPort;
    private final GetMaterialExamPort getMaterialExamPort;
    private final GetValidationPort getValidationPort;
    private final GetComplaintPort getComplaintPort;

    @Override
    public LastModifiedEntitiesOutput get(final UUID orderId) {
        final FormalExam formalExam = getFormalExamPort.findLastEditedByOrderId(orderId).orElse(null);
        final MaterialExam materialExam = getMaterialExamPort.findLastEditedByOrderId(orderId).orElse(null);
        final Validation validation = getValidationPort.findLastEditedByOrderId(orderId).orElse(null);
        final Complaint complaint = getComplaintPort.findLastEditedByOrderId(orderId).orElse(null);

        return new LastModifiedEntitiesOutput(formalExam, materialExam, validation, complaint);
    }

    @Override
    public LastModifiedEntitiesOutput get(final String orderBusinessId) {
        final FormalExam formalExam = getFormalExamPort.findLastEditedFormalExamByOrderBusinessId(orderBusinessId).orElse(null);
        final MaterialExam materialExam = getMaterialExamPort.findLastEditedMaterialExamByOrderBusinessId(orderBusinessId).orElse(null);
        final Validation validation = getValidationPort.findLastEditedByOrderBusinessId(orderBusinessId).orElse(null);
        final Complaint complaint = getComplaintPort.findLastEditedComplaintByOrderBusinessId(orderBusinessId).orElse(null);

        return new LastModifiedEntitiesOutput(formalExam, materialExam, validation, complaint);
    }
}
