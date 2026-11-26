package ch.admin.bazg.prezius.validation.application.ports.in.query;

import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;
import ch.admin.bazg.prezius.validation.domain.valueobject.ComplaintDetails;
import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.UUID;

@Validated
public interface GetComplaintsQuery {

    List<ComplaintDetails> getByOrderId(@NotNull UUID orderId, @NotNull AuthorizationInfo authorizationInfo);
}
