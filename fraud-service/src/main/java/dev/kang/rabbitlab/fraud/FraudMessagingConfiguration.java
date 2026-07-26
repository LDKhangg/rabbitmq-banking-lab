package dev.kang.rabbitlab.fraud;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Declarables;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FraudMessagingConfiguration {

    @Bean
    FraudDecisionPublisher fraudDecisionPublisher(RabbitTemplate rabbitTemplate) {
        return event -> rabbitTemplate.convertAndSend("banking.events", event.eventType(), event);
    }

    @Bean
    Jackson2JsonMessageConverter jackson2JsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    Declarables fraudTopology() {
        var exchange = new TopicExchange(FraudTopology.BANKING_EVENTS_EXCHANGE, true, false);
        var deadLetterExchange = new DirectExchange(FraudTopology.BANKING_DEAD_LETTER_EXCHANGE, true, false);
        var queue = QueueBuilder.durable(FraudTopology.TRANSFER_REQUESTED_QUEUE)
                .deadLetterExchange(FraudTopology.BANKING_DEAD_LETTER_EXCHANGE)
                .deadLetterRoutingKey(FraudTopology.TRANSFER_REQUESTED_DEAD_LETTER_ROUTING_KEY)
                .build();
        var deadLetterQueue = new Queue(FraudTopology.TRANSFER_REQUESTED_DEAD_LETTER_QUEUE, true);
        var binding = BindingBuilder.bind(queue).to(exchange).with(FraudTopology.TRANSFER_REQUESTED_ROUTING_KEY);
        var deadLetterBinding = BindingBuilder.bind(deadLetterQueue).to(deadLetterExchange)
                .with(FraudTopology.TRANSFER_REQUESTED_DEAD_LETTER_ROUTING_KEY);
        return new Declarables(exchange, deadLetterExchange, queue, deadLetterQueue, binding, deadLetterBinding);
    }
}
