package dev.kang.rabbitlab.fraud.messaging;

import dev.kang.rabbitlab.contracts.BankingEventTypes;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.rabbit.retry.MessageRecoverer;
import org.springframework.amqp.rabbit.support.ListenerExecutionFailedException;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FraudMessagingConfiguration {

  @Bean
  FraudDecisionPublisher fraudDecisionPublisher(RabbitTemplate rabbitTemplate) {
    return event -> rabbitTemplate.convertAndSend(FraudTopology.BANKING_EVENTS_EXCHANGE, event.eventType(), event);
  }

  @Bean
  JacksonJsonMessageConverter jacksonJsonMessageConverter() {
    return new JacksonJsonMessageConverter();
  }

  @Bean
  MessageRecoverer messageRecoverer() {
    return (message, cause) -> {
      throw new ListenerExecutionFailedException(
              "Retry Policy Exhausted",
              new AmqpRejectAndDontRequeueException("Retry Policy Exhausted", true, cause),
              message
      );
    };
  }

  @Bean
  Declarables fraudTopology() {
    TopicExchange bankingEvents = new TopicExchange(FraudTopology.BANKING_EVENTS_EXCHANGE, true, false);
    TopicExchange bankingDlx = new TopicExchange(FraudTopology.BANKING_DEAD_LETTER_EXCHANGE, true, false);

    Queue fraudQueue = QueueBuilder.durable(FraudTopology.TRANSFER_REQUESTED_QUEUE)
            .withArgument("x-dead-letter-exchange", FraudTopology.BANKING_DEAD_LETTER_EXCHANGE)
            .withArgument("x-dead-letter-routing-key", FraudTopology.TRANSFER_REQUESTED_DEAD_LETTER_ROUTING_KEY)
            .build();

    Queue fraudDlq = QueueBuilder.durable(FraudTopology.TRANSFER_REQUESTED_DEAD_LETTER_QUEUE).build();

    Binding requestedBinding = BindingBuilder.bind(fraudQueue)
            .to(bankingEvents)
            .with(BankingEventTypes.TRANSFER_REQUESTED);

    Binding deadLetterBinding = BindingBuilder.bind(fraudDlq)
            .to(bankingDlx)
            .with(FraudTopology.TRANSFER_REQUESTED_DEAD_LETTER_ROUTING_KEY);

    return new Declarables(
            bankingEvents,
            bankingDlx,
            fraudQueue,
            fraudDlq,
            requestedBinding,
            deadLetterBinding
    );
  }
}
