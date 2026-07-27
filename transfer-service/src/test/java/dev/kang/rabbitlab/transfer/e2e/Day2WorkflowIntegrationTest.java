package dev.kang.rabbitlab.transfer.e2e;

import static org.assertj.core.api.Assertions.assertThat;

import dev.kang.rabbitlab.fraud.FraudServiceApplication;
import dev.kang.rabbitlab.ledger.LedgerServiceApplication;
import dev.kang.rabbitlab.notification.NotificationServiceApplication;
import dev.kang.rabbitlab.transfer.TransferServiceApplication;
import dev.kang.rabbitlab.transfer.api.CreateTransferRequest;
import dev.kang.rabbitlab.transfer.application.TransferApplicationService;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.containers.RabbitMQContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@Testcontainers
class Day2WorkflowIntegrationTest {

    @Container
    static RabbitMQContainer rabbit = new RabbitMQContainer("rabbitmq:3.13-management");

    @Container
    static PostgreSQLContainer<?> transferDb = new PostgreSQLContainer<>("postgres:15-alpine");

    @Container
    static PostgreSQLContainer<?> fraudDb = new PostgreSQLContainer<>("postgres:15-alpine");

    @Container
    static PostgreSQLContainer<?> ledgerDb = new PostgreSQLContainer<>("postgres:15-alpine");

    @Container
    static PostgreSQLContainer<?> notificationDb = new PostgreSQLContainer<>("postgres:15-alpine");

    @Test
    void runsApprovedAndRejectedFlowsWithoutDuplicatingFinalSideEffects() throws Exception {
        try (ConfigurableApplicationContext transfer = startTransferContext();
             ConfigurableApplicationContext fraud = startFraudContext();
             ConfigurableApplicationContext ledger = startLedgerContext();
             ConfigurableApplicationContext notification = startNotificationContext()) {

            TransferApplicationService service = transfer.getBean(TransferApplicationService.class);

            var approved = service.create(new CreateTransferRequest(
                    java.util.UUID.fromString("33333333-3333-3333-3333-333333333333"),
                    java.util.UUID.fromString("44444444-4444-4444-4444-444444444444"),
                    new BigDecimal("125.50"),
                    "USD"
            ));
            var rejected = service.create(new CreateTransferRequest(
                    java.util.UUID.fromString("55555555-5555-5555-5555-555555555555"),
                    java.util.UUID.fromString("66666666-6666-6666-6666-666666666666"),
                    new BigDecimal("10000.01"),
                    "USD"
            ));

            waitUntil(() -> statusOf(transferDb, approved.transferId().toString()).equals("COMPLETED"), Duration.ofSeconds(20));
            waitUntil(() -> statusOf(transferDb, rejected.transferId().toString()).equals("REJECTED"), Duration.ofSeconds(20));

            assertThat(countRows(ledgerDb, "select count(*) from ledger_entries")).isEqualTo(2);
            assertThat(countRows(notificationDb, "select count(*) from notifications")).isEqualTo(2);
        }
    }

    private ConfigurableApplicationContext startTransferContext() {
        return new SpringApplicationBuilder(TransferServiceApplication.class)
                .properties(commonRabbitProperties())
                .properties(datasourceProperties(transferDb))
                .properties("spring.main.web-application-type=none")
                .run();
    }

    private ConfigurableApplicationContext startFraudContext() {
        return new SpringApplicationBuilder(FraudServiceApplication.class)
                .properties(commonRabbitProperties())
                .properties(datasourceProperties(fraudDb))
                .properties("spring.main.web-application-type=none")
                .run();
    }

    private ConfigurableApplicationContext startLedgerContext() {
        return new SpringApplicationBuilder(LedgerServiceApplication.class)
                .properties(commonRabbitProperties())
                .properties(datasourceProperties(ledgerDb))
                .properties("spring.main.web-application-type=none")
                .run();
    }

    private ConfigurableApplicationContext startNotificationContext() {
        return new SpringApplicationBuilder(NotificationServiceApplication.class)
                .properties(commonRabbitProperties())
                .properties(datasourceProperties(notificationDb))
                .properties("spring.main.web-application-type=none")
                .run();
    }

    private String[] commonRabbitProperties() {
        return new String[] {
                "spring.rabbitmq.host=" + rabbit.getHost(),
                "spring.rabbitmq.port=" + rabbit.getAmqpPort(),
                "spring.rabbitmq.username=" + rabbit.getAdminUsername(),
                "spring.rabbitmq.password=" + rabbit.getAdminPassword()
        };
    }

    private String[] datasourceProperties(PostgreSQLContainer<?> postgres) {
        return new String[] {
                "spring.datasource.url=" + postgres.getJdbcUrl(),
                "spring.datasource.username=" + postgres.getUsername(),
                "spring.datasource.password=" + postgres.getPassword()
        };
    }

    private void waitUntil(Check check, Duration timeout) throws Exception {
        long deadline = System.currentTimeMillis() + timeout.toMillis();
        while (System.currentTimeMillis() < deadline) {
            if (check.evaluate()) {
                return;
            }
            Thread.sleep(250L);
        }
        throw new AssertionError("Timed out waiting for the full Day 2 workflow to finish");
    }

    private String statusOf(PostgreSQLContainer<?> postgres, String transferId) throws Exception {
        try (Connection connection = DriverManager.getConnection(postgres.getJdbcUrl(), postgres.getUsername(), postgres.getPassword());
             var statement = connection.prepareStatement("select status from transfers where transfer_id = ?")) {
            statement.setObject(1, java.util.UUID.fromString(transferId));
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return "";
                }
                return resultSet.getString(1);
            }
        }
    }

    private int countRows(PostgreSQLContainer<?> postgres, String sql) throws Exception {
        try (Connection connection = DriverManager.getConnection(postgres.getJdbcUrl(), postgres.getUsername(), postgres.getPassword());
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {
            resultSet.next();
            return resultSet.getInt(1);
        }
    }

    @FunctionalInterface
    private interface Check {
        boolean evaluate() throws Exception;
    }
}
