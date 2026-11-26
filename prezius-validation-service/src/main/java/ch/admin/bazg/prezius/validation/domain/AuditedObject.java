package ch.admin.bazg.prezius.validation.domain;

import ch.admin.bazg.prezius.common.audit.AuditMetadata;


public interface AuditedObject {

    AuditMetadata getAuditMetadata();
    void updateAuditMetadata(AuditMetadata auditMetadata);

}
