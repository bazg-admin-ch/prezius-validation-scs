package ch.admin.bazg.prezius.validation.domain.exception;

import ch.admin.bazg.prezius.common.exceptions.PreziusNotFoundException;
import ch.admin.bazg.prezius.validation.domain.Complaint;

import java.util.UUID;

public class ComplaintNotFoundException extends PreziusNotFoundException {

    public static final String TEMPLATE_MESSAGE = "Resource %s with id %s could not be found.";

    public ComplaintNotFoundException(final UUID complaintId) {
        super(TEMPLATE_MESSAGE.formatted(Complaint.class.getSimpleName(), complaintId.toString()));
    }

}
