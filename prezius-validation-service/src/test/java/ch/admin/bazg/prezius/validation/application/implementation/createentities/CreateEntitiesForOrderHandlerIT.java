package ch.admin.bazg.prezius.validation.application.implementation.createentities;

import ch.admin.bazg.prezius.validation.application.ports.in.usecase.CreateEntitiesForOrderUseCase;
import ch.admin.bazg.prezius.validation.application.ports.out.external.GetOrderPort;
import ch.admin.bazg.prezius.validation.common.ITBase;
import ch.admin.bazg.prezius.validation.domain.PositionContext;
import ch.admin.bazg.prezius.validation.domain.domainservice.OrderTypeService;
import ch.admin.bazg.prezius.validation.domain.valueobject.Order;
import ch.admin.bazg.prezius.validation.domain.valueobject.Position;
import jakarta.validation.ConstraintViolationException;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@RequiredArgsConstructor(onConstructor = @__(@Autowired))
@Transactional
class CreateEntitiesForOrderHandlerIT extends ITBase {

    private final CreateEntitiesForOrderHandler handlerUnderTest;

    @MockitoBean
    private GetOrderPort getOrderPort;

    @Test
    void whenInputIsValid_thenCreateNewPositionContextPlusEntities() {
        final var input = new CreateEntitiesForOrderUseCase.Input(
                UUID.randomUUID(), OrderTypeService.SUPPORTED_ORDER_TYPE
        );
        final var order = orderGenerator.generate(o -> o
                .orderId(input.orderId())
                .positions(List.of(
                        positionGenerator.generate(p -> p.certificateUploaded(true).certificateRequiredBySystem(true)),
                        positionGenerator.generate())
                ));
        when(getOrderPort.getById(input.orderId())).thenReturn(order);

        handlerUnderTest.process(input);

        final var foundFirstPositionContext = positionContextRepository.findById(order.positions().getFirst().id());
        assertThat(foundFirstPositionContext).isPresent();
        assertPositionContext(order, order.positions().getFirst(), foundFirstPositionContext.get());
        assertSubEntities(order.positions().getFirst(), foundFirstPositionContext.get());

        final var foundSecondPositionContext = positionContextRepository.findById(order.positions().get(1).id());
        assertThat(foundSecondPositionContext).isPresent();
        assertPositionContext(order, order.positions().get(1), foundSecondPositionContext.get());
        assertSubEntities(order.positions().get(1), foundSecondPositionContext.get());
    }

    private void assertPositionContext(final Order order, final Position position, final PositionContext positionContext) {
        assertThat(positionContext.getPositionId()).isEqualTo(position.id());
        assertThat(positionContext.getOrderId()).isEqualTo(order.orderId());
        assertThat(positionContext.getOrderBusinessId()).isEqualTo(order.orderBusinessId());
        assertThat(positionContext.getControlOffice()).isEqualTo(order.controlOffice());
        assertThat(positionContext.getCreationDate())
                .isBefore(LocalDateTime.now().plusSeconds(1))
                .isAfter(LocalDateTime.now().minusMinutes(1));
        assertThat(positionContext.getFormalExam()).isNotNull();
        assertThat(positionContext.getMaterialExam()).isNotNull();
        assertThat(positionContext.getValidation()).isNotNull();
        assertThat(positionContext.getComplaint()).isNull();
    }

    private void assertSubEntities(final Position position, final PositionContext positionContext) {
        final var firstFormalExam = formalExamRepository.findById(positionContext.getFormalExam().getId()).orElseThrow();
        assertThat(firstFormalExam.getPositionContext().getPositionId()).isEqualTo(positionContext.getPositionId());
        final var firstMaterialExam = materialExamRepository.findById(positionContext.getMaterialExam().getId()).orElseThrow();
        assertThat(firstMaterialExam.getPositionContext().getPositionId()).isEqualTo(positionContext.getPositionId());
        assertThat(firstMaterialExam.isCertificateRequiredBySystem()).isEqualTo(position.certificateRequiredBySystem());
        final var firstValidation = validationRepository.findById(positionContext.getValidation().getId()).orElseThrow();
        assertThat(firstValidation.getPositionContext().getPositionId()).isEqualTo(positionContext.getPositionId());
        assertThat(firstValidation.isCertificateRequired()).isEqualTo(position.certificateRequiredBySystem());
        assertThat(firstValidation.isCertificateUploaded()).isEqualTo(position.certificateUploaded());
    }

    @Test
    void whenPositionContextAlreadyExists_thenCreateOnlyNonExisting() {
        final var existingPositionId = UUID.randomUUID();
        final var input = new CreateEntitiesForOrderUseCase.Input(
                UUID.randomUUID(), OrderTypeService.SUPPORTED_ORDER_TYPE
        );
        final var order = orderGenerator.generate(o -> o
                .orderId(input.orderId())
                .positions(List.of(
                        positionGenerator.generate(p -> p
                                .id(existingPositionId)
                                .certificateUploaded(true)
                                .certificateRequiredBySystem(true)),
                        positionGenerator.generate())
                ));
        when(getOrderPort.getById(input.orderId())).thenReturn(order);
        storageHelper.store(positionContextGenerator.generate(pc -> pc
                .positionId(existingPositionId)
                .orderId(order.orderId())
                .orderBusinessId(order.orderBusinessId())
                .controlOffice(order.controlOffice())
                .validation(validationGenerator.generate())
                .formalExam(formalExamGenerator.generate())
                .materialExam(materialExamGenerator.generate())
        ));

        handlerUnderTest.process(input);

        assertThat(positionContextRepository.count()).isEqualTo(2);
        assertThat(materialExamRepository.count()).isEqualTo(2);
        assertThat(formalExamRepository.count()).isEqualTo(2);
        assertThat(validationRepository.count()).isEqualTo(2);
        final var foundFirstPositionContext = positionContextRepository.findById(order.positions().getFirst().id());
        assertThat(foundFirstPositionContext).isPresent();
        assertPositionContext(order, order.positions().getFirst(), foundFirstPositionContext.get());
        assertSubEntities(order.positions().getFirst(), foundFirstPositionContext.get());
        final var foundSecondPositionContext = positionContextRepository.findById(order.positions().get(1).id());
        assertThat(foundSecondPositionContext).isPresent();
        assertPositionContext(order, order.positions().get(1), foundSecondPositionContext.get());
        assertSubEntities(order.positions().get(1), foundSecondPositionContext.get());
    }

    @Test
    void whenTypeIsNotHallmarking_thenDoNothing() {
        final var input = new CreateEntitiesForOrderUseCase.Input(
                UUID.randomUUID(), "other"
        );

        handlerUnderTest.process(input);

        assertThat(positionContextRepository.count()).isZero();
    }

    @Test
    void whenOrderIdIsNull_thenThrowException() {
        final var input = new CreateEntitiesForOrderUseCase.Input(
                null, OrderTypeService.SUPPORTED_ORDER_TYPE
        );

        assertThrows(ConstraintViolationException.class, () -> handlerUnderTest.process(input));
    }

    @Test
    void whenOrderTypeIsNull_thenThrowException() {
        final var input = new CreateEntitiesForOrderUseCase.Input(
                UUID.randomUUID(), null
        );

        assertThrows(ConstraintViolationException.class, () -> handlerUnderTest.process(input));
    }

    @Test
    void whenInputIsNull_thenThrowException() {
        assertThrows(ConstraintViolationException.class, () -> handlerUnderTest.process(null));
    }
}