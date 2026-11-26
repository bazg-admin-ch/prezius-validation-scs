package ch.admin.bazg.prezius.validation.domain;

import ch.admin.bazg.prezius.validation.generators.PositionContextGenerator;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.function.Function;

@Component
public class ComplaintGenerator {

    private final PositionContextGenerator positionContextGenerator = new PositionContextGenerator();

    public Complaint generate() {
        return this.generate(null);
    }

    public Complaint generate(final Function<Complaint.ComplaintBuilder, Complaint.ComplaintBuilder> decorator) {
        final var positionContext = this.positionContextGenerator.generate();
        final var complaint = Complaint.createNew(positionContext);
        complaint.update(false, 1, 1, "Description", BigDecimal.valueOf(5));
        if (decorator != null) {
            return decorator.apply(complaint.toBuilder()).build();
        }
        return complaint;
    }
}
