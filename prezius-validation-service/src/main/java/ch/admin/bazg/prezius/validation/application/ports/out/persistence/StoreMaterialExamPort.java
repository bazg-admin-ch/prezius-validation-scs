package ch.admin.bazg.prezius.validation.application.ports.out.persistence;

import ch.admin.bazg.prezius.validation.domain.MaterialExam;

public interface StoreMaterialExamPort {

    MaterialExam store(MaterialExam materialExam);

}
