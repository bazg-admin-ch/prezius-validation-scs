package ch.admin.bazg.prezius.validation.domain.exception;

import ch.admin.bazg.prezius.common.exceptions.PreziusNotFoundException;
import ch.admin.bazg.prezius.validation.domain.FormalExam;

import java.util.UUID;

public class FormalExamNotFoundException extends PreziusNotFoundException {

    public static final String TEMPLATE_MESSAGE = "Resource %s with id %s could not be found.";

    public FormalExamNotFoundException(final UUID formalExamId) {
        super(TEMPLATE_MESSAGE.formatted(FormalExam.class.getSimpleName(), formalExamId.toString()));
    }

}
