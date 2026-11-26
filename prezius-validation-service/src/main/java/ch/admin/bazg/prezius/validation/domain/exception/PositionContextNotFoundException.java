package ch.admin.bazg.prezius.validation.domain.exception;

import ch.admin.bazg.prezius.common.exceptions.PreziusNotFoundException;
import ch.admin.bazg.prezius.validation.domain.PositionContext;

import java.util.UUID;

public class PositionContextNotFoundException extends PreziusNotFoundException {

    public static final String TEMPLATE_MESSAGE = "Resource %s with id %s could not be found.";
    public static final String TEMPLATE_MESSAGE_ORDER_BUSINESS_ID = "Resource %s with orderBusinessId %s could not be found.";

    public PositionContextNotFoundException(final UUID positionId) {
        super(TEMPLATE_MESSAGE.formatted(PositionContext.class.getSimpleName(), positionId.toString()));
    }

    public PositionContextNotFoundException(final String orderBusinessId) {
        super(TEMPLATE_MESSAGE_ORDER_BUSINESS_ID.formatted(PositionContext.class.getSimpleName(), orderBusinessId));
    }
}
