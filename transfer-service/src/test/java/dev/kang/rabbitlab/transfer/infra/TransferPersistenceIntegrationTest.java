package dev.kang.rabbitlab.transfer.infra;

import static org.assertj.core.api.Assertions.assertThat;

import dev.kang.rabbitlab.transfer.domain.Transfer;
import dev.kang.rabbitlab.transfer.domain.TransferStatus;
import java.math.BigDecimal;
import java.util.UUID;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest(properties = {
        "spring.rabbitmq.listener.simple.auto-startup=false",
        "spring.rabbitmq.listener.direct.auto-startup=false"
})
@Testcontainers
class TransferPersistenceIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine");

    @DynamicPropertySource
    static void datasourceProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private TransferRepository repository;

    @Autowired
    private DataSource dataSource;

    @Test
    void savesReadsAndUpdatesTransfersInPostgresql() {
        assertThat(dataSource).isNotNull();

        UUID transferId = UUID.fromString("11111111-1111-1111-1111-111111111111");
        repository.save(new Transfer(
                transferId,
                UUID.fromString("33333333-3333-3333-3333-333333333333"),
                UUID.fromString("44444444-4444-4444-4444-444444444444"),
                new BigDecimal("125.50"),
                "USD",
                TransferStatus.PENDING
        ));

        assertThat(repository.findById(transferId)).hasValueSatisfying(transfer ->
                assertThat(transfer.status()).isEqualTo(TransferStatus.PENDING));

        repository.updateStatus(transferId, TransferStatus.COMPLETED);

        assertThat(repository.findById(transferId)).hasValueSatisfying(transfer ->
                assertThat(transfer.status()).isEqualTo(TransferStatus.COMPLETED));
    }
}
