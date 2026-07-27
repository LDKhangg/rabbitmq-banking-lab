package dev.kang.rabbitlab.notification.messaging;

import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Declarables;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class NotificationMessagingConfiguration {

    @Bean
    Jackson2JsonMessageConverter jackson2JsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    Declarables notificationTopology() {
        var exchange = new TopicExchange(NotificationTopology.BANKING_EVENTS_EXCHANGE, true, false);
        var queue = new Queue(NotificationTopology.OUTCOME_QUEUE, true);
        var rejectedBinding = BindingBuilder.bind(queue).to(exchange).with(NotificationTopology.TRANSFER_REJECTED_ROUTING_KEY);
        var completedBinding = BindingBuilder.bind(queue).to(exchange).with(NotificationTopology.TRANSFER_COMPLETED_ROUTING_KEY);
        return new Declarables(exchange, queue, rejectedBinding, completedBinding);
    }
}
