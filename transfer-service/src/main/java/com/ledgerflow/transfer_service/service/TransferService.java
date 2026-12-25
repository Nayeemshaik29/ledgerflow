package com.ledgerflow.transfer_service.service;



import java.time.Instant;
import java.util.UUID;

import com.ledgerflow.transfer_service.api.TransferRequest;
import com.ledgerflow.transfer_service.event.TransferRequestedEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class TransferService {

    private static final String TOPIC = "transfer.requested";

    private final KafkaTemplate<String, TransferRequestedEvent> kafkaTemplate;

    public TransferService(KafkaTemplate<String, TransferRequestedEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public String requestTransfer(TransferRequest request) {
        String transferId = UUID.randomUUID().toString();

        TransferRequestedEvent event = new TransferRequestedEvent(
                UUID.randomUUID().toString(),
                transferId,
                request.fromAccount(),
                request.toAccount(),
                request.amount(),
                Instant.now());

        // key = fromAccount, so all events of one account go to the same partition (kept in order)
        kafkaTemplate.send(TOPIC, request.fromAccount(), event);
        return transferId;
    }
}