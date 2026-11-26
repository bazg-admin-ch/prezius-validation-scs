package ch.admin.bazg.prezius.validation.application.ports.out.messaging;

import ch.admin.bazg.prezius.validation.domain.valueobject.Order;

public interface SendNotificationPort {

    void sendMaterialCertificateRequiredNotification(Order order, String positionNumber);

    void sendComplaintNotification(Order order, String positionNumber, String reason);
}
