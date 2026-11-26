package ch.admin.bazg.prezius.validation.application.ports.out.persistence;

import ch.admin.bazg.prezius.validation.domain.Validation;

public interface StoreValidationPort {

    Validation store(Validation validation);

}
