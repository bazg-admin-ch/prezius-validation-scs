package ch.admin.bazg.prezius.validation.generators.event;

import ch.admin.bazg.prezius.event.v1.PreziusOrderMaterialReceivedEvent;
import ch.admin.bazg.prezius.event.v1.PreziusOrderMaterialReceivedEventReferences;
import org.jeasy.random.EasyRandom;
import org.jeasy.random.EasyRandomParameters;
import org.jeasy.random.FieldPredicates;

import java.util.function.Consumer;

public class PreziusOrderMaterialReceivedEventGenerator {

    private final EasyRandom randomGenerator;

    public PreziusOrderMaterialReceivedEventGenerator() {
        final EasyRandomParameters parameters = new EasyRandomParameters();
        parameters.collectionSizeRange(0, 0);
        parameters.stringLengthRange(5, 9);
        parameters.excludeField(FieldPredicates.named("references"));
        this.randomGenerator = new EasyRandom(parameters);
    }

    public PreziusOrderMaterialReceivedEvent generate() {
        return generate(null);
    }

    public PreziusOrderMaterialReceivedEvent generate(final Consumer<PreziusOrderMaterialReceivedEventReferences> eventConsumer) {
        final var preziusOrderMaterialReceivedEvent = this.randomGenerator.nextObject(PreziusOrderMaterialReceivedEvent.class);
        final var references = this.randomGenerator.nextObject(PreziusOrderMaterialReceivedEventReferences.class);
        preziusOrderMaterialReceivedEvent.setReferences(references);
        if (eventConsumer != null) {
            eventConsumer.accept(preziusOrderMaterialReceivedEvent.getReferences());
        }
        return preziusOrderMaterialReceivedEvent;
    }
}
