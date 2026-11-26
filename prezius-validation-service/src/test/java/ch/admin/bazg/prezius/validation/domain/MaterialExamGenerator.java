package ch.admin.bazg.prezius.validation.domain;

import org.springframework.stereotype.Component;

import java.util.function.Function;

@Component
public class MaterialExamGenerator {

    public MaterialExam generate() {
        return this.generate(null);
    }

    public MaterialExam generate(final Function<MaterialExam.MaterialExamBuilder, MaterialExam.MaterialExamBuilder> materialExamDecorator) {
        final var materialExam = MaterialExam.createNew(false);
        if (materialExamDecorator != null) {
            return materialExamDecorator.apply(materialExam.toBuilder()).build();
        }
        return materialExam;
    }
}
