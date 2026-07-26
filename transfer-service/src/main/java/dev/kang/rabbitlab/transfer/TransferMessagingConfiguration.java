package dev.kang.rabbitlab.transfer;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Declarables;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.MessageBuilder;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;

@Configuration
public class TransferMessagingConfiguration {

    @Bean
    ObjectMapper objectMapper() {
        return JsonMapper.builder().findAndAddModules().build();
    }

    @Bean
    TransferRequestedPublisher transferRequestedPublisher(OutboxEventRepository outboxEventRepository, ObjectMapper objectMapper) {
        return event -> outboxEventRepository.save(
                event.correlationId(),
                TransferTopology.BANKING_EVENTS_EXCHANGE,
                event.eventType(),
                toJson(objectMapper, event)
        );
    }

    @Bean
    Jackson2JsonMessageConverter jackson2JsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    Declarables transferTopology() {
        var exchange = new TopicExchange(TransferTopology.BANKING_EVENTS_EXCHANGE, true, false);
        var deadLetterExchange = new DirectExchange(TransferTopology.BANKING_DEAD_LETTER_EXCHANGE, true, false);
        var queue = QueueBuilder.durable(TransferTopology.TRANSFER_STATUS_QUEUE)
                .deadLetterExchange(TransferTopology.BANKING_DEAD_LETTER_EXCHANGE)
                .deadLetterRoutingKey(TransferTopology.TRANSFER_STATUS_DEAD_LETTER_ROUTING_KEY)
                .build();
        var deadLetterQueue = new Queue(TransferTopology.TRANSFER_STATUS_DEAD_LETTER_QUEUE, true);
        var approvedBinding = BindingBuilder.bind(queue).to(exchange).with(TransferTopology.TRANSFER_APPROVED_ROUTING_KEY);
        var rejectedBinding = BindingBuilder.bind(queue).to(exchange).with(TransferTopology.TRANSFER_REJECTED_ROUTING_KEY);
        var completedBinding = BindingBuilder.bind(queue).to(exchange).with(TransferTopology.TRANSFER_COMPLETED_ROUTING_KEY);
        var deadLetterBinding = BindingBuilder.bind(deadLetterQueue).to(deadLetterExchange)
                .with(TransferTopology.TRANSFER_STATUS_DEAD_LETTER_ROUTING_KEY);
        return new Declarables(exchange, deadLetterExchange, queue, deadLetterQueue, approvedBinding, rejectedBinding, completedBinding, deadLetterBinding);
    }

    @Bean
    @ConditionalOnProperty(name = "transfer.outbox.dispatcher.enabled", havingValue = "true", matchIfMissing = true)
    TransferOutboxDispatcher transferOutboxDispatcher(
            OutboxEventRepository outboxEventRepository,
            RabbitTemplate rabbitTemplate
    ) {
        return new TransferOutboxDispatcher(outboxEventRepository, rabbitTemplate);
    }

    private static String toJson(ObjectMapper objectMapper, Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        }
        catch (JsonProcessingException exception) {
            throw new IllegalStateException("Failed to serialize outbox event", exception);
        }
    }

    static final class TransferOutboxDispatcher {

        private final OutboxEventRepository outboxEventRepository;
        private final RabbitTemplate rabbitTemplate;

        TransferOutboxDispatcher(OutboxEventRepository outboxEventRepository, RabbitTemplate rabbitTemplate) {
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
}
