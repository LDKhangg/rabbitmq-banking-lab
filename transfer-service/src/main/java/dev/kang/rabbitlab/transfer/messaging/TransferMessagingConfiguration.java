package dev.kang.rabbitlab.transfer.messaging;

import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Declarables;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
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
    Jackson2JsonMessageConverter jackson2JsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    Declarables transferTopology() {
        var exchange = new TopicExchange(TransferTopology.BANKING_EVENTS_EXCHANGE, true, false);
        var queue = new Queue(TransferTopology.TRANSFER_STATUS_QUEUE, true);
        var approvedBinding = BindingBuilder.bind(queue).to(exchange).with(TransferTopology.TRANSFER_APPROVED_ROUTING_KEY);
        var rejectedBinding = BindingBuilder.bind(queue).to(exchange).with(TransferTopology.TRANSFER_REJECTED_ROUTING_KEY);
        var completedBinding = BindingBuilder.bind(queue).to(exchange).with(TransferTopology.TRANSFER_COMPLETED_ROUTING_KEY);
        return new Declarables(exchange, queue, approvedBinding, rejectedBinding, completedBinding);
    }
}
