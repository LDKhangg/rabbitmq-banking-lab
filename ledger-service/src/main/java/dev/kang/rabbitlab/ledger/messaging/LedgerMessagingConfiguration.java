package dev.kang.rabbitlab.ledger.messaging;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class LedgerMessagingConfiguration {

    @Bean
    LedgerCompletedPublisher ledgerCompletedPublisher(RabbitTemplate rabbitTemplate) {
        return event -> rabbitTemplate.convertAndSend(LedgerTopology.BANKING_EVENTS_EXCHANGE, event.eventType(), event);
    }

    @Bean
    JacksonJsonMessageConverter jacksonJsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }

    @Bean
    Declarables ledgerTopology() {
        TopicExchange bankingEvents = new TopicExchange(
                LedgerTopology.BANKING_EVENTS_EXCHANGE,
                true,
                false);
        TopicExchange bankingDlx = new TopicExchange(
                    LedgerTopology.BANKING_DEAD_LETTER_EXCHANGE,
                true,
                false);
        Queue approvedQueue = QueueBuilder.durable(LedgerTopology.TRANSFER_APPROVED_QUEUE)
                .withArgument("x-dead-letter-exchange",LedgerTopology.BANKING_DEAD_LETTER_EXCHANGE)
                .withArgument("x-dead-letter-routing-key",LedgerTopology.TRANSFER_APPROVED_DEAD_LETTER_ROUTING_KEY)
                .build();
        Queue approvedDlq = QueueBuilder.durable(LedgerTopology.TRANSFER_APPROVED_DEAD_LETTER_QUEUE)
                .build();
        Binding approvedBinding = BindingBuilder
                .bind(approvedQueue)
                .to(bankingEvents)
                .with(LedgerTopology.TRANSFER_APPROVED_ROUTING_KEY);

        Binding deadLetterBinding = BindingBuilder
                .bind(approvedDlq)
                .to(bankingDlx)
                .with(LedgerTopology.TRANSFER_APPROVED_DEAD_LETTER_ROUTING_KEY);

        return new Declarables(
                bankingEvents,
                bankingDlx,
                approvedQueue,
                approvedDlq,
                approvedBinding,
                deadLetterBinding
        );
    }
}
