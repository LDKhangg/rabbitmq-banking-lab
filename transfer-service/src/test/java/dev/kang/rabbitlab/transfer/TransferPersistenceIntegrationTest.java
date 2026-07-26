package dev.kang.rabbitlab.transfer;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.util.UUID;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest(properties = {
        "spring.rabbitmq.listener.simple.auto-startup=false",
        "spring.rabbitmq.listener.direct.auto-startup=false",
        "transfer.outbox.dispatcher.enabled=false"
})
@Testcontainers
class TransferPersistenceIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine");

    @Autowired
    TransferApplicationService service;

    @Autowired
    TransferRepository repository;

    @Autowired
    DataSource dataSource;

    @Test
    void createPersistsTransferAndOutboxRowInOneCall() throws Exception {
        var response = service.create(new CreateTransferRequest(
                UUID.fromString("33333333-3333-3333-3333-333333333333"),
                UUID.fromString("44444444-4444-4444-4444-444444444444"),
                new BigDecimal("125.50"),
                "USD"
        ));

        assertThat(repository.findById(response.transferId())).isPresent();

        try (var connection = dataSource.getConnection();
             var statement = connection.prepareStatement(
                     "select count(*) from outbox_events where aggregate_id = ? and routing_key = ?"
             )) {
            statement.setObject(1, response.transferId());
            statement.setString(2, "transfer.requested");

            try (ResultSet resultSet = statement.executeQuery()) {
                assertThat(resultSet.next()).isTrue();
                assertThat(resultSet.getInt(1)).isEqualTo(1);
            }
        }
    }
}
