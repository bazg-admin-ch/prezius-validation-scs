package ch.admin.bazg.prezius.validation.application.implementation.updateentities;

import ch.admin.bazg.prezius.common.exceptions.PreziusBusinessLogicException;

import java.util.UUID;

class NoCertificateUploadedException extends PreziusBusinessLogicException {

    public static final String TEMPLATE_MESSAGE = """
            Validation of position %s and order %s cannot be set to conform because certificate is not yet uploaded
            """;

    public NoCertificateUploadedException(final UUID positionId, final String orderBusinessId) {
        super(TEMPLATE_MESSAGE.formatted(positionId.toString(), orderBusinessId));
    }
}
