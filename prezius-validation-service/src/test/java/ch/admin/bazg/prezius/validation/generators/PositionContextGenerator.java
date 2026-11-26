package ch.admin.bazg.prezius.validation.generators;

import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.validation.domain.PositionContext;
import ch.admin.bazg.prezius.validation.domain.FormalExamGenerator;
import ch.admin.bazg.prezius.validation.domain.MaterialExamGenerator;
import ch.admin.bazg.prezius.validation.domain.ValidationGenerator;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.function.Function;

@Component
@NoArgsConstructor
public class PositionContextGenerator {

    private final FormalExamGenerator formalExamGenerator = new FormalExamGenerator();
    private final MaterialExamGenerator materialExamGenerator = new MaterialExamGenerator();
    private final ValidationGenerator validationGenerator = new ValidationGenerator();

    public PositionContext generate() {
        return this.generate(null);
    }

    public PositionContext generate(Function<PositionContext.PositionContextBuilder, PositionContext.PositionContextBuilder> positionContextDecorator) {
        final var positionContext = PositionContext.createNew(
                UUID.randomUUID(), UUID.randomUUID(),
                "BUSINESS_ID", ControlOffice.BASC,
                formalExamGenerator.generate(),
                materialExamGenerator.generate(),
                validationGenerator.generate()
        );
        if (positionContextDecorator != null) {
            return positionContextDecorator.apply(positionContext.toBuilder()).build();
        }
        return positionContext;
    }
}
