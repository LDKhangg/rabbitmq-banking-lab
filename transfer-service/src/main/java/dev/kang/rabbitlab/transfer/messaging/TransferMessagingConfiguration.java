package dev.kang.rabbitlab.transfer.messaging;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import dev.kang.rabbitlab.transfer.infra.OutboxEventRepository;
import java.nio.charset.StandardCharsets;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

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
    JacksonJsonMessageConverter jacksonJsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }

    @Bean
    Declarables transferTopology() {
        var exchange = new TopicExchange(
                TransferTopology.BANKING_EVENTS_EXCHANGE,
                true,
                false
        );

        var dlx = new TopicExchange(
                TransferTopology.BANKING_DEAD_LETTER_EXCHANGE,
                true,
                false
        );

        var queue = QueueBuilder
                .durable(TransferTopology.TRANSFER_STATUS_QUEUE)
                .withArgument(
                        "x-dead-letter-exchange",
                        TransferTopology.BANKING_DEAD_LETTER_EXCHANGE
                )
                .withArgument(
                        "x-dead-letter-routing-key",
                        TransferTopology.TRANSFER_STATUS_DEAD_LETTER_ROUTING_KEY
                )
                .build();

        var deadLetterQueue = QueueBuilder
                .durable(TransferTopology.TRANSFER_STATUS_DEAD_LETTER_QUEUE)
                .build();

        var approvedBinding = BindingBuilder
                .bind(queue)
                .to(exchange)
                .with(TransferTopology.TRANSFER_APPROVED_ROUTING_KEY);

        var rejectedBinding = BindingBuilder
                .bind(queue)
                .to(exchange)
                .with(TransferTopology.TRANSFER_REJECTED_ROUTING_KEY);

        var completedBinding = BindingBuilder
                .bind(queue)
                .to(exchange)
                .with(TransferTopology.TRANSFER_COMPLETED_ROUTING_KEY);

        var deadLetterBinding = BindingBuilder
                .bind(deadLetterQueue)
                .to(dlx)
                .with(TransferTopology.TRANSFER_STATUS_DEAD_LETTER_ROUTING_KEY);

        return new Declarables(
                exchange,
                dlx,
                queue,
                deadLetterQueue,
                approvedBinding,
                rejectedBinding,
                completedBinding,
                deadLetterBinding
        );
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
}
