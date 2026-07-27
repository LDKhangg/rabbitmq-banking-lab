package dev.kang.rabbitlab.transfer.application;

import static org.assertj.core.api.Assertions.assertThat;

import dev.kang.rabbitlab.contracts.BankingEventTypes;
import dev.kang.rabbitlab.contracts.EventEnvelope;
import dev.kang.rabbitlab.contracts.TransferRequestedPayload;
import dev.kang.rabbitlab.transfer.api.CreateTransferRequest;
import dev.kang.rabbitlab.transfer.domain.TransferStatus;
import dev.kang.rabbitlab.transfer.infra.InMemoryTransferRepository;
import dev.kang.rabbitlab.transfer.messaging.TransferRequestedPublisher;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class TransferApplicationServiceTest {

    @Test
    void createsPendingTransferAndPublishesRequestedEvent() {
        var repository = new InMemoryTransferRepository();
        var published = new ArrayList<EventEnvelope<TransferRequestedPayload>>();
        TransferRequestedPublisher publisher = published::add;
        var service = new TransferApplicationService(repository, publisher, Clock.fixed(Instant.parse("2026-07-26T00:00:00Z"), ZoneOffset.UTC));

        var response = service.create(new CreateTransferRequest(
                UUID.fromString("33333333-3333-3333-3333-333333333333"),
                UUID.fromString("44444444-4444-4444-4444-444444444444"),
                new BigDecimal("125.50"),
                "USD"
        ));

        assertThat(response.status()).isEqualTo(TransferStatus.PENDING);
        assertThat(repository.findById(response.transferId())).isPresent();
        assertThat(published).hasSize(1);
        assertThat(published.getFirst().eventType()).isEqualTo(BankingEventTypes.TRANSFER_REQUESTED);
        assertThat(published.getFirst().eventId()).isNotEqualTo(published.getFirst().correlationId());
    }
}
