package com.ledgerflow.transfer_service.api;



import com.ledgerflow.transfer_service.service.TransferService;
import jakarta.validation.Valid;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/transfers")
public class TransferController {

    private final TransferService transferService;

    public TransferController(TransferService transferService) {
        this.transferService = transferService;
    }

    @PostMapping
    public ResponseEntity<Map<String, String>> create(@Valid @RequestBody TransferRequest request) {
        String transferId = transferService.requestTransfer(request);
        return ResponseEntity.accepted()
                .body(Map.of("transferId", transferId, "status", "PENDING"));
    }
}