package dev.kang.rabbitlab.transfer.application;

import static org.assertj.core.api.Assertions.assertThat;

import dev.kang.rabbitlab.transfer.api.CreateTransferRequest;
import java.math.BigDecimal;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest(properties = {
        "spring.rabbitmq.host=127.0.0.1",
        "spring.rabbitmq.port=65530",
        "spring.rabbitmq.listener.simple.auto-startup=false",
        "spring.rabbitmq.listener.direct.auto-startup=false"
})
@Testcontainers
class TransferOutboxIntegrationTest {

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

    @Test
    void createsTransferAndOutboxRowInOneSuccessfulCall() {
        assertThat(dataSource).isNotNull();

        var response = service.create(new CreateTransferRequest(
                java.util.UUID.fromString("33333333-3333-3333-3333-333333333333"),
                java.util.UUID.fromString("44444444-4444-4444-4444-444444444444"),
                new BigDecimal("125.50"),
                "USD"
        ));

        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
        Integer transferCount = jdbcTemplate.queryForObject(
                "select count(*) from transfers where transfer_id = ?",
                Integer.class,
                response.transferId()
        );
        Integer outboxCount = jdbcTemplate.queryForObject(
                "select count(*) from outbox_events where aggregate_id = ?",
                Integer.class,
                response.transferId()
        );

        assertThat(transferCount).isEqualTo(1);
        assertThat(outboxCount).isEqualTo(1);
    }
}
