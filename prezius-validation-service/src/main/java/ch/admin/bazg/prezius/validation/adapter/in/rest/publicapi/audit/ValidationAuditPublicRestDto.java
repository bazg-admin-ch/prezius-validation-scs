package ch.admin.bazg.prezius.validation.adapter.in.rest.publicapi.audit;

import ch.admin.bazg.prezius.common.audit.AuditPublicDto;


record ValidationAuditPublicRestDto(AuditPublicDto lastValidationAudit,
                                    AuditPublicDto lastFormalExamAudit,
                                    AuditPublicDto lastMaterialExamAudit,
                                    AuditPublicDto lastComplaintAudit) {

}

