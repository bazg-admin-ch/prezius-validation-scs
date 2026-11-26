package ch.admin.bazg.prezius.validation.domain.valueobject;

import ch.admin.bazg.prezius.validation.domain.Complaint;
import ch.admin.bazg.prezius.validation.domain.ExamStatus;

public record ComplaintDetails(
            Complaint complaint,
            int positionNumber,
            ExamStatus formalExamStatus,
            ExamStatus materialExamStatus,
            ExamStatus validationStatus,
            int positionBatchCount,
            int positionPieceCount,
            int documentCount
    ) {}