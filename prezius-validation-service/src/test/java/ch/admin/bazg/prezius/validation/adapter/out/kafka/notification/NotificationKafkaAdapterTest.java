package ch.admin.bazg.prezius.validation.adapter.out.kafka.notification;

import ch.admin.bazg.notification.infrastructure.kafka.event.Attachment;
import ch.admin.bazg.notification.infrastructure.kafka.event.NotificationCreateNotificationCommand;
import ch.admin.bazg.prezius.validation.domain.valueobject.OrderGenerator;
import ch.admin.bazg.prezius.validation.domain.valueobject.Position;
import ch.admin.bazg.prezius.validation.domain.valueobject.PositionGenerator;
import ch.admin.bit.jeap.messaging.avro.security.AvroClassSecurity;
import ch.admin.bit.jeap.messaging.transactionaloutbox.outbox.TransactionalOutbox;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.support.ResourceBundleMessageSource;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificationKafkaAdapterTest {

    @BeforeAll
    static void installAvroClassWhitelist() {
        AvroClassSecurity.installDefaultIfMissing();
    }

    @Mock
    private TransactionalOutbox transactionalOutbox;
    @Mock
    private NotificationRestProperties restProperties;

    private NotificationKafkaAdapter adapterUnderTest;

    private final OrderGenerator orderGenerator = new OrderGenerator();
    private final PositionGenerator positionGenerator = new PositionGenerator();

    private static final Integer APPLICATION_ID = 1;
    private static final String BUSINESS_PARTNER_ROLE = "businessPartnerRole";
    private static final String ORDER_APPLICATION_URL = "order-application-url";
    private static final String REASON = "This is the reason of the complaint";

    @BeforeEach
    void setUp() {
        when(restProperties.applicationId()).thenReturn(APPLICATION_ID);
        when(restProperties.businessPartnerRole()).thenReturn(BUSINESS_PARTNER_ROLE);

        final var messageSource = new ResourceBundleMessageSource();
        messageSource.setBasename("messages");
        messageSource.setDefaultEncoding("UTF-8");
        final var notificationMessages = new NotificationMessages(messageSource);
        final var notificationAttachments = new NotificationAttachments(messageSource);
        adapterUnderTest = new NotificationKafkaAdapter(transactionalOutbox, restProperties, notificationMessages, notificationAttachments);
    }

    @Test
    void sendMaterialCertificateRequiredNotification_whenCalled_thenCallTransactionalOutbox() {
        when(restProperties.orderApplicationUrl()).thenReturn(ORDER_APPLICATION_URL);

        final var order = this.orderGenerator.generate();
        final Position.AnalysisOrderReference orderReference = new Position.AnalysisOrderReference(order.orderId(), order.orderBusinessId());
        final var position = positionGenerator.generate(pos -> pos.analysisOrderReference(orderReference));
        final String positionNr = String.valueOf(position.number());

        adapterUnderTest.sendMaterialCertificateRequiredNotification(order, positionNr);

        final var argumentCaptor = ArgumentCaptor.forClass(NotificationCreateNotificationCommand.class);
        verify(transactionalOutbox).sendMessage(argumentCaptor.capture(), eq(NotificationCreateNotificationCommand.TypeRef.DEFAULT_TOPIC));
        final var payload = argumentCaptor.getValue().getPayload();
        assertThat(payload).isNotNull();
        assertThat(payload.getNotificationTypeUUID()).isNotBlank();
        assertThat(payload.getApplicationID()).isEqualTo(APPLICATION_ID);
        assertThat(payload.getMessages()).hasSize(4);
        assertThat(payload.getMessages()).extracting("languageCode")
                .containsExactlyInAnyOrder("DE", "FR", "IT", "EN");
        payload.getMessages().forEach(message -> {
            assertThat(message.getSubject()).isNotBlank();
            assertThat(message.getBody()).isNotBlank();
            assertThat(message.getBody()).contains(order.orderBusinessId()).contains(positionNr);
        });
        assertThat(payload.getTarget().getProfileGroupForeignIDs()).isEqualTo(List.of(BUSINESS_PARTNER_ROLE));
        assertThat(payload.getAttachments()).hasSize(1);
        assertThat(payload.getAttachments().getFirst().getAttachment()).hasSize(4);
        assertThat(payload.getAttachments().getFirst().getAttachment())
                .extracting(Attachment::getLanguageCode)
                .containsExactlyInAnyOrder("DE", "FR", "IT", "EN");
        assertThat(payload.getAttachments().getFirst().getAttachment().getFirst().getLink()).isEqualTo("%s/views/hallmarking-orders/%s/details".formatted(ORDER_APPLICATION_URL, order.orderId()));
    }

    @Test
    void sendComplaintNotification_whenCalled_thenCallTransactionalOutbox() {
        when(restProperties.orderApplicationUrl()).thenReturn(ORDER_APPLICATION_URL);

        final var order = this.orderGenerator.generate();
        final Position.AnalysisOrderReference orderReference = new Position.AnalysisOrderReference(order.orderId(), order.orderBusinessId());
        final var position = positionGenerator.generate(pos -> pos.analysisOrderReference(orderReference));
        final String positionNr = String.valueOf(position.number());

        adapterUnderTest.sendComplaintNotification(order, positionNr, REASON);

        final var argumentCaptor = ArgumentCaptor.forClass(NotificationCreateNotificationCommand.class);
        verify(transactionalOutbox).sendMessage(argumentCaptor.capture(), eq(NotificationCreateNotificationCommand.TypeRef.DEFAULT_TOPIC));
        final var payload = argumentCaptor.getValue().getPayload();
        assertThat(payload).isNotNull();
        assertThat(payload.getNotificationTypeUUID()).isNotBlank();
        assertThat(payload.getApplicationID()).isEqualTo(APPLICATION_ID);
        assertThat(payload.getMessages()).hasSize(4);
        assertThat(payload.getMessages()).extracting("languageCode")
                .containsExactlyInAnyOrder("DE", "FR", "IT", "EN");
        payload.getMessages().forEach(message -> {
            assertThat(message.getSubject()).isNotBlank();
            assertThat(message.getBody()).isNotBlank();
            assertThat(message.getBody()).contains(order.orderBusinessId()).contains(positionNr).contains(REASON);
        });
        assertThat(payload.getTarget().getProfileGroupForeignIDs()).isEqualTo(List.of(BUSINESS_PARTNER_ROLE));
        assertThat(payload.getAttachments()).hasSize(1);
        assertThat(payload.getAttachments().getFirst().getAttachment()).hasSize(4);
        assertThat(payload.getAttachments().getFirst().getAttachment().getFirst().getLink()).isEqualTo("%s/views/hallmarking-orders/%s/details".formatted(ORDER_APPLICATION_URL, order.orderId()));
    }
}
