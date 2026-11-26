package ch.admin.bazg.prezius.validation.application.ports.in.query;

import java.util.List;
import java.util.UUID;

public interface GetContestedPieceCountQuery {

    int get(final List<UUID> orderIds);

}
