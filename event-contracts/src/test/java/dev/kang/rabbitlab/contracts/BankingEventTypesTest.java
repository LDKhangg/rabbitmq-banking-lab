package dev.kang.rabbitlab.contracts;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class BankingEventTypesTest {

    @Test
    void exposesExpectedRoutingKeys() {
        assertThat(BankingEventTypes.TRANSFER_REQUESTED).isEqualTo("transfer.requested");
        assertThat(BankingEventTypes.TRANSFER_APPROVED).isEqualTo("transfer.approved");
        assertThat(BankingEventTypes.TRANSFER_REJECTED).isEqualTo("transfer.rejected");
        assertThat(BankingEventTypes.TRANSFER_COMPLETED).isEqualTo("transfer.completed");
    }
}
