package dev.kang.rabbitlab.notification;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Declarables;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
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
        var deadLetterExchange = new DirectExchange(NotificationTopology.BANKING_DEAD_LETTER_EXCHANGE, true, false);
        var queue = QueueBuilder.durable(NotificationTopology.OUTCOME_QUEUE)
                .deadLetterExchange(NotificationTopology.BANKING_DEAD_LETTER_EXCHANGE)
                .deadLetterRoutingKey(NotificationTopology.OUTCOME_DEAD_LETTER_ROUTING_KEY)
                .build();
        var deadLetterQueue = new Queue(NotificationTopology.OUTCOME_DEAD_LETTER_QUEUE, true);
        var rejectedBinding = BindingBuilder.bind(queue).to(exchange).with(NotificationTopology.TRANSFER_REJECTED_ROUTING_KEY);
        var completedBinding = BindingBuilder.bind(queue).to(exchange).with(NotificationTopology.TRANSFER_COMPLETED_ROUTING_KEY);
        var deadLetterBinding = BindingBuilder.bind(deadLetterQueue).to(deadLetterExchange)
                .with(NotificationTopology.OUTCOME_DEAD_LETTER_ROUTING_KEY);
        return new Declarables(exchange, deadLetterExchange, queue, deadLetterQueue, rejectedBinding, completedBinding, deadLetterBinding);
    }
}
