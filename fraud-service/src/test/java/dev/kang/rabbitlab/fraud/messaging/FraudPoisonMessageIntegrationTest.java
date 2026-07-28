package dev.kang.rabbitlab.fraud.messaging;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

import dev.kang.rabbitlab.contracts.BankingEventTypes;
import dev.kang.rabbitlab.contracts.EventEnvelope;
import dev.kang.rabbitlab.contracts.TransferRequestedPayload;
import dev.kang.rabbitlab.fraud.application.FraudAssessmentService;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Properties;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.containers.RabbitMQContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest
@Testcontainers
class FraudPoisonMessageIntegrationTest {

    @Container
    static RabbitMQContainer rabbit = new RabbitMQContainer("rabbitmq:3.13-management");

    @DynamicPropertySource
    static void rabbitProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.rabbitmq.host", rabbit::getHost);
        registry.add("spring.rabbitmq.port", rabbit::getAmqpPort);
        registry.add("spring.rabbitmq.username", rabbit::getAdminUsername);
        registry.add("spring.rabbitmq.password", rabbit::getAdminPassword);
    }

    @MockitoBean
    private FraudAssessmentService fraudAssessmentService;

    @org.springframework.beans.factory.annotation.Autowired
    private RabbitTemplate rabbitTemplate;

    @org.springframework.beans.factory.annotation.Autowired
    private RabbitAdmin rabbitAdmin;

    @Test
    void routesPoisonMessageToDeadLetterQueueAfterBoundedRetries() throws Exception {
        doThrow(new RuntimeException("always fail")).when(fraudAssessmentService).assess(any());

        rabbitTemplate.convertAndSend(
                FraudTopology.BANKING_EVENTS_EXCHANGE,
                FraudTopology.TRANSFER_REQUESTED_ROUTING_KEY,
                requestEvent()
        );

        long deadline = System.currentTimeMillis() + 15_000;
        while (System.currentTimeMillis() < deadline && queueDepth(FraudTopology.TRANSFER_REQUESTED_DEAD_LETTER_QUEUE) < 1) {
            Thread.sleep(250L);
        }

        verify(fraudAssessmentService, atLeast(2)).assess(any());
        assertThat(queueDepth(FraudTopology.TRANSFER_REQUESTED_QUEUE)).isZero();
        assertThat(queueDepth(FraudTopology.TRANSFER_REQUESTED_DEAD_LETTER_QUEUE)).isEqualTo(1);
    }

    private int queueDepth(String queueName) {
        Properties properties = rabbitAdmin.getQueueProperties(queueName);
        if (properties == null) {
            return 0;
        }
        Object count = properties.get(RabbitAdmin.QUEUE_MESSAGE_COUNT);
        return count instanceof Integer integer ? integer : 0;
    }

    private EventEnvelope<TransferRequestedPayload> requestEvent() {
        UUID transferId = UUID.fromString("11111111-1111-1111-1111-111111111111");
        return new EventEnvelope<>(
                UUID.fromString("22222222-2222-2222-2222-222222222222"),
                transferId,
                Instant.parse("2026-07-26T00:00:00Z"),
                BankingEventTypes.TRANSFER_REQUESTED,
                1,
                new TransferRequestedPayload(
                        transferId,
                        UUID.fromString("33333333-3333-3333-3333-333333333333"),
                        UUID.fromString("44444444-4444-4444-4444-444444444444"),
                        new BigDecimal("125.50"),
                        "USD"
                )
        );
    }
}
