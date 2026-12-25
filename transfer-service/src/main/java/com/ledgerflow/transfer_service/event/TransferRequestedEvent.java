package com.ledgerflow.transfer_service.event;


import java.math.BigDecimal;
import java.time.Instant;

public record TransferRequestedEvent(
    String eventId,
    String transferId,
    String fromAccount,
    String toAccount,
    BigDecimal amount,
    Instant createdAt) {
}
