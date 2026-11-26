package ch.admin.bazg.prezius.validation.adapter.out.kafka;

import ch.admin.bazg.notification.infrastructure.kafka.event.NotificationCreateNotificationCommand;
import ch.admin.bazg.prezius.PreziusComplaintUpdatedEvent;
import ch.admin.bazg.prezius.PreziusFormalExamUpdatedEvent;
import ch.admin.bazg.prezius.PreziusMaterialExamUpdatedEvent;
import ch.admin.bazg.prezius.PreziusValidationUpdatedEvent;
import ch.admin.bit.jeap.messaging.annotations.JeapMessageProducerContracts;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.context.annotation.Configuration;

@JeapMessageProducerContracts({
        PreziusFormalExamUpdatedEvent.TypeRef.class,
        PreziusMaterialExamUpdatedEvent.TypeRef.class,
        PreziusValidationUpdatedEvent.TypeRef.class,
        PreziusComplaintUpdatedEvent.TypeRef.class,
        NotificationCreateNotificationCommand.TypeRef.class
})
@Configuration
@NoArgsConstructor(access = AccessLevel.PACKAGE)
class KafkaProducerContractConfig {

    static final String SYSTEM_NAME = "PREZIUS";
    static final String SERVICE_NAME = "prezius-validation-scs";
}