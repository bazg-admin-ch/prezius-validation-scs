package ch.admin.bazg.prezius.validation.application.ports.out.persistence;

import ch.admin.bazg.prezius.validation.domain.Complaint;

public interface StoreComplaintPort {

    Complaint store(Complaint complaint);

}
