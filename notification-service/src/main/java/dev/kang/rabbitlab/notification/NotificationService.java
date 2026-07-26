package dev.kang.rabbitlab.notification;

import dev.kang.rabbitlab.contracts.EventEnvelope;
import dev.kang.rabbitlab.contracts.TransferCompletedPayload;
import dev.kang.rabbitlab.contracts.TransferDecisionPayload;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    private final NotificationInbox inbox;
    private final ProcessedEventRepository processedEventRepository;
    private final ObjectMapper objectMapper;

    @Autowired
    public NotificationService(NotificationInbox inbox, ProcessedEventRepository processedEventRepository) {
        this(inbox, processedEventRepository, new ObjectMapper());
    }

    NotificationService(NotificationInbox inbox, ProcessedEventRepository processedEventRepository, ObjectMapper objectMapper) {
        this.inbox = inbox;
        this.processedEventRepository = processedEventRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public void handle(EventEnvelope<?> event) {
        if (!processedEventRepository.markProcessed(event.eventId())) {
            return;
        }

        if (event.eventType().equals("transfer.completed")) {
            TransferCompletedPayload payload = objectMapper.convertValue(event.payload(), TransferCompletedPayload.class);
            inbox.add("transferId=%s status=COMPLETED amount=%s %s".formatted(
                    payload.transferId(),
                    payload.amount(),
                    payload.currency()
            ));
        } else {
            TransferDecisionPayload payload = objectMapper.convertValue(event.payload(), TransferDecisionPayload.class);
            inbox.add("transferId=%s status=%s amount=%s %s".formatted(
                    payload.transferId(),
                    event.eventType().equals("transfer.approved") ? "APPROVED" : "REJECTED",
                    payload.amount(),
                    payload.currency()
            ));
        }
    }
}
