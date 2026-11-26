package ch.admin.bazg.prezius.validation.application.ports.in.query;

import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;
import ch.admin.bazg.prezius.validation.domain.valueobject.MaterialExamDetails;
import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.UUID;

@Validated
public interface GetMaterialExamDetailsQuery {

    List<MaterialExamDetails> getByOrderId(@NotNull UUID orderId, @NotNull AuthorizationInfo authorizationInfo);

}
