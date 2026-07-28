package dev.kang.rabbitlab.notification.messaging;

import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Declarables;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class NotificationMessagingConfiguration {

    @Bean
    JacksonJsonMessageConverter jacksonJsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }

    @Bean
    Declarables notificationTopology() {
        var exchange = new TopicExchange(NotificationTopology.BANKING_EVENTS_EXCHANGE, true, false);
        var dlx = new TopicExchange(NotificationTopology.BANKING_DEAD_LETTER_EXCHANGE, true, false);
        var queue = QueueBuilder.durable(NotificationTopology.OUTCOME_QUEUE)
                .withArgument("x-dead-letter-exchange", NotificationTopology.BANKING_DEAD_LETTER_EXCHANGE)
                .withArgument("x-dead-letter-routing-key", NotificationTopology.OUTCOME_DEAD_LETTER_ROUTING_KEY)
                .build();
        var deadLetterQueue = QueueBuilder.durable(NotificationTopology.OUTCOME_DEAD_LETTER_QUEUE).build();
        var rejectedBinding = BindingBuilder.bind(queue).to(exchange).with(NotificationTopology.TRANSFER_REJECTED_ROUTING_KEY);
        var completedBinding = BindingBuilder.bind(queue).to(exchange).with(NotificationTopology.TRANSFER_COMPLETED_ROUTING_KEY);
        var deadLetterBinding = BindingBuilder.bind(deadLetterQueue).to(dlx).with(NotificationTopology.OUTCOME_DEAD_LETTER_ROUTING_KEY);
        return new Declarables(exchange, dlx, queue, deadLetterQueue, rejectedBinding, completedBinding, deadLetterBinding);
    }
}
