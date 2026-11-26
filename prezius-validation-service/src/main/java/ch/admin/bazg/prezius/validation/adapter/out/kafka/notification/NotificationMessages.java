package ch.admin.bazg.prezius.validation.adapter.out.kafka.notification;

import ch.admin.bazg.notification.infrastructure.kafka.event.Message;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;
import java.util.Map;

@Component
@RequiredArgsConstructor
class NotificationMessages {

    static final Map<String, Locale> SUPPORTED_LANGUAGES = Map.of(
            "DE", Locale.GERMAN,
            "FR", Locale.FRENCH,
            "IT", Locale.ITALIAN,
            "EN", Locale.ENGLISH
    );

    private final MessageSource messageSource;

    List<Message> getMaterialCertificateRequiredNotificationMessages(final String orderId, final String positionNumber) {
        return SUPPORTED_LANGUAGES.entrySet().stream()
                .map(entry -> {
                    final String reason = messageSource.getMessage(
                            "notification.material-certificate-required.reason", null, entry.getValue());
                    return buildOrderBlockedMessage(entry.getKey(), entry.getValue(), orderId, positionNumber, reason);
                })
                .toList();
    }

    List<Message> getComplaintNotificationMessages(final String orderId, final String positionNumber, final String reason) {
        return SUPPORTED_LANGUAGES.entrySet().stream()
                .map(entry -> buildOrderBlockedMessage(entry.getKey(), entry.getValue(), orderId, positionNumber, reason))
                .toList();
    }

    private Message buildOrderBlockedMessage(final String languageCode, final Locale locale,
                                             final String orderId, final String positionNumber, final String reason) {
        return Message.newBuilder()
                .setLanguageCode(languageCode)
                .setSubject(messageSource.getMessage("notification.order-blocked.subject", null, locale))
                .setBody(messageSource.getMessage("notification.order-blocked.body",
                        new Object[]{orderId, positionNumber, reason}, locale))
                .build();
    }
}
