package dev.kang.rabbitlab.transfer.messaging;

import dev.kang.rabbitlab.transfer.infra.OutboxEventRepository;
import java.nio.charset.StandardCharsets;
import org.springframework.amqp.core.MessageBuilder;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Scheduled;

public class TransferOutboxDispatcher {

    private final OutboxEventRepository outboxEventRepository;
    private final RabbitTemplate rabbitTemplate;

    public TransferOutboxDispatcher(OutboxEventRepository outboxEventRepository, RabbitTemplate rabbitTemplate) {
        this.outboxEventRepository = outboxEventRepository;
        this.rabbitTemplate = rabbitTemplate;
    }

    @Scheduled(fixedDelayString = "${transfer.outbox.dispatcher.fixed-delay-ms:1000}")
    public void publishPendingEvents() {
        for (var event : outboxEventRepository.lockUnpublished(20)) {
            rabbitTemplate.send(
                    event.exchangeName(),
                    event.routingKey(),
                    MessageBuilder.withBody(event.payloadJson().getBytes(StandardCharsets.UTF_8))
                            .setContentType(MessageProperties.CONTENT_TYPE_JSON)
                            .build()
            );
            outboxEventRepository.markPublished(event.outboxId());
        }
    }
}
