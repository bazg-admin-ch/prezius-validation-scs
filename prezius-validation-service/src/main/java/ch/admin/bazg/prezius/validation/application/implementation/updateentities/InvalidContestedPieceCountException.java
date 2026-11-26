package ch.admin.bazg.prezius.validation.application.implementation.updateentities;

import ch.admin.bazg.prezius.common.exceptions.PreziusBusinessLogicException;

import java.util.UUID;

class InvalidContestedPieceCountException extends PreziusBusinessLogicException {

    public static final String TEMPLATE_MESSAGE = "On updating complaint of position %s and order %s:" +
            "Contested piece count cannot be greater than batch count";

    public InvalidContestedPieceCountException(final UUID positionId, final String orderBusinessId) {
        super(TEMPLATE_MESSAGE.formatted(positionId.toString(), orderBusinessId));
    }
}
