package ch.admin.bazg.prezius.validation.adapter.in.kafka;

import ch.admin.bazg.prezius.event.v1.PreziusOrderMaterialReceivedEvent;
import ch.admin.bazg.prezius.validation.application.ports.in.usecase.CreateEntitiesForOrderUseCase;
import ch.admin.bit.jeap.messaging.idempotence.messagehandler.IdempotentMessageHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
class PreziusOrderMaterialReceivedAdapter {

    private final CreateEntitiesForOrderUseCase createEntitiesForOrderUseCase;
    private final OrderMaterialReceivedEventMapper orderMaterialReceivedEventMapper;

    @Transactional
    @IdempotentMessageHandler
    public void process(final PreziusOrderMaterialReceivedEvent event) {
        final CreateEntitiesForOrderUseCase.Input input = orderMaterialReceivedEventMapper.toInput(event);
        createEntitiesForOrderUseCase.process(input);
    }
}