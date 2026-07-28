package dev.kang.rabbitlab.transfer.messaging;

import com.rabbitmq.client.Channel;
import dev.kang.rabbitlab.contracts.BankingEventTypes;
import dev.kang.rabbitlab.contracts.EventEnvelope;
import dev.kang.rabbitlab.transfer.domain.TransferStatus;
import dev.kang.rabbitlab.transfer.infra.ProcessedEventRepository;
import dev.kang.rabbitlab.transfer.infra.TransferRepository;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;

@Component
public class TransferStatusListener {

    private final TransferRepository repository;
    private final ProcessedEventRepository processedEventRepository;

    public TransferStatusListener(TransferRepository repository) {
        this(repository, eventId -> true);
    }

    public TransferStatusListener(TransferRepository repository, ProcessedEventRepository processedEventRepository) {
        this.repository = repository;
        this.processedEventRepository = processedEventRepository;
    }

    @RabbitListener(queues = TransferTopology.TRANSFER_STATUS_QUEUE)
    @Transactional
    public void onMessage(EventEnvelope<?> event, Message message, Channel channel) throws IOException {
        if (processedEventRepository.markProcessed(event.eventId())) {
            if (BankingEventTypes.TRANSFER_APPROVED.equals(event.eventType())) {
                repository.updateStatus(event.correlationId(), TransferStatus.APPROVED);
            }
            else if (BankingEventTypes.TRANSFER_REJECTED.equals(event.eventType())) {
                repository.updateStatus(event.correlationId(), TransferStatus.REJECTED);
            }
            else if (BankingEventTypes.TRANSFER_COMPLETED.equals(event.eventType())) {
                repository.updateStatus(event.correlationId(), TransferStatus.COMPLETED);
            }
        }

        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        channel.basicAck(deliveryTag, false);
    }
}
