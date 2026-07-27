package dev.kang.rabbitlab.ledger.messaging;

import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Declarables;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class LedgerMessagingConfiguration {

    @Bean
    LedgerCompletedPublisher ledgerCompletedPublisher(RabbitTemplate rabbitTemplate) {
        return event -> rabbitTemplate.convertAndSend(LedgerTopology.BANKING_EVENTS_EXCHANGE, event.eventType(), event);
    }

    @Bean
    Jackson2JsonMessageConverter jackson2JsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    Declarables ledgerTopology() {
        var exchange = new TopicExchange(LedgerTopology.BANKING_EVENTS_EXCHANGE, true, false);
        var queue = new Queue(LedgerTopology.TRANSFER_APPROVED_QUEUE, true);
        var binding = BindingBuilder.bind(queue).to(exchange).with(LedgerTopology.TRANSFER_APPROVED_ROUTING_KEY);
        return new Declarables(exchange, queue, binding);
    }
}
