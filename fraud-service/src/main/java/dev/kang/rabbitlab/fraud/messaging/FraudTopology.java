package dev.kang.rabbitlab.fraud.messaging;

public final class FraudTopology {

    public static final String BANKING_EVENTS_EXCHANGE = "banking.events";
    public static final String BANKING_DEAD_LETTER_EXCHANGE = "banking.dlx";
    public static final String TRANSFER_REQUESTED_QUEUE = "fraud.transfer-requested.v1";
    public static final String TRANSFER_REQUESTED_DEAD_LETTER_QUEUE = "fraud.transfer-requested.dlq.v1";
    public static final String TRANSFER_REQUESTED_ROUTING_KEY = "transfer.requested";
    public static final String TRANSFER_REQUESTED_DEAD_LETTER_ROUTING_KEY = "fraud.transfer-requested.dead-letter";

    private FraudTopology() {
    }
}
