package dev.kang.rabbitlab.ledger.messaging;

public final class LedgerTopology {

    public static final String BANKING_EVENTS_EXCHANGE = "banking.events";
    public static final String BANKING_DEAD_LETTER_EXCHANGE = "banking.dlx";
    public static final String TRANSFER_APPROVED_QUEUE = "ledger.transfer-approved.v1";
    public static final String TRANSFER_APPROVED_DEAD_LETTER_QUEUE = "ledger.transfer-approved.dlq.v1";
    public static final String TRANSFER_APPROVED_ROUTING_KEY = "transfer.approved";
    public static final String TRANSFER_APPROVED_DEAD_LETTER_ROUTING_KEY = "ledger.transfer-approved.dead-letter";

    private LedgerTopology() {
    }
}
