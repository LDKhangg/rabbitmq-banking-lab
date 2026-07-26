package dev.kang.rabbitlab.transfer;

import dev.kang.rabbitlab.contracts.BankingEventTypes;
import dev.kang.rabbitlab.contracts.EventEnvelope;
import com.rabbitmq.client.Channel;
import java.io.IOException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Component;

@Component
public class TransferStatusListener {

    private final ProcessedEventRepository processedEventRepository;
    private final TransferRepository repository;

    public TransferStatusListener(ProcessedEventRepository processedEventRepository, TransferRepository repository) {
        this.processedEventRepository = processedEventRepository;
        this.repository = repository;
    }

    @RabbitListener(queues = TransferTopology.TRANSFER_STATUS_QUEUE)
    @Transactional
    public void onMessage(EventEnvelope<?> event, Message message, Channel channel) throws IOException {
        if (!processedEventRepository.markProcessed(event.eventId())) {
            channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
            return;
        }

        if (BankingEventTypes.TRANSFER_APPROVED.equals(event.eventType())) {
            repository.updateStatus(event.correlationId(), TransferStatus.APPROVED);
        } else if (BankingEventTypes.TRANSFER_REJECTED.equals(event.eventType())) {
            repository.updateStatus(event.correlationId(), TransferStatus.REJECTED);
        } else if (BankingEventTypes.TRANSFER_COMPLETED.equals(event.eventType())) {
            repository.updateStatus(event.correlationId(), TransferStatus.COMPLETED);
        }

        channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
    }
}
