package dev.kang.rabbitlab.transfer.messaging;

public final class TransferTopology {

    public static final String BANKING_EVENTS_EXCHANGE = "banking.events";
    public static final String BANKING_DEAD_LETTER_EXCHANGE = "banking.dlx";
    public static final String TRANSFER_STATUS_QUEUE = "transfer.status-updates.v1";
    public static final String TRANSFER_STATUS_DEAD_LETTER_QUEUE = "transfer.status-updates.dlq.v1";
    public static final String TRANSFER_APPROVED_ROUTING_KEY = "transfer.approved";
    public static final String TRANSFER_REJECTED_ROUTING_KEY = "transfer.rejected";
    public static final String TRANSFER_COMPLETED_ROUTING_KEY = "transfer.completed";
    public static final String TRANSFER_STATUS_DEAD_LETTER_ROUTING_KEY = "transfer.status-updates.dead-letter";

    private TransferTopology() {
    }
}
