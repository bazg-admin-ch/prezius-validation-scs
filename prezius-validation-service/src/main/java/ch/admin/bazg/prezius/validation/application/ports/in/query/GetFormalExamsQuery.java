package ch.admin.bazg.prezius.validation.application.ports.in.query;

import ch.admin.bazg.prezius.validation.domain.FormalExam;
import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.UUID;

@Validated
public interface GetFormalExamsQuery {

    List<FormalExam> getByOrderId(@NotNull UUID orderId);

}
