package ch.admin.bazg.prezius.validation.domain.domainservice;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class OrderTypeService {

    public static final String SUPPORTED_ORDER_TYPE = "HALLMARKING";

    public static boolean isSupportedOrderType(final String orderTypeValue) {
        return SUPPORTED_ORDER_TYPE.equals(orderTypeValue);
    }
}
