package ch.admin.bazg.prezius.validation.adapter.out.kafka.notification;

import ch.admin.bazg.notification.infrastructure.kafka.event.Message;
import ch.admin.bit.jeap.messaging.avro.security.AvroClassSecurity;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.support.ResourceBundleMessageSource;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class NotificationMessagesTest {

    @BeforeAll
    static void installAvroClassWhitelist() {
        AvroClassSecurity.installDefaultIfMissing();
    }

    private static final String ORDER_ID = "orderId";
    private static final String POSITION_ID = "positionNumber";
    private static final String REASON = "reason";

    private NotificationMessages notificationMessages;

    @BeforeEach
    void setUp() {
        final var messageSource = new ResourceBundleMessageSource();
        messageSource.setBasename("messages");
        messageSource.setDefaultEncoding("UTF-8");
        notificationMessages = new NotificationMessages(messageSource);
    }

    @Test
    void getMaterialCertificateRequiredNotificationMessages_shouldReturnMessagesForAllLanguages() {
        final List<Message> messages = notificationMessages.getMaterialCertificateRequiredNotificationMessages(ORDER_ID, POSITION_ID);

        assertThat(messages).hasSize(4);
        assertThat(messages).extracting(Message::getLanguageCode)
                .containsExactlyInAnyOrder("DE", "FR", "IT", "EN");
        messages.forEach(message -> {
            assertThat(message.getSubject()).isNotBlank();
            assertThat(message.getBody()).isNotBlank();
        });
    }

    @Test
    void getMaterialCertificateRequiredNotificationMessages_deMessage_shouldContainCorrectPlaceholders() {
        final List<Message> messages = notificationMessages.getMaterialCertificateRequiredNotificationMessages(ORDER_ID, POSITION_ID);
        final Message deMessage = findByLanguage(messages, "DE");

        assertThat(deMessage.getSubject()).isEqualTo("Bearbeitung unterbrochen. Intervention erforderlich.");
        assertThat(deMessage.getBody()).contains(ORDER_ID).contains(POSITION_ID);
        assertThat(deMessage.getBody()).contains("Bitte reichen Sie das/die Materialzertifikat(e) ein.");
    }

    @Test
    void getMaterialCertificateRequiredNotificationMessages_frMessage_shouldContainCorrectPlaceholders() {
        final List<Message> messages = notificationMessages.getMaterialCertificateRequiredNotificationMessages(ORDER_ID, POSITION_ID);
        final Message frMessage = findByLanguage(messages, "FR");

        assertThat(frMessage.getSubject()).isEqualTo("Traitement interrompu. Intervention requise.");
        assertThat(frMessage.getBody()).contains(ORDER_ID).contains(POSITION_ID);
        assertThat(frMessage.getBody()).contains("Veuillez fournir le/les certificat(s)-mati\u00e8re.");
    }

    @Test
    void getMaterialCertificateRequiredNotificationMessages_itMessage_shouldContainCorrectPlaceholders() {
        final List<Message> messages = notificationMessages.getMaterialCertificateRequiredNotificationMessages(ORDER_ID, POSITION_ID);
        final Message itMessage = findByLanguage(messages, "IT");

        assertThat(itMessage.getSubject()).isEqualTo("Trattamento interrotto. Necessit\u00e0 di intervento.");
        assertThat(itMessage.getBody()).contains(ORDER_ID).contains(POSITION_ID);
        assertThat(itMessage.getBody()).contains("Si prega di fornire il/i certificato/i di materia.");
    }

    @Test
    void getMaterialCertificateRequiredNotificationMessages_enMessage_shouldContainCorrectPlaceholders() {
        final List<Message> messages = notificationMessages.getMaterialCertificateRequiredNotificationMessages(ORDER_ID, POSITION_ID);
        final Message enMessage = findByLanguage(messages, "EN");

        assertThat(enMessage.getSubject()).isEqualTo("Treatment interrupted. Intervention required.");
        assertThat(enMessage.getBody()).contains(ORDER_ID).contains(POSITION_ID);
        assertThat(enMessage.getBody()).contains("Please provide material certificate(s).");
    }

    @Test
    void getComplaintNotificationMessages_shouldReturnMessagesForAllLanguages() {
        final List<Message> messages = notificationMessages.getComplaintNotificationMessages(ORDER_ID, POSITION_ID, REASON);

        assertThat(messages).hasSize(4);
        assertThat(messages).extracting(Message::getLanguageCode)
                .containsExactlyInAnyOrder("DE", "FR", "IT", "EN");
        messages.forEach(message -> {
            assertThat(message.getSubject()).isNotBlank();
            assertThat(message.getBody()).isNotBlank();
            assertThat(message.getBody()).contains(ORDER_ID).contains(POSITION_ID).contains(REASON);
        });
    }

    @Test
    void getComplaintNotificationMessages_deMessage_shouldResolveSubjectAndBody() {
        final List<Message> messages = notificationMessages.getComplaintNotificationMessages(ORDER_ID, POSITION_ID, REASON);
        final Message deMessage = findByLanguage(messages, "DE");

        assertThat(deMessage.getSubject()).isEqualTo("Bearbeitung unterbrochen. Intervention erforderlich.");
        assertThat(deMessage.getBody()).startsWith("<p>Der Auftrag orderId / Position positionNumber");
        assertThat(deMessage.getBody()).contains("\"reason\"");
    }

    @Test
    void getComplaintNotificationMessages_frMessage_shouldResolveSubjectAndBody() {
        final List<Message> messages = notificationMessages.getComplaintNotificationMessages(ORDER_ID, POSITION_ID, REASON);
        final Message frMessage = findByLanguage(messages, "FR");

        assertThat(frMessage.getSubject()).isEqualTo("Traitement interrompu. Intervention requise.");
        assertThat(frMessage.getBody()).startsWith("<p>La demande orderId / position positionNumber");
        assertThat(frMessage.getBody()).contains("\"reason\"");
    }

    @Test
    void getComplaintNotificationMessages_itMessage_shouldResolveSubjectAndBody() {
        final List<Message> messages = notificationMessages.getComplaintNotificationMessages(ORDER_ID, POSITION_ID, REASON);
        final Message itMessage = findByLanguage(messages, "IT");

        assertThat(itMessage.getSubject()).isEqualTo("Trattamento interrotto. Necessit\u00e0 di intervento.");
        assertThat(itMessage.getBody()).startsWith("<p>La richiesta orderId / posizione positionNumber");
        assertThat(itMessage.getBody()).contains("\"reason\"");
    }

    @Test
    void getComplaintNotificationMessages_enMessage_shouldResolveSubjectAndBody() {
        final List<Message> messages = notificationMessages.getComplaintNotificationMessages(ORDER_ID, POSITION_ID, REASON);
        final Message enMessage = findByLanguage(messages, "EN");

        assertThat(enMessage.getSubject()).isEqualTo("Treatment interrupted. Intervention required.");
        assertThat(enMessage.getBody()).startsWith("<p>The request orderId / position positionNumber");
        assertThat(enMessage.getBody()).contains("\"reason\"");
    }

    private static Message findByLanguage(final List<Message> messages, final String languageCode) {
        return messages.stream()
                .filter(m -> languageCode.equals(m.getLanguageCode()))
                .findFirst()
                .orElseThrow(() -> new AssertionError("No message found for language: " + languageCode));
    }
}
