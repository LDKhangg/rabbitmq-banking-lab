package dev.kang.rabbitlab.transfer;

import static org.assertj.core.api.Assertions.assertThat;

import com.rabbitmq.client.Channel;
import dev.kang.rabbitlab.contracts.BankingEventTypes;
import dev.kang.rabbitlab.contracts.EventEnvelope;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.jdbc.core.JdbcTemplate;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest(properties = {
        "spring.rabbitmq.listener.simple.auto-startup=false",
        "spring.rabbitmq.listener.direct.auto-startup=false",
        "transfer.outbox.dispatcher.enabled=false"
})
@Testcontainers
class TransferStatusPersistenceIntegrationTest {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine");

    @Autowired
    TransferRepository repository;

    @Autowired
    TransferStatusListener listener;

    @Autowired
    JdbcTemplate jdbcTemplate;

    @Test
    void handlesApprovedTransferOnceAndRecordsProcessedEvent() throws Exception {
        UUID transferId = UUID.fromString("11111111-1111-1111-1111-111111111111");
        repository.save(new Transfer(
                transferId,
                UUID.fromString("33333333-3333-3333-3333-333333333333"),
                UUID.fromString("44444444-4444-4444-4444-444444444444"),
                new BigDecimal("125.50"),
                "USD",
                TransferStatus.PENDING
        ));

        var event = new EventEnvelope<>(
                UUID.fromString("22222222-2222-2222-2222-222222222222"),
                transferId,
                Instant.parse("2026-07-26T00:00:00Z"),
                BankingEventTypes.TRANSFER_APPROVED,
                1,
                new Object()
        );
        var message = new Message(new byte[0], new MessageProperties());
        var channel = Mockito.mock(Channel.class);

        listener.onMessage(event, message, channel);
        listener.onMessage(event, message, channel);

        assertThat(repository.findById(transferId)).hasValueSatisfying(transfer ->
                assertThat(transfer.status()).isEqualTo(TransferStatus.APPROVED));
        assertThat(jdbcTemplate.queryForObject("select count(*) from processed_events", Long.class)).isEqualTo(1L);
    }
}
