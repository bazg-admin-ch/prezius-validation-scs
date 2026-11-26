package ch.admin.bazg.prezius.validation.adapter.out.mock.notification;

import ch.admin.bazg.prezius.validation.application.ports.out.messaging.SendNotificationPort;
import ch.admin.bazg.prezius.validation.domain.valueobject.Order;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Profile("notification-mock")
@Service
@NoArgsConstructor
@Slf4j
class NotificationMockAdapter implements SendNotificationPort {

    @Override
    public void sendMaterialCertificateRequiredNotification(final Order order, final String positionNumber) {
        log.info("Sending material certificate required notification to part for position {}", positionNumber);
    }

    @Override
    public void sendComplaintNotification(final Order order, final String positionNumber, final String reason) {
        log.info("Sending complaint notification for position {}", positionNumber);
    }
}
