package ch.admin.bazg.prezius.validation.adapter.out.kafka.notification;

import ch.admin.bazg.notification.infrastructure.kafka.event.Attachment;
import ch.admin.bazg.notification.infrastructure.kafka.event.Attachments;
import ch.admin.bazg.notification.infrastructure.kafka.event.Message;
import ch.admin.bazg.prezius.validation.domain.valueobject.Order;
import ch.admin.bazg.prezius.validation.domain.valueobject.OrderGenerator;
import ch.admin.bit.jeap.messaging.avro.AvroMessageBuilderException;
import ch.admin.bit.jeap.messaging.avro.security.AvroClassSecurity;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.context.support.ResourceBundleMessageSource;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class NotificationCreateNotificationCommandBuilderTest {

    @BeforeAll
    static void installAvroClassWhitelist() {
        AvroClassSecurity.installDefaultIfMissing();
    }

    private final OrderGenerator orderGenerator = new OrderGenerator();

    private static final String BUSINESS_ID = "businessId";
    private static final String POSITION_NUMBER = "7";

    private static NotificationMessages notificationMessages;
    private static NotificationAttachments notificationAttachments;

    @BeforeEach
    void setUp() {
        final var messageSource = new ResourceBundleMessageSource();
        messageSource.setBasename("messages");
        messageSource.setDefaultEncoding("UTF-8");
        notificationMessages = new NotificationMessages(messageSource);
        notificationAttachments = new NotificationAttachments(messageSource);
    }

    @Test
    void build_whenValidOrder_thenSetParameters() {
        final Order order = orderGenerator.generate();
        final Integer applicationId = 1;
        final String businessPartnerRole = "businessPartnerRole";
        final String notificationLink = "notificationLink";
        final List<Message> messages = notificationMessages.getMaterialCertificateRequiredNotificationMessages(BUSINESS_ID, POSITION_NUMBER);
        final List<Attachments> attachments = notificationAttachments.buildAttachmentsList(notificationLink);

        final var command = NotificationCreateNotificationCommandBuilder.create()
                .order(order)
                .applicationId(applicationId)
                .businessPartnerRole(businessPartnerRole)
                .notificationLink(notificationLink)
                .messages(messages)
                .attachments(attachments)
                .build();

        assertThat(command.getIdentity().getIdempotenceId()).isNotBlank();

        // payload
        assertThat(command.getPayload()).isNotNull();
        final var payload = command.getPayload();
        assertThat(payload.getApplicationID()).isEqualTo(applicationId);
        assertThat(payload.getNotificationTypeUUID()).isNotBlank();
        assertThat(payload.getValidTo()).isEqualTo(LocalDate.now().plusYears(1).format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        assertThat(payload.getValidFrom()).isEqualTo(LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));

        // attachments
        assertThat(payload.getAttachments()).hasSize(1);
        assertThat(payload.getAttachments().getFirst().getAttachment()).hasSize(4)
                .extracting(Attachment::getLanguageCode).containsExactlyInAnyOrder("DE", "FR", "IT", "EN");
        payload.getAttachments().getFirst().getAttachment().forEach(attachment -> {
            assertThat(attachment.getTitle()).isNotBlank();
            assertThat(attachment.getLink()).isEqualTo(notificationLink);
        });

        // messages
        assertThat(payload.getMessages()).isEqualTo(messages);

        // target
        assertThat(payload.getTarget()).isNotNull();
        assertThat(payload.getTarget().getBusinessPartnerForeignIDs()).hasSize(1).isEqualTo(List.of(order.businessPartnerId()));
        assertThat(payload.getTarget().getProfileGroupForeignIDs()).hasSize(1).isEqualTo(List.of(businessPartnerRole));
    }

    @Test
    void build_whenOrderIntermediaryBusinessPartner_thenUseIntermediaryBusinessPartner() {
        final String intermediaryBusinessPartnerId = "intermediaryBusinessPartnerId";
        final Order order = orderGenerator.generate(o -> o.intermediaryBusinessPartnerId(intermediaryBusinessPartnerId));
        final Integer applicationId = 1;
        final String businessPartnerRole = "businessPartnerRole";
        final String notificationLink = "notificationLink";
        final List<Message> messages = notificationMessages.getMaterialCertificateRequiredNotificationMessages(BUSINESS_ID, POSITION_NUMBER);
        final List<Attachments> attachments = notificationAttachments.buildAttachmentsList(notificationLink);

        final var command = NotificationCreateNotificationCommandBuilder.create()
                .order(order)
                .applicationId(applicationId)
                .businessPartnerRole(businessPartnerRole)
                .notificationLink(notificationLink)
                .messages(messages)
                .attachments(attachments)
                .build();

        assertThat(command.getPayload()).isNotNull();
        assertThat(command.getPayload().getTarget().getBusinessPartnerForeignIDs()).isEqualTo(List.of(intermediaryBusinessPartnerId));
    }

    @Test
    void build_whenHallmarking_thenGenerateHallmarkingDeeplink() {
        final String intermediaryBusinessPartnerId = "intermediaryBusinessPartnerId";
        final Order order = orderGenerator.generate(o -> o.intermediaryBusinessPartnerId(intermediaryBusinessPartnerId));
        final Integer applicationId = 1;
        final String businessPartnerRole = "businessPartnerRole";
        final String notificationLink = "notificationLink";
        final List<Message> messages = notificationMessages.getMaterialCertificateRequiredNotificationMessages(BUSINESS_ID, POSITION_NUMBER);
        final List<Attachments> attachments = notificationAttachments.buildAttachmentsList(notificationLink);

        final var command = NotificationCreateNotificationCommandBuilder.create()
                .order(order)
                .applicationId(applicationId)
                .businessPartnerRole(businessPartnerRole)
                .notificationLink(notificationLink)
                .messages(messages)
                .attachments(attachments)
                .build();

        assertThat(command.getPayload()).isNotNull();
        assertThat(command.getPayload().getAttachments()).hasSize(1);
        assertThat(command.getPayload().getAttachments().getFirst().getAttachment()).hasSize(4);
        command.getPayload().getAttachments().getFirst().getAttachment().forEach(
                attachment -> {
                    assertThat(attachment.getTitle()).isNotBlank();
                    assertThat(attachment.getLink()).isEqualTo(notificationLink);
                }
        );
    }

    @Test
    void build_whenAnalysis_thenGenerateAnalysisDeeplink() {
        final String intermediaryBusinessPartnerId = "intermediaryBusinessPartnerId";
        final Order order = orderGenerator.generate(o -> o.intermediaryBusinessPartnerId(intermediaryBusinessPartnerId));
        final Integer applicationId = 1;
        final String businessPartnerRole = "businessPartnerRole";
        final String notificationLink = "notificationLink";
        final List<Message> messages = notificationMessages.getMaterialCertificateRequiredNotificationMessages(BUSINESS_ID, POSITION_NUMBER);
        final List<Attachments> attachments = notificationAttachments.buildAttachmentsList(notificationLink);

        final var command = NotificationCreateNotificationCommandBuilder.create()
                .order(order)
                .applicationId(applicationId)
                .businessPartnerRole(businessPartnerRole)
                .notificationLink(notificationLink)
                .messages(messages)
                .attachments(attachments)
                .build();

        assertThat(command.getPayload()).isNotNull();
        assertThat(command.getPayload().getAttachments()).hasSize(1);
        assertThat(command.getPayload().getAttachments().getFirst().getAttachment()).hasSize(4);
        command.getPayload().getAttachments().getFirst().getAttachment().forEach(
                attachment -> {
                    assertThat(attachment.getTitle()).isNotBlank();
                    assertThat(attachment.getLink()).isEqualTo(notificationLink);
                }
        );
    }

    @ParameterizedTest
    @MethodSource("provideInvalidInput")
    void build_whenInvalidInput_thenThrowException(final Order order, final Integer applicationId, final String businessPartnerRole,
                                                   final String notificationLink, final List<Message> messages, final List<Attachments> attachments) {
        assertThrows(AvroMessageBuilderException.class, () -> NotificationCreateNotificationCommandBuilder.create()
                .order(order)
                .applicationId(applicationId)
                .businessPartnerRole(businessPartnerRole)
                .notificationLink(notificationLink)
                .messages(messages)
                .attachments(attachments)
                .build());

    }

    private static Stream<Arguments> provideInvalidInput() {
        final var orderGenerator = new OrderGenerator();
        final var messageSource = new ResourceBundleMessageSource();
        messageSource.setBasename("messages");
        messageSource.setDefaultEncoding("UTF-8");
        final var msgs = new NotificationMessages(messageSource);
        final var atts = new NotificationAttachments(messageSource);
        final var validMessages = msgs.getMaterialCertificateRequiredNotificationMessages(BUSINESS_ID, POSITION_NUMBER);
        final var validAttachments = atts.buildAttachmentsList("link");
        return Stream.of(
                Arguments.of(null, 1, "businessPartnerRole", "notificationLink", validMessages, validAttachments),
                Arguments.of(orderGenerator.generate(), null, "businessPartnerRole", "notificationLink", validMessages, validAttachments),
                Arguments.of(orderGenerator.generate(), 1, null, "notificationLink", validMessages, validAttachments),
                Arguments.of(orderGenerator.generate(), 1, " ", "notificationLink", validMessages, validAttachments),
                Arguments.of(orderGenerator.generate(), 1, "businessPartnerRole", null, validMessages, validAttachments),
                Arguments.of(orderGenerator.generate(), 1, "businessPartnerRole", " ", validMessages, validAttachments),
                Arguments.of(orderGenerator.generate(), 1, "businessPartnerRole", "notificationLink", validMessages.subList(0, 3), validAttachments),
                Arguments.of(orderGenerator.generate(), 1, "businessPartnerRole", "notificationLink", null, validAttachments),
                Arguments.of(orderGenerator.generate(), 1, "businessPartnerRole", "notificationLink", validMessages, null),
                Arguments.of(orderGenerator.generate(), 1, "businessPartnerRole", "notificationLink", validMessages, List.of())
        );
    }
}
