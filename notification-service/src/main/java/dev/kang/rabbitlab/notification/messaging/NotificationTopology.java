package dev.kang.rabbitlab.notification.messaging;

public final class NotificationTopology {

    public static final String BANKING_EVENTS_EXCHANGE = "banking.events";
    public static final String BANKING_DEAD_LETTER_EXCHANGE = "banking.dlx";
    public static final String OUTCOME_QUEUE = "notification.transfer-outcomes.v1";
    public static final String OUTCOME_DEAD_LETTER_QUEUE = "notification.transfer-outcomes.dlq.v1";
    public static final String TRANSFER_REJECTED_ROUTING_KEY = "transfer.rejected";
    public static final String TRANSFER_COMPLETED_ROUTING_KEY = "transfer.completed";
    public static final String OUTCOME_DEAD_LETTER_ROUTING_KEY = "notification.transfer-outcomes.dead-letter";

    private NotificationTopology() {
    }
}
