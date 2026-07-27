package dev.kang.rabbitlab.transfer.messaging;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TransferMessagingConfiguration {

    @Bean
    TransferRequestedPublisher transferRequestedPublisher(RabbitTemplate rabbitTemplate) {
        return event -> rabbitTemplate.convertAndSend(
                TransferTopology.BANKING_EVENTS_EXCHANGE,
                event.eventType(),
                event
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
}
