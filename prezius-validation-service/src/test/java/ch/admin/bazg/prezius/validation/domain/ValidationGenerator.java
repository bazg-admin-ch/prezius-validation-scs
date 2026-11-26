package ch.admin.bazg.prezius.validation.domain;

import org.springframework.stereotype.Component;

import java.util.function.Function;

@Component
public class ValidationGenerator {

    public Validation generate() {
        return generate(null);
    }

    public Validation generate(final Function<Validation.ValidationBuilder, Validation.ValidationBuilder> validationDecorator) {
        final var validation = Validation.createNew(false, false);
        if (validationDecorator != null) {
            return validationDecorator.apply(validation.toBuilder()).build();
        }
        return validation;
    }
}
