package ch.admin.bazg.prezius.validation.adapter.out.kafka.notification;

import ch.admin.bazg.notification.infrastructure.kafka.event.Attachment;
import ch.admin.bazg.notification.infrastructure.kafka.event.Attachments;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;

@Component
@RequiredArgsConstructor
class NotificationAttachments {

    private final MessageSource messageSource;

    List<Attachments> buildAttachmentsList(final String deepLink) {
        return List.of(Attachments.newBuilder()
                .setAttachment(
                        NotificationMessages.SUPPORTED_LANGUAGES.entrySet().stream()
                                .map(entry -> buildAttachment(entry.getKey(), entry.getValue(), deepLink))
                                .toList()
                )
                .build());
    }

    private Attachment buildAttachment(final String languageCode, final Locale locale, final String deepLink) {
        return Attachment.newBuilder()
                .setLanguageCode(languageCode)
                .setTitle(messageSource.getMessage("notification.attachment.default-title", null, locale))
                .setLink(deepLink)
                .build();
    }
}
