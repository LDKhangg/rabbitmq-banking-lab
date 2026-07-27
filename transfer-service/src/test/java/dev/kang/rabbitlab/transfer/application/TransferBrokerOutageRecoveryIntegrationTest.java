package dev.kang.rabbitlab.transfer.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.reset;

import dev.kang.rabbitlab.transfer.api.CreateTransferRequest;
import java.math.BigDecimal;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.AmqpConnectException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest(properties = {
        "spring.rabbitmq.listener.simple.auto-startup=false",
        "spring.rabbitmq.listener.direct.auto-startup=false"
})
@Testcontainers
class TransferBrokerOutageRecoveryIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine");

    @DynamicPropertySource
    static void datasourceProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private TransferApplicationService service;

    @Autowired
    private DataSource dataSource;

    @Autowired
    private ApplicationContext applicationContext;

    @MockitoBean
    private RabbitTemplate rabbitTemplate;

    @Test
    void retriesPendingOutboxRowAfterTemporaryBrokerFailure() throws Exception {
        doNothing().when(rabbitTemplate).send(anyString(), anyString(), any(Message.class));

        var response = service.create(new CreateTransferRequest(
                java.util.UUID.fromString("33333333-3333-3333-3333-333333333333"),
                java.util.UUID.fromString("44444444-4444-4444-4444-444444444444"),
                new BigDecimal("125.50"),
                "USD"
        ));

        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
        Integer storedTransfers = jdbcTemplate.queryForObject(
                "select count(*) from transfers where transfer_id = ?",
                Integer.class,
                response.transferId()
        );
        Integer storedOutboxRows = jdbcTemplate.queryForObject(
                "select count(*) from outbox_events where aggregate_id = ? and published_at is null",
                Integer.class,
                response.transferId()
        );

        assertThat(storedTransfers)
                .withFailMessage("Task 11 expects transfer creation to persist the transfer row even when the broker is temporarily unavailable")
                .isEqualTo(1);
        assertThat(storedOutboxRows)
                .withFailMessage("Task 11 expects one unpublished outbox row that can be retried later")
                .isEqualTo(1);

        doThrow(new AmqpConnectException(new RuntimeException("broker down")))
                .when(rabbitTemplate).send(anyString(), anyString(), any(Message.class));

        try {
            invokeDispatcher();
        }
        catch (Exception ex) {
            // Recovery is verified by the row state, not by whether the dispatcher rethrows.
        }

        Integer stillUnpublished = jdbcTemplate.queryForObject(
                "select count(*) from outbox_events where aggregate_id = ? and published_at is null",
                Integer.class,
                response.transferId()
        );
        assertThat(stillUnpublished)
                .withFailMessage("Task 11 expects a broker outage to leave the outbox row pending for later retry")
                .isEqualTo(1);

        reset(rabbitTemplate);
        doNothing().when(rabbitTemplate).send(anyString(), anyString(), any(Message.class));
        invokeDispatcher();

        Integer publishedAfterRecovery = jdbcTemplate.queryForObject(
                "select count(*) from outbox_events where aggregate_id = ? and published_at is not null",
                Integer.class,
                response.transferId()
        );
        assertThat(publishedAfterRecovery)
                .withFailMessage("Task 11 expects the same pending outbox row to be published after the broker recovers")
                .isEqualTo(1);
    }

    private void invokeDispatcher() throws Exception {
        Class<?> dispatcherClass;
        try {
            dispatcherClass = Class.forName("dev.kang.rabbitlab.transfer.messaging.TransferOutboxDispatcher");
        }
        catch (ClassNotFoundException ex) {
            throw new AssertionError("Task 11 expects a TransferOutboxDispatcher class in transfer-service messaging package", ex);
        }

        var beans = applicationContext.getBeansOfType((Class<Object>) dispatcherClass);
        if (beans.isEmpty()) {
            throw new AssertionError("Task 11 expects TransferOutboxDispatcher to be registered as a Spring bean");
        }

        Object dispatcher = beans.values().iterator().next();
        var method = dispatcherClass.getDeclaredMethod("publishPendingEvents");
        method.setAccessible(true);
        try {
            method.invoke(dispatcher);
        }
        catch (java.lang.reflect.InvocationTargetException ex) {
            if (ex.getTargetException() instanceof Exception exception) {
                throw exception;
            }
            throw ex;
        }
    }
}
