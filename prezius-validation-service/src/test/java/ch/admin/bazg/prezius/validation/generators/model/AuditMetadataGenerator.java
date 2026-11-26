package ch.admin.bazg.prezius.validation.generators.model;

import ch.admin.bazg.prezius.common.audit.AuditMetadata;
import org.jeasy.random.EasyRandom;
import org.jeasy.random.EasyRandomParameters;
import org.springframework.stereotype.Component;

import java.util.function.Consumer;

@Component
public class AuditMetadataGenerator {

    private final EasyRandom randomObjectGenerator;

    public AuditMetadataGenerator() {
        final EasyRandomParameters parameters = new EasyRandomParameters();
        parameters.collectionSizeRange(0, 0);
        parameters.stringLengthRange(5, 9);
        this.randomObjectGenerator = new EasyRandom(parameters);
    }

    public AuditMetadata generate() {
        return this.generate(null);
    }

    public AuditMetadata generate(Consumer<AuditMetadata> auditMetadataDecorator) {
        final AuditMetadata auditMetadata = this.randomObjectGenerator.nextObject(AuditMetadata.class);

        if (auditMetadataDecorator != null) {
            auditMetadataDecorator.accept(auditMetadata);
        }
        return auditMetadata;
    }
}
