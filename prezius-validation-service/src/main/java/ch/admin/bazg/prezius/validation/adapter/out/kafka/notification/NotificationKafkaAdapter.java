package ch.admin.bazg.prezius.validation.adapter.out.kafka.notification;

import ch.admin.bazg.notification.infrastructure.kafka.event.NotificationCreateNotificationCommand;
import ch.admin.bazg.prezius.validation.application.ports.out.messaging.SendNotificationPort;
import ch.admin.bazg.prezius.validation.domain.valueobject.Order;
import ch.admin.bit.jeap.messaging.transactionaloutbox.outbox.TransactionalOutbox;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("!notification-mock")
@RequiredArgsConstructor
@Slf4j
class NotificationKafkaAdapter implements SendNotificationPort {

    private static final String LOG_MESSAGE = "Sent %s: {}.".formatted(NotificationCreateNotificationCommand.TypeRef.DEFAULT_TOPIC);

    private final TransactionalOutbox outbox;
    private final NotificationRestProperties restProperties;
    private final NotificationMessages notificationMessages;
    private final NotificationAttachments notificationAttachments;

    @Override
    public void sendMaterialCertificateRequiredNotification(final Order order, final String positionNumber) {
        final var deepLink = generateOrderDetailsDeeplink(order);
        final var command = NotificationCreateNotificationCommandBuilder.create()
                .order(order)
                .businessPartnerRole(restProperties.businessPartnerRole())
                .applicationId(restProperties.applicationId())
                .notificationLink(deepLink)
                .messages(notificationMessages.getMaterialCertificateRequiredNotificationMessages(order.orderBusinessId(), positionNumber))
                .attachments(notificationAttachments.buildAttachmentsList(deepLink))
                .build();
        outbox.sendMessage(command, NotificationCreateNotificationCommand.TypeRef.DEFAULT_TOPIC);

        log.info(LOG_MESSAGE, order.orderBusinessId());
    }

    @Override
    public void sendComplaintNotification(final Order order, final String positionNumber, final String reason) {
        final var deepLink = generateOrderDetailsDeeplink(order);
        final var command = NotificationCreateNotificationCommandBuilder.create()
                .order(order)
                .businessPartnerRole(restProperties.businessPartnerRole())
                .applicationId(restProperties.applicationId())
                .notificationLink(deepLink)
                .messages(notificationMessages.getComplaintNotificationMessages(order.orderBusinessId(), positionNumber, reason))
                .attachments(notificationAttachments.buildAttachmentsList(deepLink))
                .build();
        outbox.sendMessage(command, NotificationCreateNotificationCommand.TypeRef.DEFAULT_TOPIC);

        log.info(LOG_MESSAGE, order.orderBusinessId());
    }

    private String generateOrderDetailsDeeplink(final Order order) {
        return restProperties.orderApplicationUrl() + "/views/hallmarking-orders/" + order.orderId() + "/details";
    }
}
