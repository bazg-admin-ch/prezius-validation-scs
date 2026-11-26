package ch.admin.bazg.prezius.validation.domain;

import org.springframework.stereotype.Component;

import java.util.function.Function;

@Component
public class FormalExamGenerator {

    public FormalExam generate() {
        return this.generate(null);
    }

    public FormalExam generate(final Function<FormalExam.FormalExamBuilder, FormalExam.FormalExamBuilder> formalExamDecorator) {
        final var formalExam = FormalExam.createNew();
        if (formalExamDecorator != null) {
            return formalExamDecorator.apply(formalExam.toBuilder()).build();
        }
        return formalExam;
    }
}
