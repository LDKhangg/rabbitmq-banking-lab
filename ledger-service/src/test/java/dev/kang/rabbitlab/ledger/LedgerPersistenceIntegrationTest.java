package dev.kang.rabbitlab.ledger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import dev.kang.rabbitlab.contracts.BankingEventTypes;
import dev.kang.rabbitlab.contracts.EventEnvelope;
import dev.kang.rabbitlab.contracts.TransferDecisionPayload;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest(properties = {
        "spring.rabbitmq.listener.simple.auto-startup=false",
        "spring.rabbitmq.listener.direct.auto-startup=false"
})
@Testcontainers
class LedgerPersistenceIntegrationTest {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine");

    @Autowired
    LedgerService service;

    @Autowired
    JdbcTemplate jdbcTemplate;

    @MockitoBean
    LedgerCompletedPublisher publisher;

    @Test
    void handlesApprovedTransferOnceAndPersistsLedgerEntries() {
        var event = approvedTransfer();

        service.handle(event);
        service.handle(event);

        verify(publisher, times(1)).publish(any());
        assertThat(jdbcTemplate.queryForObject("select count(*) from ledger_entries", Long.class)).isEqualTo(2L);
        assertThat(jdbcTemplate.queryForObject("select count(*) from processed_events", Long.class)).isEqualTo(1L);
    }

    private EventEnvelope<TransferDecisionPayload> approvedTransfer() {
        UUID transferId = UUID.fromString("11111111-1111-1111-1111-111111111111");
        return new EventEnvelope<>(
                UUID.fromString("22222222-2222-2222-2222-222222222222"),
                transferId,
                Instant.parse("2026-07-26T00:00:00Z"),
                BankingEventTypes.TRANSFER_APPROVED,
                1,
                new TransferDecisionPayload(
                        transferId,
                        UUID.fromString("33333333-3333-3333-3333-333333333333"),
                        UUID.fromString("44444444-4444-4444-4444-444444444444"),
                        new BigDecimal("125.50"),
                        "USD"
                )
        );
    }
}
