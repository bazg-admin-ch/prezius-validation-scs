package ch.admin.bazg.prezius.validation.application.ports.out.persistence;

import ch.admin.bazg.prezius.validation.domain.FormalExam;

public interface StoreFormalExamPort {

    FormalExam store(FormalExam formalExam);

}
