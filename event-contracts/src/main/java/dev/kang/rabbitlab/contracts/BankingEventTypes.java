package dev.kang.rabbitlab.contracts;

public final class BankingEventTypes {

    public static final String TRANSFER_REQUESTED = "transfer.requested";
    public static final String TRANSFER_APPROVED = "transfer.approved";
    public static final String TRANSFER_REJECTED = "transfer.rejected";
    public static final String TRANSFER_COMPLETED = "transfer.completed";

    private BankingEventTypes() {
    }
}
