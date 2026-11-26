package ch.admin.bazg.prezius.validation.generators.event;

import ch.admin.bazg.prezius.PreziusBatchModifiedEvent;
import ch.admin.bazg.prezius.PreziusBatchModifiedEventReferences;
import org.jeasy.random.EasyRandom;
import org.jeasy.random.EasyRandomParameters;
import org.jeasy.random.FieldPredicates;

import java.util.function.Consumer;

public class PreziusBatchModifiedEventGenerator {

    private final EasyRandom randomGenerator;

    public PreziusBatchModifiedEventGenerator() {
        final EasyRandomParameters parameters = new EasyRandomParameters();
        parameters.collectionSizeRange(0, 0);
        parameters.stringLengthRange(5, 9);
        parameters.excludeField(FieldPredicates.named("references"));
        this.randomGenerator = new EasyRandom(parameters);
    }

    public PreziusBatchModifiedEvent generate() {
        return generate(null);
    }

    public PreziusBatchModifiedEvent generate(final Consumer<PreziusBatchModifiedEventReferences> eventConsumer) {
        final var preziusBatchModifiedEvent = this.randomGenerator.nextObject(PreziusBatchModifiedEvent.class);
        final var references = this.randomGenerator.nextObject(PreziusBatchModifiedEventReferences.class);
        preziusBatchModifiedEvent.setReferences(references);
        if (eventConsumer != null) {
            eventConsumer.accept(preziusBatchModifiedEvent.getReferences());
        }
        return preziusBatchModifiedEvent;
    }
}
