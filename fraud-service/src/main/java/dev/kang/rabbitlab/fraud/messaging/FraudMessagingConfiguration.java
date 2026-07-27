package dev.kang.rabbitlab.fraud.messaging;

import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Declarables;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FraudMessagingConfiguration {

    @Bean
    FraudDecisionPublisher fraudDecisionPublisher(RabbitTemplate rabbitTemplate) {
        return event -> rabbitTemplate.convertAndSend(FraudTopology.BANKING_EVENTS_EXCHANGE, event.eventType(), event);
    }

    @Bean
    Jackson2JsonMessageConverter jackson2JsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    Declarables fraudTopology() {
        var exchange = new TopicExchange(FraudTopology.BANKING_EVENTS_EXCHANGE, true, false);
        var queue = new Queue(FraudTopology.TRANSFER_REQUESTED_QUEUE, true);
        var binding = BindingBuilder.bind(queue).to(exchange).with(FraudTopology.TRANSFER_REQUESTED_ROUTING_KEY);
        return new Declarables(exchange, queue, binding);
    }
}
