package dev.kang.rabbitlab.transfer.messaging;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.reset;

import dev.kang.rabbitlab.transfer.api.CreateTransferRequest;
import dev.kang.rabbitlab.transfer.application.TransferApplicationService;
import java.math.BigDecimal;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;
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
class TransferOutboxPublisherReliabilityTest {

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
    void marksOutboxRowPublishedAfterSuccessfulDispatch() throws Exception {
        doNothing().when(rabbitTemplate).send(anyString(), anyString(), any(Message.class));

        var response = service.create(request("125.50"));
        invokeDispatcher();

        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
        Integer publishedRows = jdbcTemplate.queryForObject(
                "select count(*) from outbox_events where aggregate_id = ? and published_at is not null",
                Integer.class,
                response.transferId()
        );

        assertThat(publishedRows)
                .withFailMessage("Expected the dispatcher to mark the outbox row published only after a successful send")
                .isEqualTo(1);
    }

    @Test
    void keepsOutboxRowUnpublishedWhenDispatchFails() throws Exception {
        doNothing().when(rabbitTemplate).send(anyString(), anyString(), any(Message.class));
        var response = service.create(request("250.00"));

        reset(rabbitTemplate);
        doThrow(new RuntimeException("broker still unavailable"))
                .when(rabbitTemplate).send(anyString(), anyString(), any(Message.class));

        try {
            invokeDispatcher();
        }
        catch (RuntimeException ex) {
            // A failed send may bubble up; the assertion below is the real contract.
        }

        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
        Integer unpublishedRows = jdbcTemplate.queryForObject(
                "select count(*) from outbox_events where aggregate_id = ? and published_at is null",
                Integer.class,
                response.transferId()
        );

        assertThat(unpublishedRows)
                .withFailMessage("Expected failed dispatch to leave the outbox row unpublished")
                .isEqualTo(1);
    }

    private void invokeDispatcher() throws Exception {
        Class<?> dispatcherClass;
        try {
            dispatcherClass = Class.forName("dev.kang.rabbitlab.transfer.messaging.TransferOutboxDispatcher");
        }
        catch (ClassNotFoundException ex) {
            throw new AssertionError("Task 10 expects a TransferOutboxDispatcher class in transfer-service messaging package", ex);
        }

        var beans = applicationContext.getBeansOfType((Class<Object>) dispatcherClass);
        if (beans.isEmpty()) {
            throw new AssertionError("Task 10 expects TransferOutboxDispatcher to be registered as a Spring bean");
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

    private CreateTransferRequest request(String amount) {
        return new CreateTransferRequest(
                java.util.UUID.fromString("33333333-3333-3333-3333-333333333333"),
                java.util.UUID.fromString("44444444-4444-4444-4444-444444444444"),
                new BigDecimal(amount),
                "USD"
        );
    }
}
