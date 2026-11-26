package ch.admin.bazg.prezius.validation.application.ports.out.external;

import java.util.UUID;

public interface GetFileCountPort {

    int getFileCountForPosition(final UUID positionId);
}
