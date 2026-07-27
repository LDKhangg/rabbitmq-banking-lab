package dev.kang.rabbitlab.notification.application;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.kang.rabbitlab.contracts.EventEnvelope;
import dev.kang.rabbitlab.contracts.TransferCompletedPayload;
import dev.kang.rabbitlab.contracts.TransferDecisionPayload;
import dev.kang.rabbitlab.notification.infra.NotificationInbox;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    private final NotificationInbox inbox;
    private final ObjectMapper objectMapper;

    @Autowired
    public NotificationService(NotificationInbox inbox) {
        this(inbox, new ObjectMapper());
    }

    NotificationService(NotificationInbox inbox, ObjectMapper objectMapper) {
        this.inbox = inbox;
        this.objectMapper = objectMapper;
    }

    public void handle(EventEnvelope<?> event) {
        if (event.eventType().equals("transfer.completed")) {
            TransferCompletedPayload payload = objectMapper.convertValue(event.payload(), TransferCompletedPayload.class);
            inbox.add("transferId=%s status=COMPLETED amount=%s %s".formatted(
                    payload.transferId(),
                    payload.amount(),
                    payload.currency()
            ));
            return;
        }

        TransferDecisionPayload payload = objectMapper.convertValue(event.payload(), TransferDecisionPayload.class);
        inbox.add("transferId=%s status=REJECTED amount=%s %s".formatted(
                payload.transferId(),
                payload.amount(),
                payload.currency()
        ));
    }
}
